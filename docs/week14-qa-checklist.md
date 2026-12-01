# Week 14 Manual QA Checklist

Run this checklist on a clean app install before the final defense. Record the device/emulator and build used, mark each result, and add a short note for every failure.

**Device / emulator:** TBD  
**Android version:** TBD  
**Build / commit:** TBD

| # | Check | Result | Notes |
| --- | --- | --- | --- |
| 1 | App builds and opens from a clean install without crashing. | ☐ | |
| 2 | App builds and starts when `GOOGLE_BOOKS_API_KEY` is absent. | ☐ | |
| 3 | Empty library state is displayed; a book can be added manually and appears on the shelf. | ☐ | |
| 4 | Google Books search returns results; selecting a result pre-fills the add-book form. | ☐ | |
| 5 | Saving a selected search result adds it to the shelf and displays its cover when available. | ☐ | |
| 6 | Book details allow page progress changes; the reading status updates at completion. | ☐ | |
| 7 | A quote can be added and deleted; deleting a book also removes its quotes. | ☐ | |
| 8 | Shelf sorting works by recent order, title, and reading progress. | ☐ | |
| 9 | The selected sort order remains after navigating away and restarting the app. | ☐ | |
| 10 | Light and dark themes work and remain selected after restarting the app. | ☐ | |
| 11 | In airplane mode, search shows a connection error without crashing; unavailable covers use their fallback. | ☐ | |
| 12 | Rotating the device on each screen does not lose entered data or leave dialogs in a broken state. | ☐ | |
| 13 | Exporting a backup, deleting a book, and importing the backup restores the book and its quotes. | ☐ | |
| 14 | Importing an invalid or unsupported backup shows an error instead of crashing. | ☐ | |
| 15 | Automated unit tests pass with `./gradlew test`. | ☐ | |

## Bug notes

Record each issue with the screen, steps to reproduce, expected result, actual result, and severity. Link the corresponding GitHub issue here when one is created.

- None recorded yet.

## Screenshot evidence

Capture the library, search, add-book form, book details, and settings in both light and dark themes. Store the images in `docs/screenshots/` and link them from the project README.
