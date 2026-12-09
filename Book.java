public class Book {
    private final String bookId;
    private String title;
    private String author;
    private int totalCopies;
    private int availableCopies;

    public Book(String bookId, String title, String author, int totalCopies) {
        this.bookId = bookId;
        this.title = title;
        this.author = author;
        this.totalCopies = totalCopies;
        this.availableCopies = totalCopies;
    }

    /**
     * Used when loading saved data, where some copies may already be
     * issued. Available copies are clamped to 0..totalCopies so a
     * damaged save file can never create an impossible book. Day 4.
     */
    public Book(String bookId, String title, String author, int totalCopies, int availableCopies) {
        this.bookId = bookId;
        this.title = title;
        this.author = author;
        this.totalCopies = totalCopies;
        this.availableCopies = Math.max(0, Math.min(availableCopies, totalCopies));
    }

    public String getBookId() {
        return bookId;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public int getTotalCopies() {
        return totalCopies;
    }

    public int getAvailableCopies() {
        return availableCopies;
    }

    /** Copies currently out on loan. Day 6. */
    public int getIssuedCopies() {
        return totalCopies - availableCopies;
    }

    /** Edits the title; blank titles are rejected. Day 6. */
    public boolean setTitle(String title) {
        if (title == null || title.isBlank()) {
            return false;
        }
        this.title = title.trim();
        return true;
    }

    /** Edits the author; blank authors are rejected. Day 6. */
    public boolean setAuthor(String author) {
        if (author == null || author.isBlank()) {
            return false;
        }
        this.author = author.trim();
        return true;
    }

    /**
     * Changes the total copy count, adjusting available copies by the
     * same amount. Rejected when the new total is below 1 or below the
     * number of copies currently issued, so an edit can never make
     * available copies negative. Day 6.
     */
    public boolean setTotalCopies(int newTotalCopies) {
        if (newTotalCopies < 1 || newTotalCopies < getIssuedCopies()) {
            return false;
        }
        availableCopies += newTotalCopies - totalCopies;
        totalCopies = newTotalCopies;
        return true;
    }

    public boolean isAvailable() {
        return availableCopies > 0;
    }

    public boolean borrowCopy() {
        if (availableCopies <= 0) {
            return false;
        }
        availableCopies--;
        return true;
    }

    public boolean returnCopy() {
        if (availableCopies >= totalCopies) {
            return false;
        }
        availableCopies++;
        return true;
    }

    @Override
    public String toString() {
        return String.format("%s | %s by %s | %d/%d available",
                bookId, title, author, availableCopies, totalCopies);
    }
}
