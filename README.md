# Library Management System

A console-based Java app for managing a small library — add books and members, search the catalogue, issue books to members, take returns, and track due dates.

**Status: Week 4 project, complete (Day 7 of 7 done).**

## Features
- Add a book with a book ID, title, author, and total copies
- Add a member with a member ID, name, and course
- List all books with available/total copies
- List all members
- Search books by ID, title, or author (case-insensitive, partial matches)
- Search members by ID, name, or course (case-insensitive, partial matches)
- Issue a book to a member: checks the member and book exist, a copy is available, the member does not already have that book, and the member has fewer than 3 active issues; due date is 14 days from the issue date
- Return a book: finds the member's active issue for that book, records today's return date, restores one available copy, and reports on-time or how many days late it was; returning a book the member does not have issued is rejected
- View issued books: every active issue with book title, member name, issue date and due status — due in N days, due today, or overdue by N days — sorted by due date, with an overdue count
- Due-date tracking: the menu header shows issued and overdue counts; `Issue` computes days until due, overdue days and late days with `java.time.temporal.ChronoUnit`
- CSV save/load: books, members and issues are saved to `books.csv`, `members.csv` and `issues.csv` — automatically when the app starts and exits, and on demand from menu options 10 (save) and 11 (load); data survives closing the app, including available-copy counts and returned-issue history
- Reports (menu option 12, in `LibraryReports`): available vs issued — title/copy totals, fully available / partly issued / fully issued counts, and one line per book sorted by title; overdue books — most overdue first, with the member holding each book; and member issue history — active and returned loans newest first, with late-return and overdue-now counts. Reports are read-only and warn if active issue records do not match copies out
- Edit a book (menu 13): title, author and total copies — blank keeps the current value; total copies cannot go below the copies issued right now, and available copies adjust by the same amount
- Edit a member (menu 14): name and course, blank keeps the current value
- Delete a book / member (menu 15 / 16): asks for an explicit `y` confirmation and is refused while that book or member has active issues, so a loan never points at a deleted record; returned history is kept
- Input validation (`InputValidator`): IDs may use only letters, digits, `-` or `_` (no spaces or commas, so CSV columns stay intact), text fields are trimmed with repeated spaces collapsed, and total copies must be a whole number from 1 to 1000
- Cleaner grouped menu: books/members, issue/return, data/reports, and edit/delete sections; exit is option 17 (0 / exit / quit also work, in any case)
- Sample data (Day 7): 6 books, 5 members and 5 issues shipped as `books.csv` / `members.csv` / `issues.csv` so the app is explorable on first run, plus menu option 18 to reload the sample data any time (`SampleData`); it asks for confirmation before replacing existing data
- Final polish (Day 7): book list sorted by title and member list sorted by name (case-insensitive), and if input ends at the menu the app saves and exits cleanly instead of crashing
- Duplicate book IDs and duplicate member IDs are rejected (case-insensitive)
- Blank fields are rejected; total copies must be a whole number of at least 1
- Book copies are tracked in the `Book` model (`borrowCopy` / `returnCopy` / `isAvailable`); each issue is stored as an `Issue` record with issue, due and return dates
- A missing CSV file simply means "nothing saved yet" — it is not an error; a malformed line is skipped with a warning instead of crashing the load, and commas inside values are saved as spaces so the columns stay intact

## Build plan for the week
| Day | Work |
| --- | --- |
| 1 | Project setup, Book and Member models, add / list books and members ✅ |
| 2 | Search a book or member, issue a book to a member ✅ |
| 3 | Return a book, view issued books, due-date tracking ✅ |
| 4 | Save and load books, members and issues from CSV files ✅ |
| 5 | Reports: available vs issued, overdue books, member issue history ✅ |
| 6 | Edit, delete records, input validation and a cleaner menu ✅ |
| 7 | Final polish, sample data, complete README ✅ |

