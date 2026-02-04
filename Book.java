import java.util.*;

public class Book implements IBook, Subject {
    // Core Attributes
    private String bookId;
    private String isbn;
    private String title;
    private String author;
    private String category;

    // Complex Metadata (Builder)
    private String edition;
    private List<String> tags;
    private List<String> reviews;

    // State & Tracking
    private BookState state;
    private int borrowCount = 0;
    private List<String> historyLog = new ArrayList<>();

    // Reservation Queue & Observers
    private Queue<Member> reservationQueue = new LinkedList<>();
    private List<Observer> observers = new ArrayList<>();

    public Member currentUser;
    public int dueDate;

    private Book(BookBuilder builder) {
        this.bookId = builder.bookId;
        this.isbn = builder.isbn;
        this.title = builder.title;
        this.author = builder.author;
        this.category = builder.category;
        this.edition = builder.edition;
        this.tags = builder.tags;
        this.reviews = builder.reviews;
        this.state = new AvailableState();
    }

    // --- NEW: Dynamic Review Feature ---
    public void addUserReview(String review) {
        this.reviews.add(review);
    }

    // --- STATE DELEGATION ---
    public void setState(BookState state) { this.state = state; }
    public void borrow(Member m) { state.borrowBook(this, m); }
    public void returnBook(Member m) { state.returnBook(this, m); }
    public void reserve(Member m) { state.reserveBook(this, m); }
    public void cancelReservation(Member m) { state.cancelReservation(this, m); }

    // --- GETTERS & LOGGING ---
    public String getTitle() { return title; }
    public String getBookId() { return bookId; }

    // --- THIS WAS MISSING ---
    public String getAuthor() { return author; }

    public int getBorrowCount() { return borrowCount; }
    public void incrementBorrowCount() { this.borrowCount++; }
    public void addToLog(String entry) { historyLog.add(entry); }
    public Queue<Member> getReservationQueue() { return reservationQueue; }

    // --- OBSERVER ---
    public void addObserver(Observer o) { observers.add(o); }
    public void removeObserver(Observer o) { observers.remove(o); }
    public void notifyObservers(String message) {
        for (Observer o : observers) o.update(message);
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    // --- IBook Interface (UI DISPLAY) ---
    public boolean isAvailable() { return state instanceof AvailableState; }

    public void displayDetails() {
        System.out.println("---------------------------------------------------------------");
        System.out.println("ID: " + bookId + " | " + title.toUpperCase() + " (" + edition + ")");
        System.out.println("By: " + author + " | Category: " + category);
        System.out.println("Status: " + state.getClass().getSimpleName());
        if (!tags.isEmpty()) System.out.println("Tags: " + tags);
        if (!reviews.isEmpty()) {
            System.out.println("Reviews:");
            for(String r : reviews) System.out.println("  - " + r);
        }
        if (!reservationQueue.isEmpty()) System.out.println("[!] Reserved by " + reservationQueue.size() + " user(s).");
        System.out.println("---------------------------------------------------------------");
    }

    // --- BUILDER ---
    public static class BookBuilder {
        private String bookId;
        private String isbn;
        private String title;
        private String author;
        private String category = "General";
        private String edition = "1st Ed";
        private List<String> tags = new ArrayList<>();
        private List<String> reviews = new ArrayList<>();

        public BookBuilder(String bookId, String isbn, String title) {
            this.bookId = bookId;
            this.isbn = isbn;
            this.title = title;
        }

        public BookBuilder setAuthor(String author) { this.author = author; return this; }
        public BookBuilder setCategory(String category) { this.category = category; return this; }
        public BookBuilder setEdition(String edition) { this.edition = edition; return this; }
        public BookBuilder addTag(String tag) { this.tags.add(tag); return this; }
        public BookBuilder addReview(String review) { this.reviews.add(review); return this; }

        public Book build() { return new Book(this); }
    }
}