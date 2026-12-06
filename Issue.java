import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Issue {
    private final String bookId;
    private final String memberId;
    private final LocalDate issueDate;
    private final LocalDate dueDate;
    private LocalDate returnDate;

    public Issue(String bookId, String memberId, LocalDate issueDate, LocalDate dueDate) {
        this.bookId = bookId;
        this.memberId = memberId;
        this.issueDate = issueDate;
        this.dueDate = dueDate;
        this.returnDate = null;
    }

    public String getBookId() {
        return bookId;
    }

    public String getMemberId() {
        return memberId;
    }

    public LocalDate getIssueDate() {
        return issueDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public boolean isReturned() {
        return returnDate != null;
    }

    public boolean isOverdue(LocalDate today) {
        return !isReturned() && today.isAfter(dueDate);
    }

    /** Days left until the due date. Negative when overdue, 0 when due today. */
    public long daysUntilDue(LocalDate today) {
        return ChronoUnit.DAYS.between(today, dueDate);
    }

    /** Whole days overdue. 0 when not overdue. */
    public long overdueDays(LocalDate today) {
        long days = ChronoUnit.DAYS.between(dueDate, today);
        return days > 0 ? days : 0;
    }

    /** Days late the book was returned. 0 when returned on time or not yet returned. */
    public long lateDays() {
        if (!isReturned()) {
            return 0;
        }
        long days = ChronoUnit.DAYS.between(dueDate, returnDate);
        return days > 0 ? days : 0;
    }

    public void markReturned(LocalDate date) {
        this.returnDate = date;
    }

    @Override
    public String toString() {
        String status = isReturned() ? "returned " + returnDate : "due " + dueDate;
        return String.format("%s -> %s | issued %s | %s", bookId, memberId, issueDate, status);
    }
}
