# Aurorah Hub - Android app

Native Android (Kotlin + Jetpack Compose) companion app for **Aurorah Kuils River CAN**, built for the
XISD6329 / WIL 3A Task 2 submission. It implements the mobile side of the "Aurorah Digital Hub" designed in Task 1
(website repo: https://github.com/GarrenTopG/gdn-wesbite).

> Video demonstration: **ADD UNLISTED YOUTUBE LINK HERE**
> Group repository: **ADD LINK HERE**

## Purpose
Aurorah currently coordinates volunteers, food-parcel requests and donations through Facebook posts, Google Forms and
WhatsApp. The app gives volunteers, beneficiaries and donors one place to act, and gives the founder an admin
dashboard with skill-based match suggestions - the "centralisation, automation, resource matching, financial trust and
transparency" needs identified in Task 1.

## Features
| Feature | Where |
|---|---|
| Register / log in with email + password (encrypted by Firebase Authentication, never stored in plain text) | `ui/AuthScreens.kt`, `data/Repository.kt` |
| **Single sign-on** with Google (Credential Manager -> Firebase Auth) | `ui/AuthScreens.kt` |
| Volunteer registration (skills, availability, suburb) | `ui/MainScreens.kt` |
| Request assistance (category, urgency, household size) | `ui/MainScreens.kt` |
| Donation pledge (money / food / clothing) | `ui/MainScreens.kt` |
| News feed | Home tab |
| Admin impact dashboard + suggested volunteer matches | Home tab (role = admin) |
| Settings: change display name, dark mode, notifications, low-data mode (persisted with DataStore) | Settings tab |
| Input validation with inline errors (no crashes on bad input) | `data/Validation.kt` |
| Logging (`Log.d/e`) of auth, reads, writes and errors | all `data/` and `ui/` classes |

## Design considerations
* **Low bandwidth & non-technical users** (Task 1 requirement): small screens, one action per tab, a low-data setting.
* **POPIA / privacy by design**: users can only create records under their own UID; only admins can read volunteer,
  beneficiary and donation records (`firestore.rules`). Passwords are handled only by Firebase Authentication.
* **Accessibility**: Material 3 components, content descriptions on icons, light and dark themes.
* **Testability**: validation and matching logic are pure Kotlin objects covered by JVM unit tests.

## Architecture
```
Compose UI  ->  AppViewModel (state, error mapping)  ->  Repository  ->  Firebase Auth + Cloud Firestore
                                  \-> SettingsStore (DataStore, on-device)
```
Firestore collections map to the Task 1 ERD: `users`, `volunteers`, `needs` (CommunityNeeds), `donations`, `news`.
Each collection holds at least 10 records after "Admin: add demo data" (see `data/SeedData.kt`).

## Setup
1. Create a Firebase project; enable **Authentication** (Email/Password + Google) and **Cloud Firestore**.
2. Add an Android app with package `za.org.aurorah.hub` and your debug SHA-1 / SHA-256.
3. Download `google-services.json` into `app/` (it is git-ignored).
4. Publish `firestore.rules`.
5. Create your account in the app, then in the Firestore console set `users/<your uid>.role` to `admin`.
6. Open in Android Studio and run on a physical phone.

## GitHub Actions (CI)
`.github/workflows/android.yml` runs on every push and pull request: sets up JDK 17 and Gradle, runs
`gradle testDebugUnitTest`, builds the debug APK and uploads both the test report and the APK as artifacts.
Add the contents of `google-services.json` as a repository secret named `GOOGLE_SERVICES_JSON`.
Follows the guide: https://github.com/marketplace/actions/automated-build-android-app-with-github-action

## DevOps lifecycle
Plan (Azure DevOps board) -> Code (GitHub) -> Build and Test (GitHub Actions) -> Release (signed APK / Play Console)
-> Monitor (Firebase console + Logcat) -> back to Plan with feedback.

## Publishing (Google Play)
1. Create `keystore.properties` (git-ignored) with `storeFile`, `storePassword`, `keyAlias`, `keyPassword`.
2. `gradle bundleRelease` (or `assembleRelease` for a signed APK).
3. Upload to Play Console, add screenshots, privacy policy and data-safety form (POPIA).

## Testing
* Unit tests (`app/src/test`): validation, matching, seeded-data checks (>= 10 records per collection) - run
  `gradle testDebugUnitTest` or let GitHub Actions run them.
* Manual test plan (run on a physical phone): register with weak/invalid input (errors shown), register valid, log out/in,
  Google SSO, submit each form with bad then good input, toggle each setting and restart the app (settings persist),
  open Help, admin seeding and dashboard.

## Help system and documentation
In-app: Settings > Help and user guide (FAQ). Full manual: [USER_GUIDE.md](USER_GUIDE.md).

## Website update
`website-update/app-download-section.html` adds a "Get the app" section to the Task 1 website.

## Screenshots
See `docs/screenshots/` (embed them here: `![Home](docs/screenshots/03-home.png)`).

## References
* Google (2025) *Firebase Authentication on Android*. https://firebase.google.com/docs/auth/android/start
* Google (2025) *Cloud Firestore quickstart*. https://firebase.google.com/docs/firestore/quickstart
* Google (2025) *Sign in with Google (Credential Manager)*. https://developer.android.com/identity/sign-in/credential-manager-siwg
* Google (2025) *Jetpack Compose*. https://developer.android.com/compose
* Google (2025) *Publish your app (Play Console)*. https://developer.android.com/studio/publish
* Parliament of South Africa (2013) *Protection of Personal Information Act 4 of 2013*.

## Known limitations
* Donations are recorded as pledges; no payment gateway yet (see release notes).
* Match suggestions are advisory; an admin still confirms matches.

See [RELEASE_NOTES.md](RELEASE_NOTES.md) and [AI_USAGE.md](AI_USAGE.md).
