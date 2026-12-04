import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class LibraryManagement {
    private final List<Book> books = new ArrayList<>();
    private final List<Member> members = new ArrayList<>();
    private final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        new LibraryManagement().run();
    }

    private void run() {
        boolean running = true;
        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> addBook();
                case "2" -> addMember();
                case "3" -> listBooks();
                case "4" -> listMembers();
                case "5", "0", "exit", "quit" -> running = false;
                default -> System.out.println("Invalid choice. Enter a number from the menu.");
            }
        }
        System.out.println("Goodbye!");
    }

    private void printMenu() {
        System.out.println();
        System.out.println("===== Library Management System =====");
        System.out.println("Books: " + books.size() + "  |  Members: " + members.size());
        System.out.println("1. Add a book");
        System.out.println("2. Add a member");
        System.out.println("3. List all books");
        System.out.println("4. List all members");
        System.out.println("5. Exit  (or type 0 / exit / quit)");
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
