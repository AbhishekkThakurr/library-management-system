# Library Management System

A console-based Java app for managing a small library — add books and members, list what is available, and (over the coming days) issue and return books.

**Status: Week 4 project, Day 1 of 7 done.**

## Features (Day 1)
- Add a book with a book ID, title, author, and total copies
- Add a member with a member ID, name, and course
- List all books with available/total copies
- List all members
- Duplicate book IDs and duplicate member IDs are rejected (case-insensitive)
- Blank fields are rejected; total copies must be a whole number of at least 1
- Book copies are tracked in the `Book` model (`borrowCopy` / `returnCopy` / `isAvailable`) ready for issuing on Day 2

## Build plan for the week
| Day | Work |
| --- | --- |
| 1 | Project setup, Book and Member models, add / list books and members ✅ |
| 2 | Search a book or member, issue a book to a member |
| 3 | Return a book, view issued books, due-date tracking |
| 4 | Save and load books, members and issues from CSV files |
| 5 | Reports: available vs issued, overdue books, member issue history |
| 6 | Edit, delete records, input validation and a cleaner menu |
| 7 | Final polish, sample data, complete README |

## Concepts used
Classes and objects, `ArrayList`, loops, switch expressions, `Scanner` input, and basic validation (blank checks, duplicate checks, `NumberFormatException` handling for the copies count). Book availability is kept as state on the model itself, so issuing and returning later only change `availableCopies`.

## How to run
```bash
javac Book.java Member.java LibraryManagement.java
java LibraryManagement
```

## Example session
```text
===== Library Management System =====
Books: 0  |  Members: 0
1. Add a book
2. Add a member
3. List all books
4. List all members
5. Exit  (or type 0 / exit / quit)
Choose an option: 1
Book ID: B101
Title: Java Programming
Author: James Gosling
Total copies: 3
Book added: Java Programming (3 copies).

Choose an option: 2
Member ID: M1
Name: Aarav Sharma
Course: BE-CSE
Member added: Aarav Sharma.

Choose an option: 3
--- Books (1) ---
B101 | Java Programming by James Gosling | 3/3 available

Choose an option: 4
--- Members (1) ---
M1 | Aarav Sharma | BE-CSE
```

Adding the same book ID or member ID again is rejected, a copies count of `0` or a non-number like `abc` is rejected with a clear message, and listing before anything is added tells you what to do first.
