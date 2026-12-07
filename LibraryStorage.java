import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Saves and loads library data as plain CSV files, so books, members
 * and issues survive closing the app. Day 4.
 *
 * Files (created next to the program):
 *   books.csv   — one line per book: bookId,title,author,totalCopies,availableCopies
 *   members.csv — one line per member: memberId,name,course
 *   issues.csv  — one line per issue: bookId,memberId,issueDate,dueDate,returnDate
 *                 where returnDate is empty while the book is still issued
 *
 * Commas inside values are replaced with a space on save, because
 * commas separate the columns. A missing file simply means
 * "nothing saved yet" — it is not an error. A malformed line is
 * skipped with a warning instead of crashing the load.
 */
public class LibraryStorage {

    public static final String BOOKS_FILE = "books.csv";
    public static final String MEMBERS_FILE = "members.csv";
    public static final String ISSUES_FILE = "issues.csv";

    // --- Books ---

    public static void saveBooks(List<Book> books) {
        try (PrintWriter out = new PrintWriter(new FileWriter(BOOKS_FILE))) {
            out.println("bookId,title,author,totalCopies,availableCopies");
            for (Book book : books) {
                out.println(safe(book.getBookId()) + ","
                        + safe(book.getTitle()) + ","
                        + safe(book.getAuthor()) + ","
                        + book.getTotalCopies() + ","
                        + book.getAvailableCopies());
            }
        } catch (IOException e) {
            System.out.println("Could not save books: " + e.getMessage());
        }
    }

    public static List<Book> loadBooks() {
        List<Book> books = new ArrayList<>();
        try (BufferedReader in = new BufferedReader(new FileReader(BOOKS_FILE))) {
            String line = in.readLine(); // header line
            while ((line = in.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                String[] parts = line.split(",", -1);
                if (parts.length != 5) {
                    System.out.println("Skipping bad book line: " + line);
                    continue;
                }
                try {
                    String bookId = parts[0].trim();
                    String title = parts[1].trim();
                    String author = parts[2].trim();
                    int totalCopies = Integer.parseInt(parts[3].trim());
                    int availableCopies = Integer.parseInt(parts[4].trim());
                    if (bookId.isEmpty() || title.isEmpty() || author.isEmpty()
                            || totalCopies <= 0) {
                        System.out.println("Skipping bad book line: " + line);
                        continue;
                    }
                    books.add(new Book(bookId, title, author, totalCopies, availableCopies));
                } catch (NumberFormatException e) {
                    System.out.println("Skipping bad book line: " + line);
                }
            }
        } catch (IOException e) {
            // No saved file yet — start with no books.
        }
        return books;
    }

    // --- Members ---

    public static void saveMembers(List<Member> members) {
        try (PrintWriter out = new PrintWriter(new FileWriter(MEMBERS_FILE))) {
            out.println("memberId,name,course");
            for (Member member : members) {
                out.println(safe(member.getMemberId()) + ","
                        + safe(member.getName()) + ","
                        + safe(member.getCourse()));
            }
        } catch (IOException e) {
            System.out.println("Could not save members: " + e.getMessage());
        }
    }

    public static List<Member> loadMembers() {
        List<Member> members = new ArrayList<>();
        try (BufferedReader in = new BufferedReader(new FileReader(MEMBERS_FILE))) {
            String line = in.readLine(); // header line
            while ((line = in.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                String[] parts = line.split(",", -1);
                if (parts.length != 3) {
                    System.out.println("Skipping bad member line: " + line);
                    continue;
                }
                String memberId = parts[0].trim();
                String name = parts[1].trim();
                String course = parts[2].trim();
                if (memberId.isEmpty() || name.isEmpty() || course.isEmpty()) {
                    System.out.println("Skipping bad member line: " + line);
                    continue;
                }
                members.add(new Member(memberId, name, course));
            }
        } catch (IOException e) {
            // No saved file yet — start with no members.
        }
        return members;
    }

    // --- Issues ---

    public static void saveIssues(List<Issue> issues) {
        try (PrintWriter out = new PrintWriter(new FileWriter(ISSUES_FILE))) {
            out.println("bookId,memberId,issueDate,dueDate,returnDate");
            for (Issue issue : issues) {
                out.println(safe(issue.getBookId()) + ","
                        + safe(issue.getMemberId()) + ","
                        + issue.getIssueDate() + ","
                        + issue.getDueDate() + ","
                        + (issue.getReturnDate() == null ? "" : issue.getReturnDate().toString()));
            }
        } catch (IOException e) {
            System.out.println("Could not save issues: " + e.getMessage());
        }
    }

    public static List<Issue> loadIssues() {
        List<Issue> issues = new ArrayList<>();
        try (BufferedReader in = new BufferedReader(new FileReader(ISSUES_FILE))) {
            String line = in.readLine(); // header line
            while ((line = in.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                String[] parts = line.split(",", -1);
                if (parts.length != 5) {
                    System.out.println("Skipping bad issue line: " + line);
                    continue;
                }
                try {
                    String bookId = parts[0].trim();
                    String memberId = parts[1].trim();
                    LocalDate issueDate = LocalDate.parse(parts[2].trim());
                    LocalDate dueDate = LocalDate.parse(parts[3].trim());
                    if (bookId.isEmpty() || memberId.isEmpty()) {
                        System.out.println("Skipping bad issue line: " + line);
                        continue;
                    }
                    Issue issue = new Issue(bookId, memberId, issueDate, dueDate);
                    String returnText = parts[4].trim();
                    if (!returnText.isEmpty()) {
                        issue.markReturned(LocalDate.parse(returnText));
                    }
                    issues.add(issue);
                } catch (RuntimeException e) {
                    // Bad date or number format — skip the line, keep loading.
                    System.out.println("Skipping bad issue line: " + line);
                }
            }
        } catch (IOException e) {
            // No saved file yet — start with no issues.
        }
        return issues;
    }

    // Commas would break the CSV columns, so replace them with spaces.
    private static String safe(String value) {
        return value == null ? "" : value.replace(",", " ");
    }
}
