# BookWorm 📚

BookWorm is an Android reading tracker and personal library. Readers can organize their books by reading status, track page progress, save favorite quotes, find new books through the Google Books API, and back up their whole library to a JSON file.

The app was built by a team of four for the **CSS 216** mobile development course.

---

## Main features

**Library**
- Books are organized into **Reading**, **Finished**, and **Planned** shelves, with a book count on each tab.
- A **Continue reading** card shows the current book, its progress, and the pages left.
- Shelves can be sorted by recently added, by title (Kazakh alphabet order), or by reading progress. The chosen order is saved.
- Finished books appear in a two-column grid with a total "books read" summary.
- A long press on a book deletes it after a confirmation dialog.

**Adding books**
- Books can be added manually with a validated form and a live preview card.
- Users can also search Google Books, open a result, and get the form prefilled with title, author, page count, and cover.

**Book details**
- A progress ring shows the current page, and +/− controls update it. When the last page is saved, the book moves to **Finished** automatically.
- The reading status can be changed from a bottom sheet.
- Quotes can be added, with an optional page number, and deleted. Deleting a book also deletes its quotes.

**Google Books search**
- Live search with loading skeletons and clear empty, no-connection, and quota-limit states, plus a retry button.
- Outdated requests are cancelled while the user is typing.
- Online covers are shown when available, with a generated fallback cover when no image exists.

**Settings and data**
- Light and dark themes, saved between launches.
- **Export** the library (books and quotes) to a JSON file and **import** it back. Import is validated and runs inside a database transaction, so an invalid file never wipes the current library.

---

## Technologies used

| Area | Technology |
| --- | --- |
| Language | Kotlin 2.2 |
| UI | Jetpack Compose, Material 3, Onest font |
| Architecture | MVVM: `ViewModel`, `StateFlow`, Kotlin Coroutines, manual DI (`AppContainer` + `AppViewModelProvider`) |
| Navigation | Navigation Compose |
| Local database | Room 2.8 (with KSP) for books and quotes |
| Preferences | Preferences DataStore for theme and shelf sort order |
| Networking | Retrofit 3, OkHttp, Gson for the Google Books API |
| Images | Coil 3 for remote book covers |
| Backup | Gson + Android Storage Access Framework (`ContentResolver`) |
| Testing | JUnit 4, kotlinx-coroutines-test |
| Tools | Android Studio, Git and GitHub (feature branches → `develop` → `main`) |

### Architecture

```text
Compose screens → ViewModels → Repositories → Room / DataStore / Google Books API / JSON backup
```

`AppContainer` creates the repositories once for the whole app, and `AppViewModelProvider` passes them into each ViewModel. Screens only observe UI state from their ViewModel and never access the data sources directly.

---

## Screenshots

Captured on a Pixel 6 emulator (Android 14).

| Library | Google Books search | Add book |
| :---: | :---: | :---: |
| <img src="docs/screenshots/library-light.png" width="230" alt="Library screen, light theme"> | <img src="docs/screenshots/search-light.png" width="230" alt="Google Books search results, light theme"> | <img src="docs/screenshots/add-book-light.png" width="230" alt="Add book form prefilled from Google Books, light theme"> |

| Book details | Settings | Empty search |
| :---: | :---: | :---: |
| <img src="docs/screenshots/book-details-light.png" width="230" alt="Book details screen, light theme"> | <img src="docs/screenshots/settings-light.png" width="230" alt="Settings screen, light theme"> | <img src="docs/screenshots/search-dark.png" width="230" alt="Empty search screen, dark theme"> |

### Dark theme

| Library | Search results | Add book |
| :---: | :---: | :---: |
| <img src="docs/screenshots/library-dark.png" width="230" alt="Library screen, dark theme"> | <img src="docs/screenshots/search-results-dark.png" width="230" alt="Google Books search results, dark theme"> | <img src="docs/screenshots/add-book-dark.png" width="230" alt="Add book form, dark theme"> |

| Book details | Settings |
| :---: | :---: |
| <img src="docs/screenshots/book-details-dark.png" width="230" alt="Book details screen, dark theme"> | <img src="docs/screenshots/settings-dark.png" width="230" alt="Settings screen, dark theme"> |

The manual test results are in the [Week 14 QA checklist](docs/week14-qa-checklist.md).

---

## Team members and contributions

