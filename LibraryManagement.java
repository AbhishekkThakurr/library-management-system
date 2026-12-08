import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Scanner;

public class LibraryManagement {
    private static final int LOAN_DAYS = 14;
    private static final int MAX_ACTIVE_ISSUES_PER_MEMBER = 3;

    private final List<Book> books = new ArrayList<>();
    private final List<Member> members = new ArrayList<>();
    private final List<Issue> issues = new ArrayList<>();
    private final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        new LibraryManagement().run();
    }

    private void run() {
        loadSavedData();
        boolean running = true;
        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> addBook();
                case "2" -> addMember();
                case "3" -> listBooks();
                case "4" -> listMembers();
                case "5" -> searchBook();
                case "6" -> searchMember();
                case "7" -> issueBook();
                case "8" -> returnBook();
                case "9" -> listIssuedBooks();
                case "10" -> saveData();
                case "11" -> loadData();
                case "12" -> reportsMenu();
                case "13", "0", "exit", "quit" -> running = false;
                default -> System.out.println("Invalid choice. Enter a number from the menu.");
            }
        }
        saveData();
        System.out.println("Goodbye!");
    }

    /** Loads saved data at startup, so books, members and issues survive closing the app. Day 4. */
    private void loadSavedData() {
        books.addAll(LibraryStorage.loadBooks());
        members.addAll(LibraryStorage.loadMembers());
        issues.addAll(LibraryStorage.loadIssues());
        int total = books.size() + members.size() + issues.size();
        if (total > 0) {
            System.out.println("Loaded saved data: " + books.size() + " book(s), "
                    + members.size() + " member(s), " + issues.size() + " issue(s).");
        }
    }

    /** Writes all data to books.csv, members.csv and issues.csv. Day 4. */
    private void saveData() {
        LibraryStorage.saveBooks(books);
        LibraryStorage.saveMembers(members);
        LibraryStorage.saveIssues(issues);
        System.out.println("Saved: " + books.size() + " book(s), " + members.size()
                + " member(s), " + issues.size() + " issue(s) to books.csv, members.csv, issues.csv.");
    }

    /** Reloads data from the CSV files, replacing what is currently in memory. Day 4. */
    private void loadData() {
        books.clear();
        members.clear();
        issues.clear();
        loadSavedData();
    }

    private void printMenu() {
        LocalDate today = LocalDate.now();
        long activeIssues = issues.stream().filter(issue -> !issue.isReturned()).count();
        long overdueIssues = issues.stream().filter(issue -> issue.isOverdue(today)).count();
        System.out.println();
        System.out.println("===== Library Management System =====");
        System.out.println("Books: " + books.size() + "  |  Members: " + members.size()
                + "  |  Issued: " + activeIssues + "  |  Overdue: " + overdueIssues);
        System.out.println("1. Add a book");
        System.out.println("2. Add a member");
        System.out.println("3. List all books");
        System.out.println("4. List all members");
        System.out.println("5. Search a book");
        System.out.println("6. Search a member");
        System.out.println("7. Issue a book to a member");
        System.out.println("8. Return a book");
        System.out.println("9. View issued books");
        System.out.println("10. Save data to CSV files");
        System.out.println("11. Load data from CSV files");
        System.out.println("12. Reports (available vs issued, overdue, member history)");
        System.out.println("13. Exit  (or type 0 / exit / quit)");
        System.out.print("Choose an option: ");
    }

    private void addBook() {
        System.out.print("Book ID: ");
        String bookId = scanner.nextLine().trim();
        if (bookId.isBlank()) {
            System.out.println("Book ID cannot be blank.");
            return;
        }
        if (findBook(bookId) != null) {
            System.out.println("A book with ID " + bookId + " already exists.");
            return;
        }

        System.out.print("Title: ");
        String title = scanner.nextLine().trim();
        if (title.isBlank()) {
            System.out.println("Title cannot be blank.");
            return;
        }

        System.out.print("Author: ");
        String author = scanner.nextLine().trim();
        if (author.isBlank()) {
            System.out.println("Author cannot be blank.");
            return;
        }

        System.out.print("Total copies: ");
        String copiesText = scanner.nextLine().trim();
        int totalCopies;
        try {
            totalCopies = Integer.parseInt(copiesText);
        } catch (NumberFormatException e) {
            System.out.println("Total copies must be a whole number.");
            return;
        }
        if (totalCopies <= 0) {
            System.out.println("Total copies must be at least 1.");
            return;
        }

        books.add(new Book(bookId, title, author, totalCopies));
        System.out.println("Book added: " + title + " (" + totalCopies + " copies).");
    }

    private void addMember() {
        System.out.print("Member ID: ");
        String memberId = scanner.nextLine().trim();
        if (memberId.isBlank()) {
            System.out.println("Member ID cannot be blank.");
            return;
        }
        if (findMember(memberId) != null) {
            System.out.println("A member with ID " + memberId + " already exists.");
            return;
        }

        System.out.print("Name: ");
        String name = scanner.nextLine().trim();
        if (name.isBlank()) {
            System.out.println("Name cannot be blank.");
            return;
        }

        System.out.print("Course: ");
        String course = scanner.nextLine().trim();
        if (course.isBlank()) {
            System.out.println("Course cannot be blank.");
            return;
        }

        members.add(new Member(memberId, name, course));
        System.out.println("Member added: " + name + ".");
    }

    private void listBooks() {
        if (books.isEmpty()) {
            System.out.println("No books yet. Add a book first (option 1).");
            return;
        }
        System.out.println("--- Books (" + books.size() + ") ---");
        for (Book book : books) {
            System.out.println(book);
        }
    }

    private void listMembers() {
        if (members.isEmpty()) {
            System.out.println("No members yet. Add a member first (option 2).");
            return;
        }
        System.out.println("--- Members (" + members.size() + ") ---");
        for (Member member : members) {
            System.out.println(member);
        }
    }

    private void searchBook() {
        if (books.isEmpty()) {
            System.out.println("No books yet. Add a book first (option 1).");
            return;
        }
        System.out.print("Search by book ID, title or author: ");
        String keyword = scanner.nextLine().trim().toLowerCase();
        if (keyword.isBlank()) {
            System.out.println("Search text cannot be blank.");
            return;
        }
        List<Book> matches = new ArrayList<>();
        for (Book book : books) {
            if (book.getBookId().toLowerCase().contains(keyword)
                    || book.getTitle().toLowerCase().contains(keyword)
                    || book.getAuthor().toLowerCase().contains(keyword)) {
                matches.add(book);
            }
        }
        if (matches.isEmpty()) {
            System.out.println("No books matched \"" + keyword + "\".");
            return;
        }
        System.out.println("--- Matching books (" + matches.size() + ") ---");
        for (Book book : matches) {
            System.out.println(book);
        }
    }

    private void searchMember() {
        if (members.isEmpty()) {
            System.out.println("No members yet. Add a member first (option 2).");
            return;
        }
        System.out.print("Search by member ID, name or course: ");
        String keyword = scanner.nextLine().trim().toLowerCase();
        if (keyword.isBlank()) {
            System.out.println("Search text cannot be blank.");
            return;
        }
        List<Member> matches = new ArrayList<>();
        for (Member member : members) {
            if (member.getMemberId().toLowerCase().contains(keyword)
                    || member.getName().toLowerCase().contains(keyword)
                    || member.getCourse().toLowerCase().contains(keyword)) {
                matches.add(member);
            }
        }
        if (matches.isEmpty()) {
            System.out.println("No members matched \"" + keyword + "\".");
            return;
        }
        System.out.println("--- Matching members (" + matches.size() + ") ---");
        for (Member member : matches) {
            System.out.println(member);
        }
    }

    private void issueBook() {
        if (books.isEmpty()) {
            System.out.println("No books yet. Add a book first (option 1).");
            return;
        }
        if (members.isEmpty()) {
            System.out.println("No members yet. Add a member first (option 2).");
            return;
        }

        System.out.print("Member ID: ");
        String memberId = scanner.nextLine().trim();
        Member member = findMember(memberId);
        if (member == null) {
            System.out.println("No member with ID " + memberId + " found.");
            return;
        }

        System.out.print("Book ID: ");
        String bookId = scanner.nextLine().trim();
        Book book = findBook(bookId);
        if (book == null) {
            System.out.println("No book with ID " + bookId + " found.");
            return;
        }

        if (!book.isAvailable()) {
            System.out.println("No copies of \"" + book.getTitle() + "\" are available right now.");
            return;
        }

        if (hasActiveIssue(member.getMemberId(), book.getBookId())) {
            System.out.println(member.getName() + " already has \"" + book.getTitle() + "\" issued.");
            return;
        }

        if (activeIssueCount(member.getMemberId()) >= MAX_ACTIVE_ISSUES_PER_MEMBER) {
            System.out.println(member.getName() + " already has " + MAX_ACTIVE_ISSUES_PER_MEMBER
                    + " books issued. Return one before issuing another.");
            return;
        }

        if (!book.borrowCopy()) {
            System.out.println("No copies of \"" + book.getTitle() + "\" are available right now.");
            return;
        }

        LocalDate today = LocalDate.now();
        LocalDate dueDate = today.plusDays(LOAN_DAYS);
        issues.add(new Issue(book.getBookId(), member.getMemberId(), today, dueDate));
        System.out.println("Issued \"" + book.getTitle() + "\" to " + member.getName()
                + ". Due back on " + dueDate + " (" + LOAN_DAYS + " days).");
    }

    private void returnBook() {
        List<Issue> active = activeIssues();
        if (active.isEmpty()) {
            System.out.println("No books are issued right now. Issue a book first (option 7).");
            return;
        }

        System.out.print("Member ID: ");
        String memberId = scanner.nextLine().trim();
        Member member = findMember(memberId);
        if (member == null) {
            System.out.println("No member with ID " + memberId + " found.");
            return;
        }

        System.out.print("Book ID: ");
        String bookId = scanner.nextLine().trim();
        Book book = findBook(bookId);
        if (book == null) {
            System.out.println("No book with ID " + bookId + " found.");
            return;
        }

        Issue issue = findActiveIssue(member.getMemberId(), book.getBookId());
        if (issue == null) {
            System.out.println(member.getName() + " does not have \"" + book.getTitle()
                    + "\" issued. Nothing to return.");
            return;
        }

        LocalDate today = LocalDate.now();
        issue.markReturned(today);
        if (!book.returnCopy()) {
            System.out.println("Note: available copies were already at the total for \""
                    + book.getTitle() + "\"; the return was still recorded.");
        }

        long late = issue.lateDays();
        if (late > 0) {
            System.out.println("Returned \"" + book.getTitle() + "\" from " + member.getName()
                    + " on " + today + ". It was " + late + (late == 1 ? " day" : " days")
                    + " late (due " + issue.getDueDate() + ").");
        } else {
            System.out.println("Returned \"" + book.getTitle() + "\" from " + member.getName()
                    + " on " + today + ". On time (due " + issue.getDueDate() + ").");
        }
    }

    private void listIssuedBooks() {
        List<Issue> active = activeIssues();
        if (active.isEmpty()) {
            System.out.println("No books are issued right now.");
            return;
        }
        active.sort(Comparator.comparing(Issue::getDueDate));
        LocalDate today = LocalDate.now();
        long overdue = active.stream().filter(issue -> issue.isOverdue(today)).count();
        System.out.println("--- Issued books (" + active.size() + ", overdue: " + overdue
                + ") — sorted by due date ---");
        for (Issue issue : active) {
            System.out.println(formatIssueLine(issue, today));
        }
    }

    private String formatIssueLine(Issue issue, LocalDate today) {
        Book book = findBook(issue.getBookId());
        Member member = findMember(issue.getMemberId());
        String title = book != null ? book.getTitle() : issue.getBookId();
        String name = member != null ? member.getName() : issue.getMemberId();
        long daysLeft = issue.daysUntilDue(today);
        String dueText;
        if (daysLeft > 0) {
            dueText = "due " + issue.getDueDate() + " (in " + daysLeft
                    + (daysLeft == 1 ? " day" : " days") + ")";
        } else if (daysLeft == 0) {
            dueText = "due " + issue.getDueDate() + " (due today)";
        } else {
            long overdue = issue.overdueDays(today);
            dueText = "OVERDUE since " + issue.getDueDate() + " (" + overdue
                    + (overdue == 1 ? " day" : " days") + " overdue)";
        }
        return String.format("%s | \"%s\" -> %s (%s) | issued %s | %s",
                issue.getBookId(), title, name, issue.getMemberId(),
                issue.getIssueDate(), dueText);
    }

    /** Reports sub-menu. Day 5: available vs issued, overdue books, member issue history. */
    private void reportsMenu() {
        System.out.println("--- Reports ---");
        System.out.println("1. Available vs issued");
        System.out.println("2. Overdue books");
        System.out.println("3. Member issue history");
        System.out.println("0. Back to main menu");
        System.out.print("Choose a report: ");
        String choice = scanner.nextLine().trim();
        switch (choice) {
            case "1" -> LibraryReports.printAvailabilityReport(books, issues);
            case "2" -> LibraryReports.printOverdueReport(books, members, issues, LocalDate.now());
            case "3" -> memberHistoryReport();
            case "0" -> System.out.println("Back to main menu.");
            default -> System.out.println("Invalid choice. Enter 1, 2, 3 or 0.");
        }
    }

    /** Asks for a member ID, then prints that member's full issue history. Day 5. */
    private void memberHistoryReport() {
        if (members.isEmpty()) {
            System.out.println("No members yet. Add a member first (option 2).");
            return;
        }
        System.out.print("Member ID: ");
        String memberId = scanner.nextLine().trim();
        Member member = findMember(memberId);
        if (member == null) {
            System.out.println("No member with ID " + memberId + " found.");
            return;
        }
        LibraryReports.printMemberHistory(member, books, issues, LocalDate.now());
    }

    private List<Issue> activeIssues() {
        List<Issue> active = new ArrayList<>();
        for (Issue issue : issues) {
            if (!issue.isReturned()) {
                active.add(issue);
            }
        }
        return active;
    }

    private Issue findActiveIssue(String memberId, String bookId) {
        for (Issue issue : issues) {
            if (!issue.isReturned()
                    && issue.getMemberId().equalsIgnoreCase(memberId)
                    && issue.getBookId().equalsIgnoreCase(bookId)) {
                return issue;
            }
        }
        return null;
    }

    private boolean hasActiveIssue(String memberId, String bookId) {
        return findActiveIssue(memberId, bookId) != null;
    }

    private long activeIssueCount(String memberId) {
        long count = 0;
        for (Issue issue : issues) {
            if (!issue.isReturned() && issue.getMemberId().equalsIgnoreCase(memberId)) {
                count++;
            }
        }
        return count;
    }

    private Book findBook(String bookId) {
        for (Book book : books) {
            if (book.getBookId().equalsIgnoreCase(bookId)) {
                return book;
            }
        }
        return null;
    }

    private Member findMember(String memberId) {
        for (Member member : members) {
            if (member.getMemberId().equalsIgnoreCase(memberId)) {
                return member;
            }
        }
        return null;
    }
}
