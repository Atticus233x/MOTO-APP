# Motorsports Schedule & Watch Tracker — Android App

## Project Overview

This is a personal Android app for tracking and managing motorsport race viewing across ten racing series. It is the Android equivalent of a personal HTML dashboard (`motorsport_schedule_2026_v11.html`) that the owner has maintained for years. The app has two core jobs: showing upcoming and past race sessions with correct local times, and tracking which sessions the user has watched. Watch state and user preferences sync across devices in real time via Firebase Firestore.

---

## Tech Stack

- **Language:** Kotlin only. No Java.
- **UI:** Jetpack Compose with Material3. No XML layouts.
- **Architecture:** MVVM + Repository pattern with Clean Architecture layers (UI → Domain → Data).
- **Dependency Injection:** Hilt.
- **Local database:** Room (used as an offline cache for race schedule data).
- **Remote sync:** Firebase Firestore (source of truth for watch state and user preferences).
- **Authentication:** Firebase Auth (Google Sign-In at minimum; this is a personal app so single-user flows are the priority).
- **Async:** Kotlin Coroutines + Flow throughout. No LiveData, no RxJava.
- **Networking:** Retrofit + OkHttp for external race data APIs.
- **Timezone handling:** `java.time.ZonedDateTime` with IANA timezone IDs. All session times are stored internally as UTC and converted to the user's local timezone for display. Default display timezone is America/Los_Angeles (PT).

---

## Architecture Rules

The UI layer contains Composables only. No business logic, no data fetching, no direct database or Firestore access lives here. ViewModels expose `StateFlow` to the UI and translate user actions into domain-layer calls.

The Domain layer contains all business logic: series priority sorting, sprint weekend expansion, endurance segment modeling, timezone conversion rules, and watch state resolution. This layer has no Android dependencies and must be fully unit-testable without a device or emulator.

The Data layer handles all I/O: Room for local schedule caching, Firestore for watch state and user preferences, and Retrofit for fetching race data from external APIs. The Repository pattern is used to abstract the data sources from the domain layer — the domain layer never calls Room or Firestore directly.

---

## Racing Series

The app tracks exactly ten series. Each series has a fixed identifier string (used as a key in Firestore and Room), a display name, and a brand color used consistently throughout the UI.