| Team member | Role | Main areas |
| --- | --- | --- |
| **Omirzak Bakdaulet** | Dev 1 (Team lead) | Project setup, theme, data layer, Room database, app integration, JSON backup |
| **Dauletbai Parassat** | Dev 2 | Library screen, covers, sorting, QA, screenshots, README |
| **Muratov Nurbol** | Dev 3 | Book details screen, Google Books API and search, unit tests |
| **Kikhmetov Karimkhan** | Dev 4 | Add-book flow, DataStore preferences, Settings screen, backup UI |

### Dev 1 — Omirzak Bakdaulet
- **Week 12:** Set up the project structure and the app theme (Onest font, color palette, typography). Created the data models (`Book`, `BookStatus`, `Quote`), the first repository with sample data, the ViewModels and `AppViewModelProvider`, and navigation with the top and bottom bars.
- **Week 13:** Moved the app to Room: table entities, DAOs, a singleton database, mappers, and `RoomBookRepository`. Added the preferences repository (theme mode and sort order), `MainViewModel` for the app theme, routes for the Search and Settings screens, and the `coverUrl` field. Connected all repositories through `AppContainer`, reviewed and merged the team's pull requests into `develop`, and merged `develop` into `main`.
- **Week 14:** Built the JSON backup data layer: `BackupRepository`, the backup file model, validating mappers, Gson reading and writing, and `RoomBackupRepository`, which exports and imports inside a database transaction. Added the DAO queries for backup and unit tests for the JSON format and validation, and removed the old in-memory test data.

### Dev 2 — Dauletbai Parassat
- **Week 12:** Built the Library screen: status tabs, book filtering, book cards with reading progress, an empty state for each category, and deleting a book with a long-press confirmation. Wrote the first project README.
- **Week 13:** Added remote book covers with a fallback, the Continue reading card, the sort options sheet with saved sorting, the finished-books grid and reading summary, and Search and Settings buttons on the Library screen.
- **Week 14:** Fixed the Continue reading selection, deletion errors, the delete dialog during rotation, title sorting with Kazakh collation, and progress calculation. Wrote the Week 14 QA checklist, captured the screenshots, and documented the project in the README.

### Dev 3 — Muratov Nurbol
- **Week 12:** Built the Book details screen: book header, progress ring, page editing with validation and +/− controls, adding and deleting quotes, changing the status from a bottom sheet, and restoring drafts after rotation with `SavedStateHandle`. Covered the ViewModel with unit tests.
- **Week 13:** Integrated the Google Books API with Retrofit (endpoints, HTTPS client with timeouts, JSON models, and mapping of missing metadata). Built the Search screen with idle, loading, success, empty, and error states, loading skeletons, retry, cancellation of outdated requests, and an optional API key from local build settings.
- **Week 14:** Connected the shared `BookCover` component to the Search and Book details screens. Wrote unit tests for search (loading, empty results, network, HTTP, and quota errors, stale responses, retry) and for backup JSON round trips.

### Dev 4 — Kikhmetov Karimkhan
- **Week 12:** Built the Add book screen: form validation rules, UI state, ViewModel, the reusable `AppTextField` and `StatusSelector`, and a live preview, with unit tests for validation. Designed the app icon and registered all Onest font weights.
- **Week 13:** Implemented DataStore preferences with tests and built the Settings screen (theme selector, settings rows, ViewModel). Extended Add book to work with Google Books: an entry from search, prefilling the form by volume ID, a banner and loading state, handling a missing page count, saving the cover URL, and returning to the library after saving.
- **Week 14:** Built the backup UI in Settings: export and import rows, a confirmation dialog before replacing the library, progress and result messages with tests, and file pickers connected to the backup repository through `SettingsViewModel`. Added an error message when the theme cannot be saved.

---

## Run the app

1. Install Android Studio and Android SDK 37.
2. Clone the repository:
   ```bash
   git clone https://github.com/parasattt/1004bala.git
   cd 1004bala
   ```
3. Open the project in Android Studio and wait for Gradle sync.
4. Run it on a device or emulator with Android 7.0 (API 24) or newer.

The app works without a Google Books API key, but anonymous searches can hit the request limit. To use your own key, add `GOOGLE_BOOKS_API_KEY=your_key` to `local.properties` (do not commit it).

Run the unit tests:
```bash
./gradlew test
```