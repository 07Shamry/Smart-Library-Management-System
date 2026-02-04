import java.util.ArrayList;
import java.util.List;

public class Member extends User implements Observer {
    private String membershipType;
    private FineStrategy fineStrategy;
    private int maxBorrowLimit;
    private int maxLoanDays;

    private List<Book> borrowedBooks = new ArrayList<>();
    private double totalFines = 0.0;

    // NEW: Persistent Notification Inbox
    private List<String> notificationInbox = new ArrayList<>();

    public Member(String userId, String name, String email, String contact, String password, String type) {
        super(userId, name, email, contact, password);
        if (!ValidationUtils.isValidMembershipType(type)) throw new IllegalArgumentException("Invalid Membership Type");

        this.membershipType = type;
        configureRules();
    }

    private void configureRules() {
        switch (membershipType.toLowerCase()) {
            case "student":
                this.fineStrategy = new StudentFineStrategy();
                this.maxBorrowLimit = 3;
                this.maxLoanDays = 14;
                break;
            case "faculty":
                this.fineStrategy = new FacultyFineStrategy();
                this.maxBorrowLimit = 5;
                this.maxLoanDays = 30;
                break;
            case "guest":
                this.fineStrategy = new GuestFineStrategy();
                this.maxBorrowLimit = 1;
                this.maxLoanDays = 7;
                break;
        }
    }

    public boolean canBorrow() { return borrowedBooks.size() < maxBorrowLimit; }
    public void addBorrowedBook(Book book) { borrowedBooks.add(book); }
    public void removeBorrowedBook(Book book) { borrowedBooks.remove(book); }

    public void addFine(double amount) {
        this.totalFines += amount;
        // Also add fine to notifications
        notificationInbox.add("Fine applied: LKR " + amount);
    }

    public int getMaxLoanDays() { return maxLoanDays; }
    public FineStrategy getFineStrategy() { return fineStrategy; }
    public List<Book> getBorrowedBooks() { return borrowedBooks; }
    public int getNotificationCount() { return notificationInbox.size(); }

    @Override
    public void update(String message) {
        // Store the message instead of just printing it
        String timestamp = "Day " + LibraryClock.getCurrentDay();
        notificationInbox.add("[" + timestamp + "] " + message);
    }

    // NEW: UI Method to view inbox
    public void showNotifications() {
        System.out.println("\n=== NOTIFICATION INBOX ===");
        if (notificationInbox.isEmpty()) {
            System.out.println("No new notifications.");
        } else {
            for (String msg : notificationInbox) {
                System.out.println(">> " + msg);
            }
            // Optional: Clear inbox after reading? Let's keep them for history for now.
            // notificationInbox.clear();
        }
        System.out.println("==========================");
    }

    @Override
    public void displayDashboard() {
        System.out.println("\n╔══════════════════════════════════════╗");
        System.out.println("║ MEMBER DASHBOARD: " + String.format("%-18s", name) + " ║");
        System.out.println("╠══════════════════════════════════════╣");
        System.out.println("║ Type: " + String.format("%-26s", membershipType) + " ");
        System.out.println("║ Books Borrowed: " + borrowedBooks.size() + "/" + maxBorrowLimit + " | Fines: LKR " + totalFines + "  ");
        System.out.println("║ Notifications: " + notificationInbox.size() + "                     ");
        System.out.println("╚══════════════════════════════════════╝");
    }
}