| Identifier | Display Name | Brand Color |
|------------|--------------|-------------|
| `F1`       | Formula 1    | Red (#E8002D) |
| `F2`       | Formula 2    | Blue (#0067FF) |
| `F3`       | Formula 3    | Teal (#00A19C) |
| `MOTOGP`   | MotoGP       | Red (#CC0000) |
| `MOTO2`    | Moto2        | Orange (#FF6600) |
| `MOTO3`    | Moto3        | Amber (#FFA500) |
| `WEC`      | WEC          | Blue (#003087) |
| `IMSA`     | IMSA         | Green (#00843D) |
| `INDYCAR`  | IndyCar      | Dark Blue (#002868) |
| `NASCAR`   | NASCAR       | Dark Gray (#212121) |

---

## Default Series Priority Order

This is the fallback order used on first launch before the user has set a custom preference. The list is ordered highest to lowest priority. Priority is represented as an ordered list of series identifiers, not a numeric field.

1. F1
2. MotoGP
3. WEC
4. F2
5. Moto2
6. IMSA
7. F3
8. Moto3
9. IndyCar
10. NASCAR

---

## Session Types & Event Structure

A race weekend is composed of one or more sessions. Each session is a discrete `RaceSession` object. Sessions are grouped into `RaceEvent` objects representing a full race weekend at a specific venue.

### Standard Weekend (most series)
A standard weekend has three sessions: Practice, Qualifying, and Race.

### F1 Sprint Weekend
F1 sprint weekends expand to exactly four sessions in this order:
1. **Sprint Qualifying** (Friday) — the qualifying session that sets the sprint grid
2. **Sprint Race** (Saturday morning)
3. **Grand Prix Qualifying** (Saturday afternoon)
4. **Grand Prix** (Sunday)

Sprint weekends must never be collapsed into fewer sessions. All four must be rendered as individual trackable sessions.

### Endurance Races (WEC, IMSA)
Long-form endurance races (e.g., the Rolex 24 at Daytona, Le Mans 24 Hours) are modeled as a single `RaceSession` with a `segments` list. Each segment represents a viewing chunk (e.g., "Hours 1–6", "Hours 6–12") that can be individually marked as watched. A session with segments is considered fully watched only when all segments are marked watched. A session with some-but-not-all segments watched is in a `PARTIAL` watch state.

### Session Types Enum
```
PRACTICE, QUALIFYING, SPRINT_QUALIFYING, SPRINT_RACE, RACE, ENDURANCE_RACE
```

---

## Data Model

### RaceSession
```kotlin
data class RaceSession(
    val id: String,                    // Unique identifier, e.g. "F1_2026_MONACO_QUALI"
    val eventId: String,               // Parent event identifier
    val series: String,                // Series identifier from the list above
    val sessionType: SessionType,
    val scheduledUtc: Instant,         // Always stored in UTC
    val venue: String,                 // e.g. "Circuit de Monaco"
    val roundName: String,             // e.g. "Monaco Grand Prix"
    val ianaTimezone: String,          // Venue's local timezone, e.g. "Europe/Monaco"
    val watchState: WatchState,
    val segments: List<SessionSegment> // Empty for non-endurance sessions
)
```

### SessionSegment
```kotlin
data class SessionSegment(
    val id: String,
    val label: String,       // e.g. "Hours 1–6"
    val watched: Boolean
)
```

### WatchState
```kotlin
enum class WatchState { UNWATCHED, PARTIAL, WATCHED }
```

### UserPreferences
```kotlin
data class UserPreferences(
    val seriesPriority: List<String>,  // Ordered list of series identifiers
    val displayTimezone: String        // IANA timezone ID, default "America/Los_Angeles"
)
```

---

## Watch State & Sync

Watch state (per session) and user preferences (series priority order, display timezone) are the two categories of user-owned data. Both live in Firestore under the authenticated user's UID and sync to all devices in real time.

Watch state is stored as a Firestore document per session, keyed by session ID. When a user marks a session watched on one device, all other devices reflect the change within seconds via Firestore's real-time listeners.

User preferences are stored as a single document per user. When the user reorders series on one device, the new order is written to Firestore and all devices update their sort order immediately.

Race schedule data (session times, venues, round names) is fetched from external APIs and cached in Room. It is not user-specific and does not need to sync via Firestore. The local Room cache is refreshed periodically and whenever the app comes to the foreground.

---

## App Screens

### Main Screen — Full Schedule
Displays all upcoming sessions across all series, sorted first by scheduled time, then by series priority within the same time window. Each session row shows the series color accent, series name, session type, round name, and scheduled time in the user's display timezone. Watched sessions are visually de-emphasized but remain visible.

### Main Screen — Watch Queue
A filtered view of the Full Schedule showing only sessions that are `UNWATCHED` or `PARTIAL`. This is the user's primary viewing management tool. Toggle between Full Schedule and Watch Queue via a prominent control at the top of the main screen (not buried in a tab bar).

### Settings Screen
Accessible via a gear icon from the main screen. Contains two sections:

**Series Priority** — a drag-to-reorder list showing all ten series in their current priority order. Each row shows the series color, name, and a drag handle. Long-press the drag handle to begin reordering. Changes are saved to Firestore immediately when the user releases a drag. The default order can be restored via a "Reset to Default" option.

**Display Timezone** — allows the user to change the timezone used for displaying session times. Defaults to America/Los_Angeles (PT).

---

## Live Data Sources

Race schedule data is fetched from external APIs. The primary source for F1 is the OpenF1 API. For other series, data sources may be supplemented with a bundled JSON calendar file for series where no reliable public API exists (e.g., IMSA, WEC). The app must degrade gracefully when a data source is unavailable — it should always show the locally cached schedule rather than an error screen.

API calls are made through the Data layer only. The Domain and UI layers are never aware of which specific API a session came from.

---

## Key Behaviors & Business Rules

Session times are always stored as UTC instants and converted to the user's display timezone at render time. Never store or pass around pre-formatted time strings between layers.

When sorting the schedule, sessions at the same time (or within the same weekend) are broken by series priority. Series priority comes from the user's saved preference in Firestore, falling back to the default order on first launch.

The first launch experience should apply the default series priority order and prompt the user to sign in with Google so their watch state and preferences can be synced. The app should be usable without signing in, but watch state will not persist across app restarts if the user is unauthenticated.

F1 sprint weekends must never be collapsed. All four sessions are always displayed and individually trackable.

Endurance races must display segment-level progress. A partially-watched endurance race shows which segments are done and which remain.

All new features must include unit tests. ViewModel and Domain layer logic must be testable without Android dependencies.

---

## File & Module Structure

The project uses a feature-based module structure. Top-level modules are: `app`, `feature-schedule`, `feature-settings`, `core-data`, `core-domain`, `core-ui`. Do not place business logic in the `app` module. The `app` module is for wiring (DI setup, navigation graph, MainActivity) only.

---

## What Not to Do

Do not use XML layouts anywhere. Do not use LiveData. Do not use RxJava. Do not access Firestore or Room from a Composable or ViewModel directly — always go through a Repository. Do not store pre-formatted time strings in the database. Do not hard-code series priority — it is always read from user preferences with a fallback to the default list defined above. Do not collapse F1 sprint weekends into fewer than four sessions.
