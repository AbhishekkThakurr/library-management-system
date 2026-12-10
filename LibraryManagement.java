import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;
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
            String choice;
            try {
                choice = scanner.nextLine().trim().toLowerCase();
            } catch (NoSuchElementException e) {
                // Input ended (for example a piped script ran out of
                // lines): save and exit cleanly instead of crashing.
                System.out.println();
                break;
            }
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
                case "13" -> editBook();
                case "14" -> editMember();
                case "15" -> deleteBook();
                case "16" -> deleteMember();
                case "18" -> loadSampleData();
                case "17", "0", "exit", "quit" -> running = false;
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

    /**
     * Replaces the current data with the Day 7 sample data (the same
     * books, members and issues shipped in the CSV files). Asks for
     * confirmation first when there is data to lose.
     */
    private void loadSampleData() {
        if (!books.isEmpty() || !members.isEmpty() || !issues.isEmpty()) {
            if (!confirm("Replace the current books, members and issues with sample data?")) {
                System.out.println("Sample data not loaded.");
                return;
            }
        }
        books.clear();
        members.clear();
        issues.clear();
        books.addAll(SampleData.sampleBooks());
        members.addAll(SampleData.sampleMembers());
        issues.addAll(SampleData.sampleIssues());
        System.out.println("Sample data loaded: " + books.size() + " book(s), "
                + members.size() + " member(s), " + issues.size() + " issue(s).");
    }

    private void printMenu() {
        LocalDate today = LocalDate.now();
        long activeIssues = issues.stream().filter(issue -> !issue.isReturned()).count();
        long overdueIssues = issues.stream().filter(issue -> issue.isOverdue(today)).count();
        System.out.println();
        System.out.println("===== Library Management System =====");
        System.out.println("Books: " + books.size() + "  |  Members: " + members.size()
                + "  |  Issued: " + activeIssues + "  |  Overdue: " + overdueIssues);
        System.out.println("-- Books and members --");
        System.out.println("1. Add a book            2. Add a member");
        System.out.println("3. List all books        4. List all members");
        System.out.println("5. Search a book         6. Search a member");
        System.out.println("-- Issue and return --");
        System.out.println("7. Issue a book          8. Return a book");
        System.out.println("9. View issued books");
        System.out.println("-- Data and reports --");
        System.out.println("10. Save to CSV          11. Load from CSV");
        System.out.println("12. Reports (available vs issued, overdue, member history)");
        System.out.println("18. Load sample data");
        System.out.println("-- Edit and delete --");
        System.out.println("13. Edit a book          14. Edit a member");
        System.out.println("15. Delete a book        16. Delete a member");
        System.out.println("17. Exit  (or type 0 / exit / quit)");
        System.out.print("Choose an option: ");
    }

    private void addBook() {
        System.out.print("Book ID: ");
        String bookId = scanner.nextLine().trim();
        if (!InputValidator.isValidId(bookId)) {
            System.out.println("Book ID must use only letters, digits, '-' or '_' (no spaces or commas).");
            return;
        }
        if (findBook(bookId) != null) {
            System.out.println("A book with ID " + bookId + " already exists.");
            return;
        }

        System.out.print("Title: ");
        String title = InputValidator.cleanText(scanner.nextLine());
        if (title.isBlank()) {
            System.out.println("Title cannot be blank.");
            return;
        }

        System.out.print("Author: ");
        String author = InputValidator.cleanText(scanner.nextLine());
        if (author.isBlank()) {
            System.out.println("Author cannot be blank.");
            return;
        }

        System.out.print("Total copies: ");
        Integer totalCopies = InputValidator.parseIntInRange(
                scanner.nextLine(), 1, InputValidator.MAX_TOTAL_COPIES);
        if (totalCopies == null) {
            System.out.println("Total copies must be a whole number from 1 to "
                    + InputValidator.MAX_TOTAL_COPIES + ".");
            return;
        }

        books.add(new Book(bookId, title, author, totalCopies));
        System.out.println("Book added: " + title + " (" + totalCopies + " copies).");
    }

    private void addMember() {
        System.out.print("Member ID: ");
        String memberId = scanner.nextLine().trim();
        if (!InputValidator.isValidId(memberId)) {
            System.out.println("Member ID must use only letters, digits, '-' or '_' (no spaces or commas).");
            return;
        }
        if (findMember(memberId) != null) {
            System.out.println("A member with ID " + memberId + " already exists.");
            return;
        }

        System.out.print("Name: ");
        String name = InputValidator.cleanText(scanner.nextLine());
        if (name.isBlank()) {
            System.out.println("Name cannot be blank.");
            return;
        }

        System.out.print("Course: ");
        String course = InputValidator.cleanText(scanner.nextLine());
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
        List<Book> sorted = new ArrayList<>(books);
        sorted.sort(Comparator.comparing(Book::getTitle, String.CASE_INSENSITIVE_ORDER));
        for (Book book : sorted) {
            System.out.println(book);
        }
    }

    private void listMembers() {
        if (members.isEmpty()) {
            System.out.println("No members yet. Add a member first (option 2).");
            return;
        }
        System.out.println("--- Members (" + members.size() + ") ---");
        List<Member> sorted = new ArrayList<>(members);
        sorted.sort(Comparator.comparing(Member::getName, String.CASE_INSENSITIVE_ORDER));
        for (Member member : sorted) {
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


    /** Edits a book's title, author or total copies. Blank keeps the current value. Day 6. */
    private void editBook() {
        if (books.isEmpty()) {
            System.out.println("No books yet. Add a book first (option 1).");
            return;
        }
        System.out.print("Book ID to edit: ");
        Book book = findBook(scanner.nextLine().trim());
        if (book == null) {
            System.out.println("No book with that ID found.");
            return;
        }
        System.out.println("Editing: " + book);
        System.out.println("Press Enter to keep the current value.");

        System.out.print("New title [" + book.getTitle() + "]: ");
        String title = InputValidator.cleanText(scanner.nextLine());
        if (!title.isBlank() && !book.setTitle(title)) {
            System.out.println("Title was not changed.");
        }

        System.out.print("New author [" + book.getAuthor() + "]: ");
        String author = InputValidator.cleanText(scanner.nextLine());
        if (!author.isBlank() && !book.setAuthor(author)) {
            System.out.println("Author was not changed.");
        }

        System.out.print("New total copies [" + book.getTotalCopies()
                + "] (" + book.getIssuedCopies() + " issued now): ");
        String copiesText = scanner.nextLine().trim();
        if (!copiesText.isBlank()) {
            Integer totalCopies = InputValidator.parseIntInRange(
                    copiesText, 1, InputValidator.MAX_TOTAL_COPIES);
            if (totalCopies == null) {
                System.out.println("Total copies must be a whole number from 1 to "
                        + InputValidator.MAX_TOTAL_COPIES + ". Copies were not changed.");
            } else if (!book.setTotalCopies(totalCopies)) {
                System.out.println("Total copies cannot be less than the "
                        + book.getIssuedCopies() + " copies issued right now. Copies were not changed.");
            }
        }
        System.out.println("Book updated: " + book);
    }

    /** Edits a member's name or course. Blank keeps the current value. Day 6. */
    private void editMember() {
        if (members.isEmpty()) {
            System.out.println("No members yet. Add a member first (option 2).");
            return;
        }
        System.out.print("Member ID to edit: ");
        Member member = findMember(scanner.nextLine().trim());
        if (member == null) {
            System.out.println("No member with that ID found.");
            return;
        }
        System.out.println("Editing: " + member);
        System.out.println("Press Enter to keep the current value.");

        System.out.print("New name [" + member.getName() + "]: ");
        String name = InputValidator.cleanText(scanner.nextLine());
        if (!name.isBlank() && !member.setName(name)) {
            System.out.println("Name was not changed.");
        }

        System.out.print("New course [" + member.getCourse() + "]: ");
        String course = InputValidator.cleanText(scanner.nextLine());
        if (!course.isBlank() && !member.setCourse(course)) {
            System.out.println("Course was not changed.");
        }
        System.out.println("Member updated: " + member);
    }

    /**
     * Deletes a book after confirmation. Refused while copies are issued,
     * so a loan can never point at a book that no longer exists; returned
     * history is kept and shows the book ID. Day 6.
     */
    private void deleteBook() {
        if (books.isEmpty()) {
            System.out.println("No books yet. Add a book first (option 1).");
            return;
        }
        System.out.print("Book ID to delete: ");
        Book book = findBook(scanner.nextLine().trim());
        if (book == null) {
            System.out.println("No book with that ID found.");
            return;
        }
        long active = activeIssueCountForBook(book.getBookId());
        if (active > 0) {
            System.out.println("Cannot delete \"" + book.getTitle() + "\": " + active
                    + " cop" + (active == 1 ? "y is" : "ies are")
                    + " issued right now. Take the returns first.");
            return;
        }
        if (!confirm("Delete book: " + book + " ?")) {
            System.out.println("Delete cancelled.");
            return;
        }
        books.remove(book);
        System.out.println("Book deleted: " + book.getBookId() + " | " + book.getTitle());
    }

    /**
     * Deletes a member after confirmation. Refused while the member holds
     * issued books; returned history is kept and shows the member ID. Day 6.
     */
    private void deleteMember() {
        if (members.isEmpty()) {
            System.out.println("No members yet. Add a member first (option 2).");
            return;
        }
        System.out.print("Member ID to delete: ");
        Member member = findMember(scanner.nextLine().trim());
        if (member == null) {
            System.out.println("No member with that ID found.");
            return;
        }
        long active = activeIssueCount(member.getMemberId());
        if (active > 0) {
            System.out.println("Cannot delete " + member.getName() + ": " + active
                    + " book(s) issued right now. Take the returns first.");
            return;
        }
        if (!confirm("Delete member: " + member + " ?")) {
            System.out.println("Delete cancelled.");
            return;
        }
        members.remove(member);
        System.out.println("Member deleted: " + member.getMemberId() + " | " + member.getName());
    }

    /** Asks a yes/no question; only an explicit y/yes counts as yes. Day 6. */
    private boolean confirm(String question) {
        System.out.print(question + " Type y to confirm: ");
        return InputValidator.isYes(scanner.nextLine());
    }

    private long activeIssueCountForBook(String bookId) {
        long count = 0;
        for (Issue issue : issues) {
            if (!issue.isReturned() && issue.getBookId().equalsIgnoreCase(bookId)) {
                count++;
            }
        }
        return count;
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
