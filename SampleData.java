import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Sample data for the Library Management System. Day 7.
 *
 * Gives a new user something to explore straight away: 6 books
 * (one fully issued, two partly issued, three fully available),
 * 5 members, and 5 issues (one overdue, two active and in date,
 * one returned late and one returned on time), so the issued-books
 * view and every report have something to show. The same data is
 * shipped as books.csv / members.csv / issues.csv in the
 * repository, so the app loads it automatically on first run.
 * Menu option 18 loads it again if the lists were emptied.
 */
public class SampleData {

    public static List<Book> sampleBooks() {
        List<Book> books = new ArrayList<>();
        books.add(new Book("B101", "Java Programming", "James Gosling", 2, 1));
        books.add(new Book("B102", "Let Us C", "Yashavant Kanetkar", 3, 2));
        books.add(new Book("B103", "Data Structures in C", "Reema Thareja", 1, 0));
        books.add(new Book("B104", "Database System Concepts", "Abraham Silberschatz", 2, 2));
        books.add(new Book("B105", "Operating System Concepts", "Abraham Silberschatz", 2, 2));
        books.add(new Book("B106", "Introduction to Algorithms", "Thomas H Cormen", 1, 1));
        return books;
    }

    public static List<Member> sampleMembers() {
        List<Member> members = new ArrayList<>();
        members.add(new Member("M1", "Aarav Sharma", "BE-CSE"));
        members.add(new Member("M2", "Priya Verma", "BE-CSE"));
        members.add(new Member("M3", "Rohan Gupta", "BCA"));
        members.add(new Member("M4", "Ishita Verma", "BE-CSE"));
        members.add(new Member("M5", "Kabir Mehta", "BTech ECE"));
        return members;
    }

    public static List<Issue> sampleIssues() {
        List<Issue> issues = new ArrayList<>();

        // Active and in date.
        issues.add(new Issue("B101", "M1",
                LocalDate.of(2026, 12, 6), LocalDate.of(2026, 12, 20)));
        issues.add(new Issue("B102", "M3",
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 15)));

        // Active and overdue, so the overdue report has an entry.
        issues.add(new Issue("B103", "M2",
                LocalDate.of(2026, 11, 20), LocalDate.of(2026, 12, 4)));

        // Returned 3 days late.
        Issue lateReturn = new Issue("B104", "M2",
                LocalDate.of(2026, 11, 10), LocalDate.of(2026, 11, 24));
        lateReturn.markReturned(LocalDate.of(2026, 11, 27));
        issues.add(lateReturn);

        // Returned on time.
        Issue onTimeReturn = new Issue("B105", "M4",
                LocalDate.of(2026, 11, 15), LocalDate.of(2026, 11, 29));
        onTimeReturn.markReturned(LocalDate.of(2026, 11, 28));
        issues.add(onTimeReturn);

        return issues;
    }
}
