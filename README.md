# BookWorm

BookWorm is an Android reading tracker and personal library. Readers can organize books by status, track reading progress, save quotes, and discover books through Google Books.

This project was built by a four-person team for CSS 216.

## Features

- Organize books into **Reading**, **Finished**, and **Planned** shelves.
- Add books manually or search Google Books and prefill the book form.
- View book details, update page progress, and save or delete quotes.
- Display online book covers with a fallback cover when an image is unavailable.
- Continue-reading card with reading progress and pages remaining.
- Sort books by recently added, title, or reading progress.
- View finished books in a grid with a total books-read summary.
- Choose a light or dark theme.
- Store books and quotes locally with Room; store theme and sorting preferences with DataStore.
- Export and import book and quote data as JSON through the backup repository; Settings screen controls are still in progress.

## Technology

- Kotlin, Jetpack Compose, and Material 3
- MVVM, `ViewModel`, Coroutines, and `StateFlow`
- Navigation Compose
- Room with KSP
- Preferences DataStore
- Room backed JSON backup repository
- Retrofit, OkHttp, and Gson for Google Books API requests
- Coil 3 for remote book cover images

## Architecture

The app separates its screens, screen state, and data operations:

```text
Compose screens → ViewModels → Repositories → Room / DataStore / Google Books API / JSON backup
```

`AppContainer` creates the repositories and `AppViewModelProvider` supplies them to the ViewModels. Room stores books and quotes on the device. DataStore stores user preferences such as theme and shelf sorting. The backup repository reads and writes book and quote data as JSON through Android's `ContentResolver`.

## Screenshots

Captured QA screenshots belong in [`docs/screenshots/`](docs/screenshots/). Three dark-theme screenshots are currently available; capture the remaining screen and theme combinations from the app before the final QA handoff.

| Screen | Light theme | Dark theme |
| --- | --- | --- |
| Library | Pending | [library-dark.png](docs/screenshots/library-dark.png) |
| Search | Pending | [search-dark.png](docs/screenshots/search-dark.png) |
| Add-book form | `add-book-light.png` | `add-book-dark.png` |
| Book details | Pending | [book-details-dark.png](docs/screenshots/book-details-dark.png) |
| Settings | `settings-light.png` | `settings-dark.png` |

The search image shows the empty search state. Search results, light-theme screens, the add-book form, and Settings still need screenshot evidence.

## Run the app

1. Install Android Studio and Android SDK 37.
2. Clone the repository:

   ```bash
   git clone https://github.com/parasattt/1004bala.git
   cd 1004bala
   ```

3. Open the project in Android Studio and wait for Gradle sync.
4. Run it on an Android device or emulator with API 24 or newer.

Google Books works without an API key for normal development use. If you have a key, set `GOOGLE_BOOKS_API_KEY` in `local.properties` or as an environment variable. Do not commit API keys.

To run the unit tests:

```bash
./gradlew test
```

## Team

| Team member | Role | Contribution |
| --- | --- | --- |
| Omirzak Bakdaulet | Dev 1 | Data layer, Room database, backup data support, and app integration |
| Dauletbai Parassat | Dev 2 | Library screen, shelf covers and sorting, QA, screenshots, and README |
| Muratov Nurbol | Dev 3 | Google Books search, search-result covers, and unit tests |
| Kikhmetov Karimkhan | Dev 4 | Add-book flow, settings, theme selection, and backup controls |

### Dev 2 contribution — Dauletbai Parassat

- **Week 12:** Built the Library screen behavior for filtering books by status, deleting a book with confirmation, and showing an empty-category state.
- **Week 13:** Added the reusable shelf status tabs and book covers, including remote cover loading with a title-and-author fallback when no image is available.
- **Week 14:** Improved the Continue Reading selection, handled sorting and deletion errors, added Kazakh-aware title ordering, and prepared the QA checklist and project documentation. Final manual QA and screenshots are still pending.