## Concepts used
Classes and objects, `ArrayList`, loops, switch expressions, `Scanner` input, `java.time.LocalDate` with `ChronoUnit.DAYS` for due/overdue/late calculations, `Comparator` sorting by due date, streams for issued/overdue counts, and validation (blank checks, duplicate checks, availability and per-member limit checks). Day 6 moves the shared checks into an `InputValidator` utility class (ID format, text cleanup, ranged integer parsing, yes/no confirmation) and adds guarded setters on `Book`/`Member`, so edits reject blank values and a total-copies edit can never go below the copies currently issued. File I/O with `BufferedReader` / `PrintWriter` and try-with-resources for the CSV save/load in `LibraryStorage`, `LocalDate.parse` for dates read back from files, and a second `Book` constructor that restores the available-copies count when loading (clamped to 0..totalCopies, so a damaged save file can never create an impossible book). Reports live in a separate `LibraryReports` class of static, read-only methods, using `Comparator` sorting (by title, by overdue days, by issue date) and stream counts. Book availability is kept as state on the model itself, so issuing and returning only change `availableCopies`, while the `Issue` list keeps the loan history. Day 7 adds a `SampleData` helper that builds the starter books, members and issues in code (the same data as the shipped CSVs, including an overdue loan and a late return so the reports have something to show), sorted list views with `Comparator.comparing` and case-insensitive ordering, and a `NoSuchElementException` guard so end-of-input at the menu saves and exits cleanly.

## How to run
```bash
javac Book.java Member.java Issue.java LibraryStorage.java LibraryReports.java InputValidator.java SampleData.java LibraryManagement.java
java LibraryManagement
```

## Sample data
The repo ships with sample data so every feature can be tried immediately:

- Books: 6 titles, 11 copies total, 8 available — `B103` Data Structures in C is fully issued, `B101` and `B102` are partly issued, and `B104`, `B105`, `B106` are fully available
- Members: Aarav Sharma, Priya Verma and Ishita Verma (BE-CSE), Rohan Gupta (BCA), Kabir Mehta (BTech ECE)
- Issues: 3 active (Priya Verma's Data Structures in C is overdue since 2026-12-04) and 2 returned (one 3 days late, one on time), so the issued-books view and all three reports have entries

Data is saved automatically on exit. Deleting the CSV files starts the library empty again, or use menu option 18 to restore the sample data (it asks for confirmation before replacing existing data).

## Data files
- `books.csv` — `bookId,title,author,totalCopies,availableCopies`
- `members.csv` — `memberId,name,course`
- `issues.csv` — `bookId,memberId,issueDate,dueDate,returnDate` where `returnDate` is empty while the book is still issued

## Example session (starting from an empty library)
```text
===== Library Management System =====
Books: 0  |  Members: 0  |  Issued: 0  |  Overdue: 0
-- Books and members --
1. Add a book            2. Add a member
3. List all books        4. List all members
5. Search a book         6. Search a member
-- Issue and return --
7. Issue a book          8. Return a book
9. View issued books
-- Data and reports --
10. Save to CSV          11. Load from CSV
12. Reports (available vs issued, overdue, member history)
18. Load sample data
-- Edit and delete --
13. Edit a book          14. Edit a member
15. Delete a book        16. Delete a member
17. Exit  (or type 0 / exit / quit)
Choose an option: 1
Book ID: B101
Title: Java Programming
Author: James Gosling
Total copies: 2
Book added: Java Programming (2 copies).

Choose an option: 2
Member ID: M1
Name: Aarav Sharma
Course: BE-CSE
Member added: Aarav Sharma.

Choose an option: 7
Member ID: M1
Book ID: B101
Issued "Java Programming" to Aarav Sharma. Due back on 2026-12-20 (14 days).

Choose an option: 9
--- Issued books (1, overdue: 0) — sorted by due date ---
B101 | "Java Programming" -> Aarav Sharma (M1) | issued 2026-12-06 | due 2026-12-20 (in 14 days)

Choose an option: 8
Member ID: M1
Book ID: B101
Returned "Java Programming" from Aarav Sharma on 2026-12-06. On time (due 2026-12-20).

Choose an option: 3
--- Books (1) ---
B101 | Java Programming by James Gosling | 2/2 available
```

Issuing the same book to the same member twice is rejected, an unknown member or book ID is rejected with a clear message, a member can hold at most 3 books at a time, and returning a book that is not issued to that member is rejected. A late return reports how many days late it was, and the issued-books view marks overdue loans clearly.
