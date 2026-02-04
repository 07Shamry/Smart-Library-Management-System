import java.util.*;

public class Librarian extends User {

    public Librarian(String userId, String name, String email, String contact, String password) {
        super(userId, name, email, contact, password);
    }

    // 1. Add Book
    public void addBook(IBook book) {
        LibrarySystem.getInstance().addBookToInventory(book);
        System.out.println(" Librarian " + name + " added book: " + book.getTitle());
    }

    // 2. Remove Book
    public void removeBook(String bookId) {
        boolean removed = LibrarySystem.getInstance().removeBook(bookId);
        if (removed) System.out.println(" Book " + bookId + " removed from inventory.");
        else System.out.println(" Book ID not found.");
    }

    // 3. Update Book
    public void updateBookDetails(String bookId, String newAuthor) {
        boolean success = LibrarySystem.getInstance().updateBookAuthor(bookId, newAuthor);

        if (success) {
            System.out.println(" Success: Author updated to '" + newAuthor + "' for book ID: " + bookId);
        } else {
            System.out.println(" Error: Book ID '" + bookId + "' not found.");
        }
    }

    @Override
    public void displayDashboard() {
        System.out.println("\n╔══════════════════════════════════════╗");
        System.out.println("║ LIBRARIAN DASHBOARD: " + String.format("%-15s", name) + " ║");
        System.out.println("╠══════════════════════════════════════╣");
        System.out.println("║ Role: Administrator                  ║");
        System.out.println("║ Permissions: Add/Remove/Update       ║");
        System.out.println("╚══════════════════════════════════════╝");
    }
}