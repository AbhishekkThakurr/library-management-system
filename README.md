# Library Management System

A console-based Java app for managing a small library — add books and members, search the catalogue, issue books to members, take returns, and track due dates.

**Status: Week 4 project, Day 3 of 7 done.**

## Features (Day 3)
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
- Duplicate book IDs and duplicate member IDs are rejected (case-insensitive)
- Blank fields are rejected; total copies must be a whole number of at least 1
- Book copies are tracked in the `Book` model (`borrowCopy` / `returnCopy` / `isAvailable`); each issue is stored as an `Issue` record with issue, due and return dates

## Build plan for the week
| Day | Work |
| --- | --- |
| 1 | Project setup, Book and Member models, add / list books and members ✅ |
| 2 | Search a book or member, issue a book to a member ✅ |
| 3 | Return a book, view issued books, due-date tracking ✅ |
| 4 | Save and load books, members and issues from CSV files |
| 5 | Reports: available vs issued, overdue books, member issue history |
| 6 | Edit, delete records, input validation and a cleaner menu |
| 7 | Final polish, sample data, complete README |

## Concepts used
Classes and objects, `ArrayList`, loops, switch expressions, `Scanner` input, `java.time.LocalDate` with `ChronoUnit.DAYS` for due/overdue/late calculations, `Comparator` sorting by due date, streams for issued/overdue counts, and validation (blank checks, duplicate checks, availability and per-member limit checks, `NumberFormatException` handling for the copies count). Book availability is kept as state on the model itself, so issuing and returning only change `availableCopies`, while the `Issue` list keeps the loan history.

## How to run
```bash
javac Book.java Member.java Issue.java LibraryManagement.java
java LibraryManagement
```

## Example session
```text
===== Library Management System =====
Books: 0  |  Members: 0  |  Issued: 0  |  Overdue: 0
1. Add a book
2. Add a member
3. List all books
4. List all members
5. Search a book
6. Search a member
7. Issue a book to a member
8. Return a book
9. View issued books
10. Exit  (or type 0 / exit / quit)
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
