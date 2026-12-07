public class Book {
    private final String bookId;
    private final String title;
    private final String author;
    private final int totalCopies;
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
