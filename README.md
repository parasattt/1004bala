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

The screenshots below were captured on a Pixel 6 emulator running Android 14. See the [Week 14 QA checklist](docs/week14-qa-checklist.md) for the verification results.

| Screen | Light theme | Dark theme |
| --- | --- | --- |
| Library | [Light](docs/screenshots/library-light.png) | [Dark](docs/screenshots/library-dark.png) |
| Google Books results | [Light](docs/screenshots/search-light.png) | [Dark](docs/screenshots/search-results-dark.png) |
| Add book from Google Books | [Light](docs/screenshots/add-book-light.png) | [Dark](docs/screenshots/add-book-dark.png) |
| Book details | [Light](docs/screenshots/book-details-light.png) | [Dark](docs/screenshots/book-details-dark.png) |
| Settings | [Light](docs/screenshots/settings-light.png) | [Dark](docs/screenshots/settings-dark.png) |

The [empty search screen](docs/screenshots/search-dark.png) is also available.

## Run the app

1. Install Android Studio and Android SDK 37.
2. Clone the repository:

   ```bash
   git clone https://github.com/parasattt/1004bala.git
   cd 1004bala
   ```

3. Open the project in Android Studio and wait for Gradle sync.
4. Run it on an Android device or emulator with API 24 or newer.

The app builds and starts without a Google Books API key. Anonymous searches may hit the Google Books request limit. Set `GOOGLE_BOOKS_API_KEY` in `local.properties` or as an environment variable to use your own quota. Keep the key out of Git.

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
- **Week 14:** Fixed the Continue Reading selection and the delete confirmation during rotation, improved shelf sorting, and documented the QA results and screenshots.
