import java.util.*;

public class LibrarySystem {
    private static LibrarySystem instance;

    // Holds IBook (Interface) so it can store Decorators
    private List<IBook> inventory = new ArrayList<>();

    private Map<String, Member> members = new HashMap<>();
    private List<Librarian> librarians = new ArrayList<>();
    private Stack<Command> commandHistory = new Stack<>();

    private LibrarySystem() { initializeDummyData(); }

    public static synchronized LibrarySystem getInstance() {
        if (instance == null) instance = new LibrarySystem();
        return instance;
    }

    // Accepts IBook to support Decorators
    public void addBookToInventory(IBook book) { inventory.add(book); }

    public boolean removeBook(String bookId) { return inventory.removeIf(b -> b.getBookId().equals(bookId)); }
    public void registerMember(Member member) { members.put(member.getUserId(), member); }

    public Member loginMember(String userId, String password) {
        Member m = members.get(userId);
        if (m != null && m.validatePassword(password)) return m;
        return null;
    }

    public Librarian loginLibrarian(String userId, String password) {
        for (Librarian l : librarians) {
            if (l.getUserId().equals(userId) && l.validatePassword(password)) return l;
        }
        return null;
    }

    // Update Book Author logic
    public boolean updateBookAuthor(String bookId, String newAuthor) {
        for (IBook ib : inventory) {
            Book realBook = resolveBook(ib);
            if (realBook.getBookId().equals(bookId)) {
                realBook.setAuthor(newAuthor);
                return true;
            }
        }
        return false;
    }

    public void executeAction(Command cmd) {
        cmd.execute();
        commandHistory.push(cmd);
    }

    public void undoLastAction() {
        if (!commandHistory.isEmpty()) commandHistory.pop().undo();
        else System.out.println("Nothing to undo.");
    }

    public void checkDueDates() {
        int today = LibraryClock.getCurrentDay();
        for (IBook ib : inventory) {
            Book b = resolveBook(ib);
            if (!b.isAvailable() && b.currentUser != null) {
                if (b.dueDate == today || b.dueDate == today + 1) {
                    b.currentUser.update("Alert: '" + b.getTitle() + "' is due soon!");
                }
            }
        }
    }

    // Helper to Unwrap Decorators
    public Book resolveBook(IBook ibook) {
        if (ibook instanceof Book) return (Book) ibook;
        if (ibook instanceof BookDecorator) return resolveBook(((BookDecorator) ibook).getDecoratedBook());
        return null;
    }

    // Reports
    public void generateMostBorrowedReport() {
        System.out.println("\n--- REPORT: MOST BORROWED ---");
        inventory.stream()
                .map(this::resolveBook)
                .sorted((b1, b2) -> Integer.compare(b2.getBorrowCount(), b1.getBorrowCount()))
                .limit(10)
                .forEach(b -> System.out.println(b.getTitle() + " (" + b.getBorrowCount() + ")"));
    }

    public void generateOverdueReport() {
        System.out.println("\n--- REPORT: OVERDUE BOOKS ---");
        int today = LibraryClock.getCurrentDay();
        boolean found = false;
        for (IBook ib : inventory) {
            Book b = resolveBook(ib);
            if (!b.isAvailable() && b.dueDate < today && b.currentUser != null) {
                System.out.println(b.getTitle() + " | Borrower: " + b.currentUser.getName() + " | Due Day: " + b.dueDate);
                found = true;
            }
        }
        if (!found) System.out.println("No overdue books.");
    }

    public void generateActiveBorrowersReport() {
        System.out.println("\n--- REPORT: ACTIVE BORROWERS ---");
        for (Member m : members.values()) {
            if (!m.getBorrowedBooks().isEmpty()) {
                System.out.println(m.getName() + " | Books: " + m.getBorrowedBooks().size());
            }
        }
    }

    public List<IBook> getInventory() { return inventory; }

    private void initializeDummyData() {
        librarians.add(new Librarian("admin", "Super Admin", "admin@lib.com", "0000000000", "admin123"));

        // 1. Standard Book
        Book b1 = new Book.BookBuilder("B001", "978-01", "Clean Code").setAuthor("Robert Martin").setCategory("Tech").setEdition("1st Ed").build();
        inventory.add(b1);

        // 2. Decorated Book (Featured)
        IBook b2 = new Book.BookBuilder("B002", "978-02", "The Hobbit").setAuthor("Tolkien").setCategory("Fantasy").build();
        IBook featuredB2 = new FeaturedBookDecorator(b2);
        inventory.add(featuredB2);

        // 3. Decorated Book (Special Edition + Recommended)
        IBook b3 = new Book.BookBuilder("B003", "978-03", "Java Head First").setAuthor("Sierra").setCategory("Tech").build();
        IBook specialB3 = new SpecialEditionDecorator(b3);
        IBook superB3 = new RecommendedBookDecorator(specialB3);
        inventory.add(superB3);

        // 4. Bulk Generation
        String[] titles = {"Design Patterns", "Refactoring", "Effective Java", "Spring in Action", "Algorithms",
                "AI Modern Approach", "Database Internals", "Operating Systems", "Networking", "Security+",
                "Harry Potter 1", "Harry Potter 2", "Lord of the Rings", "Dune", "1984",
                "Brave New World", "The Alchemist", "Sapiens", "Educated", "Becoming", "Steve Jobs", "Musk"};

        for (int i = 0; i < titles.length; i++) {
            Book b = new Book.BookBuilder("B" + (10 + i), "978-" + (10 + i), titles[i])
                    .setAuthor("Author " + (i + 1))
                    .setCategory("General")
                    .build();
            inventory.add(b);
        }

        Member m1 = UserFactory.createMember("Student", "U01", "Alice", "alice@uni.edu", "0771234567", "pass");
        members.put(m1.getUserId(), m1);
    }
}