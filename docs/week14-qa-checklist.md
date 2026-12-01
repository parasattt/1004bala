# Week 14 Manual QA Checklist

This checklist records the emulator run for the Week 14 defense. Repeat the blocked checks once the backup controls are wired into Settings.

**Device / emulator:** Pixel 6 API 34 emulator

**Android version:** API 34

**Builds:** The initial pass used `origin/develop` at `700e012`. The follow-up used the `feature/qa-readme` debug build at `336bffc` and a rebuild with the library rotation fix. The clean install and data changes used a copy with a separate application ID.

| # | Check | Result | Notes |
| --- | --- | --- | --- |
| 1 | App builds, installs, and opens without crashing. | PASS | Assembled, installed, and cold started the clean debug copy on Pixel 6 API 34. |
| 2 | App builds and starts when `GOOGLE_BOOKS_API_KEY` is absent. | PASS | The no-key build opened an empty library. Anonymous search reached Google Books and displayed the request limit error. |
| 3 | Empty library state is displayed; a book can be added manually and appears on the shelf. | PASS | A fresh install showed `0 кітап` and the empty state. A manually added book appeared in Reading. |
| 4 | Google Books search returns results; selecting a result pre-fills the add-book form. | PASS | The configured build returned 20 results for Atomic Habits and filled title, author, and pages after selection. |
| 5 | Saving a selected search result adds it to the shelf and displays its cover when available. | PASS | Saved Atomic Habits (Tamil). Its downloaded cover was visible on the Reading shelf after reopening the app. |
| 6 | Book details allow page progress changes; the reading status updates at completion. | PASS | Saved 20 of 100 pages and saw the Continue Reading card. Saving 100 of 100 pages moved the book to Finished. |
| 7 | A quote can be added and deleted; deleting a book also removes its quotes. | PASS | Added and deleted a quote in Book Details. Added a second quote and verified that deleting the test book removed both rows from Room. |
| 8 | Shelf sorting works by recent order, title, and reading progress. | PASS | Verified the order of three books when changing all three settings. The progress check placed a book at 20% ahead of the two books at 0%. |
| 9 | The selected sort order remains after navigating away and restarting the app. | PASS | Selected title order in Settings. It remained selected on the shelf after a cold start. |
| 10 | Light and dark themes work and remain selected after restarting the app. | PASS | Selected each theme in Settings and verified it after a cold start. |
| 11 | In airplane mode, search shows a connection error without crashing; unavailable covers use their fallback. | PASS | Search showed `Байланыс жоқ` and a retry button. A book without a cover displayed a generated cover. |
| 12 | Rotating the device on each screen does not lose entered data or leave dialogs in a broken state. | PASS | Rotated with the library delete confirmation and settings sort sheet open. Search kept its query, Add Book kept its draft title, and Book Details kept its draft quote. |
| 13 | Exporting a backup, deleting a book, and importing the backup restores the book and its quotes. | BLOCKED | The backup repository is present. Settings still needs to connect the export and import controls. Checked `origin/develop` at `a7d1e09` as well. |
| 14 | Importing an invalid or unsupported backup shows an error instead of crashing. | BLOCKED | The import control needs to be connected in Settings. The earlier unit test run covered JSON validation. |
| 15 | Automated unit tests pass. | PASS | Re-ran `./gradlew --offline test`: 37 passed, none failed or skipped. |
| 16 | Finished shelf summary and two-column book grid render. | PASS | Verified on the emulator with four finished books. |
| 17 | Remote covers and the no-cover fallback render on the shelf. | PASS | Observed downloaded covers and colored fallback covers in the Library screen. |

## Code review notes

- The Library screen offers Reading, Finished, and Planned tabs and calculates each tab count from the full book list. Recent sorting keeps the DAO order (`createdAt DESC`, newest first). Title sorting uses the `kk-KZ` locale. Progress sorting is descending.
- The Room quote entity uses a foreign key to its book with `ON DELETE CASCADE`. The emulator run verified the cascade in the test database.
- The `Book` model requires `totalPages > 0` and keeps `currentPage` between zero and `totalPages`, preventing division by zero and out-of-range progress values. Boundary cases still need runtime verification.
- Gradle defaults `GOOGLE_BOOKS_API_KEY` to an empty string, and the remote repository omits the `key` query parameter when it is blank. The emulator run confirmed that the app starts without a key and handles the anonymous request limit.

## Bug notes

Record each issue with the screen, steps to reproduce, expected result, actual result, and severity. Link the corresponding GitHub issue here when one is created.

- **Library - Continue reading:** A book with `0%` progress was shown in the Continue Reading card. In the follow-up run the card stayed hidden at `0%` and appeared after saving 20 of 100 pages.
- **Library - delete confirmation:** Rotating the device closed the confirmation dialog. Saving the selected book ID in screen state fixed the issue. The dialog stayed open through a portrait and landscape round trip and deleted the intended book on confirmation.
- **Library - title sorting:** Sorting now uses Kazakh locale collation; runtime verification with mixed Kazakh and Cyrillic titles is pending.

## Screenshot evidence

The README links captures of the library, Google Books results, prefilled add-book form, book details, and settings in both themes. The dark empty search capture is included as an additional state.
