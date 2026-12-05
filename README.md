# Library Management System

A console-based Java app for managing a small library — add books and members, search the catalogue, and issue books to members.

**Status: Week 4 project, Day 2 of 7 done.**

## Features (Day 2)
- Add a book with a book ID, title, author, and total copies
- Add a member with a member ID, name, and course
- List all books with available/total copies
- List all members
- Search books by ID, title, or author (case-insensitive, partial matches)
- Search members by ID, name, or course (case-insensitive, partial matches)
- Issue a book to a member: checks the member and book exist, a copy is available, the member does not already have that book, and the member has fewer than 3 active issues; due date is 14 days from the issue date
- Duplicate book IDs and duplicate member IDs are rejected (case-insensitive)
- Blank fields are rejected; total copies must be a whole number of at least 1
- Book copies are tracked in the `Book` model (`borrowCopy` / `returnCopy` / `isAvailable`); each issue is stored as an `Issue` record with issue and due dates, ready for returns on Day 3

## Build plan for the week
| Day | Work |
| --- | --- |
| 1 | Project setup, Book and Member models, add / list books and members ✅ |
| 2 | Search a book or member, issue a book to a member ✅ |
| 3 | Return a book, view issued books, due-date tracking |
| 4 | Save and load books, members and issues from CSV files |
| 5 | Reports: available vs issued, overdue books, member issue history |
| 6 | Edit, delete records, input validation and a cleaner menu |
| 7 | Final polish, sample data, complete README |

## Concepts used
Classes and objects, `ArrayList`, loops, switch expressions, `Scanner` input, `java.time.LocalDate` for issue and due dates, and validation (blank checks, duplicate checks, availability and per-member limit checks, `NumberFormatException` handling for the copies count). Book availability is kept as state on the model itself, so issuing and returning only change `availableCopies`, while the `Issue` list keeps the loan history.

## How to run
```bash
javac Book.java Member.java Issue.java LibraryManagement.java
java LibraryManagement
```

## Example session
```text
===== Library Management System =====
Books: 0  |  Members: 0  |  Issued: 0
1. Add a book
2. Add a member
3. List all books
4. List all members
5. Search a book
6. Search a member
7. Issue a book to a member
8. Exit  (or type 0 / exit / quit)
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

Choose an option: 5
Search by book ID, title or author: java
--- Matching books (1) ---
B101 | Java Programming by James Gosling | 2/2 available

Choose an option: 7
Member ID: M1
Book ID: B101
Issued "Java Programming" to Aarav Sharma. Due back on 2026-12-19 (14 days).

Choose an option: 3
--- Books (1) ---
B101 | Java Programming by James Gosling | 1/2 available
```

Issuing the same book to the same member twice is rejected, an unknown member or book ID is rejected with a clear message, and a member can hold at most 3 books at a time.
