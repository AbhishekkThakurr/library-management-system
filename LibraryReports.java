import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Read-only reports over the library data. Day 5.
 *
 * Nothing here changes books, members or issues; every method only
 * reads the lists it is given and prints a summary.
 */
public class LibraryReports {

    private LibraryReports() {
    }

    /**
     * Available vs issued: copy totals for the whole library, then one
     * line per book showing how many copies are on the shelf and how
     * many are out, sorted by title.
     */
    public static void printAvailabilityReport(List<Book> books, List<Issue> issues) {
        if (books.isEmpty()) {
            System.out.println("No books yet. Add a book first (option 1).");
            return;
        }

        int totalCopies = 0;
        int availableCopies = 0;
        int fullyAvailable = 0;
        int partiallyIssued = 0;
        int fullyIssued = 0;
        for (Book book : books) {
            totalCopies += book.getTotalCopies();
            availableCopies += book.getAvailableCopies();
            if (book.getAvailableCopies() == book.getTotalCopies()) {
                fullyAvailable++;
            } else if (book.getAvailableCopies() == 0) {
                fullyIssued++;
            } else {
                partiallyIssued++;
            }
        }
        int issuedCopies = totalCopies - availableCopies;
        long activeIssues = issues.stream().filter(issue -> !issue.isReturned()).count();

        System.out.println("--- Library report: available vs issued ---");
        System.out.println("Titles: " + books.size()
                + "  |  Total copies: " + totalCopies
                + "  |  Available: " + availableCopies
                + "  |  Issued: " + issuedCopies);
        System.out.println("Fully available titles: " + fullyAvailable
                + "  |  Partly issued: " + partiallyIssued
                + "  |  Fully issued: " + fullyIssued);
        System.out.println("Active issue records: " + activeIssues);
        if (activeIssues != issuedCopies) {
            System.out.println("Note: active issue records (" + activeIssues
                    + ") do not match copies out (" + issuedCopies
                    + ") — the saved data may be inconsistent.");
        }

        List<Book> sorted = new ArrayList<>(books);
        sorted.sort(Comparator.comparing(Book::getTitle, String.CASE_INSENSITIVE_ORDER));
        for (Book book : sorted) {
            int out = book.getTotalCopies() - book.getAvailableCopies();
            System.out.printf("%s | %s by %s | %d available, %d issued (of %d)%n",
                    book.getBookId(), book.getTitle(), book.getAuthor(),
                    book.getAvailableCopies(), out, book.getTotalCopies());
        }
    }

    /**
     * Overdue books only, most overdue first, with the member holding
     * each book and how many days past the due date it is.
     */
    public static void printOverdueReport(List<Book> books, List<Member> members,
                                          List<Issue> issues, LocalDate today) {
        List<Issue> overdue = new ArrayList<>();
        for (Issue issue : issues) {
            if (issue.isOverdue(today)) {
                overdue.add(issue);
            }
        }
        if (overdue.isEmpty()) {
            System.out.println("No overdue books. Everything issued is still within its due date.");
            return;
        }

        overdue.sort(Comparator.comparingLong((Issue issue) -> issue.overdueDays(today)).reversed());
        System.out.println("--- Overdue books (" + overdue.size() + ") — most overdue first ---");
        for (Issue issue : overdue) {
            Book book = findBook(books, issue.getBookId());
            Member member = findMember(members, issue.getMemberId());
            String title = book != null ? book.getTitle() : issue.getBookId();
            String name = member != null ? member.getName() : issue.getMemberId();
            long days = issue.overdueDays(today);
            System.out.printf("%s | \"%s\" -> %s (%s) | issued %s | due %s | %d %s overdue%n",
                    issue.getBookId(), title, name, issue.getMemberId(),
                    issue.getIssueDate(), issue.getDueDate(),
                    days, days == 1 ? "day" : "days");
        }
    }

    /**
     * One member's full issue history — active and returned loans,
     * newest first — with counts and late-return marking.
     */
    public static void printMemberHistory(Member member, List<Book> books,
                                          List<Issue> issues, LocalDate today) {
        List<Issue> history = new ArrayList<>();
        for (Issue issue : issues) {
            if (issue.getMemberId().equalsIgnoreCase(member.getMemberId())) {
                history.add(issue);
            }
        }
        if (history.isEmpty()) {
            System.out.println(member.getName() + " (" + member.getMemberId()
                    + ") has never issued a book.");
            return;
        }

        history.sort(Comparator.comparing(Issue::getIssueDate).reversed());
        long active = history.stream().filter(issue -> !issue.isReturned()).count();
        long returned = history.size() - active;
        long lateReturns = history.stream().filter(issue -> issue.lateDays() > 0).count();
        long overdueNow = history.stream().filter(issue -> issue.isOverdue(today)).count();

        System.out.println("--- Issue history: " + member.getName()
                + " (" + member.getMemberId() + ", " + member.getCourse() + ") ---");
        System.out.println("Total issues: " + history.size()
                + "  |  Active: " + active
                + "  |  Returned: " + returned
                + "  |  Late returns: " + lateReturns
                + "  |  Overdue now: " + overdueNow);
        for (Issue issue : history) {
            Book book = findBook(books, issue.getBookId());
            String title = book != null ? book.getTitle() : issue.getBookId();
            String status;
            if (!issue.isReturned()) {
                long daysLeft = issue.daysUntilDue(today);
                if (daysLeft > 0) {
                    status = "ACTIVE, due " + issue.getDueDate()
                            + " (in " + daysLeft + (daysLeft == 1 ? " day" : " days") + ")";
                } else if (daysLeft == 0) {
                    status = "ACTIVE, due today (" + issue.getDueDate() + ")";
                } else {
                    long days = issue.overdueDays(today);
                    status = "ACTIVE, OVERDUE since " + issue.getDueDate()
                            + " (" + days + (days == 1 ? " day" : " days") + " overdue)";
                }
            } else if (issue.lateDays() > 0) {
                long late = issue.lateDays();
                status = "returned " + issue.getReturnDate() + " ("
                        + late + (late == 1 ? " day" : " days") + " late, due "
                        + issue.getDueDate() + ")";
            } else {
                status = "returned " + issue.getReturnDate() + " (on time, due "
                        + issue.getDueDate() + ")";
            }
            System.out.printf("%s | \"%s\" | issued %s | %s%n",
                    issue.getBookId(), title, issue.getIssueDate(), status);
        }
    }

    private static Book findBook(List<Book> books, String bookId) {
        for (Book book : books) {
            if (book.getBookId().equalsIgnoreCase(bookId)) {
                return book;
            }
        }
        return null;
    }

    private static Member findMember(List<Member> members, String memberId) {
        for (Member member : members) {
            if (member.getMemberId().equalsIgnoreCase(memberId)) {
                return member;
            }
        }
        return null;
    }
}
