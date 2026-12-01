# Week 14 Manual QA Checklist

Run this checklist on a clean app install before the final defense. Record the device/emulator and build used, mark each result, and add a short note for every failure.

**Device / emulator:** Pixel 6 API 34 emulator

**Android version:** API 34

**Runtime observations:** `origin/develop` at `700e012` on Pixel 6 API 34. The later `feature/qa-readme` code changes have not been rechecked on the emulator.

| # | Check | Result | Notes |
| --- | --- | --- | --- |
| 1 | App builds, installs, and opens without crashing. | PASS | Launched from Android Studio on Pixel 6 API 34. This was not a clean-install check. |
| 2 | App builds and starts when `GOOGLE_BOOKS_API_KEY` is absent. | ☐ | |
| 3 | Empty library state is displayed; a book can be added manually and appears on the shelf. | ☐ | |
| 4 | Google Books search returns results; selecting a result pre-fills the add-book form. | ☐ | |
| 5 | Saving a selected search result adds it to the shelf and displays its cover when available. | ☐ | |
| 6 | Book details allow page progress changes; the reading status updates at completion. | ☐ | |
| 7 | A quote can be added and deleted; deleting a book also removes its quotes. | ☐ | |
| 8 | Shelf sorting works by recent order, title, and reading progress. | PARTIAL | Title order and the recent-order setting were observed. Distinct progress values are needed to verify progress ordering. |
| 9 | The selected sort order remains after navigating away and restarting the app. | PARTIAL | Changed the order in Settings and confirmed it on the Library screen. Restart persistence is not checked yet. |
| 10 | Light and dark themes work and remain selected after restarting the app. | ☐ | |
| 11 | In airplane mode, search shows a connection error without crashing; unavailable covers use their fallback. | ☐ | |
| 12 | Rotating the device on each screen does not lose entered data or leave dialogs in a broken state. | ☐ | |
| 13 | Exporting a backup, deleting a book, and importing the backup restores the book and its quotes. | ☐ | |
| 14 | Importing an invalid or unsupported backup shows an error instead of crashing. | ☐ | |
| 15 | Automated unit tests pass with `./gradlew test`. | PASS | Android Studio Gradle task `testDebugUnitTest`: 37 tests passed. |
| 16 | Finished shelf summary and two-column book grid render. | PASS | Verified on the emulator with four finished books. |
| 17 | Remote covers and the no-cover fallback render on the shelf. | PASS | Observed downloaded covers and colored fallback covers in the Library screen. |

## Code review notes

- The Library screen offers Reading, Finished, and Planned tabs and calculates each tab count from the full book list. Recent sorting keeps the DAO order (`createdAt DESC`, newest first); title sorting uses the `kk-KZ` locale; progress sorting is descending. The implementation paths are confirmed by code review, but sort behavior still needs a full runtime check.
- The Room quote entity uses a foreign key to its book with `ON DELETE CASCADE`, so deleting a book also deletes its quotes. The delete flow still needs an end-to-end runtime check.
- The `Book` model requires `totalPages > 0` and keeps `currentPage` between zero and `totalPages`, preventing division by zero and out-of-range progress values. Boundary cases still need runtime verification.
- Gradle defaults `GOOGLE_BOOKS_API_KEY` to an empty string, and the remote repository omits the `key` query parameter when it is blank. Building and searching without a key still need runtime verification.

## Bug notes

Record each issue with the screen, steps to reproduce, expected result, actual result, and severity. Link the corresponding GitHub issue here when one is created.

- **Library - Continue reading:** A book with `0%` progress was shown in the Continue Reading card. The card now selects a book that has started and is not finished. Runtime recheck is still pending.
- **Library - title sorting:** Sorting now uses Kazakh locale collation; runtime verification with mixed Kazakh and Cyrillic titles is pending.

## Screenshot evidence

Capture the library, search, add-book form, book details, and settings in both light and dark themes. Store the images in `docs/screenshots/` and link them from the project README.

Three dark-theme screenshots have been captured and saved in `docs/screenshots/`. Mark a cell complete only when that screen and theme have screenshot evidence:

| Screen | Light | Dark |
| --- | --- | --- |
| Library | ☐ | ☑ (`library-dark.png`) |
| Search | ☐ | ☑ (`search-dark.png`, empty state) |
| Add-book form | ☐ | ☐ |
| Book details | ☐ | ☑ (`book-details-dark.png`) |
| Settings | ☐ | ☐ |
