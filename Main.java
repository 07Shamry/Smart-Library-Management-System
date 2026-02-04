import java.util.Scanner;

public class Main {
    private static Scanner scanner = new Scanner(System.in);
    private static LibrarySystem system = LibrarySystem.getInstance();

    public static void main(String[] args) {
        while (true) {
            System.out.println("\n=========================================");
            System.out.println("    SMART LIBRARY SYSTEM (Day " + LibraryClock.getCurrentDay() + ")");
            System.out.println("=========================================");
            System.out.println(" 1. Login as Librarian");
            System.out.println(" 2. Login as Member");
            System.out.println(" 3. Register as New Member");
            System.out.println(" 4. Advance Time (Simulate)");
            System.out.println(" 0. Exit");
            System.out.println("=========================================");
            System.out.print(" Select Option: ");

            String choice = scanner.nextLine();

            switch (choice) {
                case "1": loginLibrarianFlow(); break;
                case "2": loginMemberFlow(); break;
                case "3": registerMemberFlow(); break;
                case "4":
                    System.out.print(" Enter days to skip: ");
                    try {
                        int d = Integer.parseInt(scanner.nextLine());
                        LibraryClock.advanceTime(d);
                        system.checkDueDates();
                    } catch (NumberFormatException e) { System.out.println("Invalid."); }
                    break;
                case "0": System.exit(0);
                default: System.out.println(" Invalid option.");
            }
        }
    }

    private static void loginLibrarianFlow() {
        System.out.print(" Admin ID: "); String id = scanner.nextLine();
        System.out.print(" Password: "); String pass = scanner.nextLine();
        Librarian lib = system.loginLibrarian(id, pass);
        if (lib != null) librarianMenu(lib);
        else System.out.println(" Access Denied.");
    }

    private static void librarianMenu(Librarian lib) {
        while (true) {
            System.out.println("\n--- ADMIN PANEL (" + lib.getName() + ") ---");
            System.out.println(" 1. Add Book");
            System.out.println(" 2. Remove Book");
            System.out.println(" 3. Update Book");
            System.out.println(" 4. View Reports");
            System.out.println(" 5. Logout");
            System.out.print(" Option: ");
            String op = scanner.nextLine();

            if (op.equals("1")) {
                System.out.print(" ID: "); String bid = scanner.nextLine();
                System.out.print(" ISBN: "); String isbn = scanner.nextLine();
                System.out.print(" Title: "); String title = scanner.nextLine();
                System.out.print(" Author: "); String auth = scanner.nextLine();
                Book b = new Book.BookBuilder(bid, isbn, title).setAuthor(auth).build();
                lib.addBook(b);

            } else if (op.equals("2")) {
                // --- THIS WAS MISSING ---
                System.out.print(" Enter Book ID to remove: ");
                lib.removeBook(scanner.nextLine());

            } else if (op.equals("3")) {
                // --- THIS WAS MISSING ---
                System.out.print(" Enter Book ID to update: ");
                String bid = scanner.nextLine();
                System.out.print(" Enter New Author: ");
                String auth = scanner.nextLine();
                lib.updateBookDetails(bid, auth);

            } else if (op.equals("4")) {
                system.generateMostBorrowedReport();
                system.generateActiveBorrowersReport();
                system.generateOverdueReport();

            } else if (op.equals("5")) {
                break;
            }
        }
    }

    private static void loginMemberFlow() {
        System.out.print(" User ID: "); String id = scanner.nextLine();
        System.out.print(" Password: "); String pass = scanner.nextLine();
        Member m = system.loginMember(id, pass);
        if (m != null) memberMenu(m);
        else System.out.println(" Invalid Credentials.");
    }

    private static void memberMenu(Member m) {
        while (true) {
            m.displayDashboard();
            System.out.println(" 1. View Notifications (Inbox)");
            System.out.println(" 2. Browse & Borrow Books");
            System.out.println(" 3. Return Book");
            System.out.println(" 4. Reserve Book");
            System.out.println(" 5. Leave a Review");
            System.out.println(" 6. Cancel Reservation");
            System.out.println(" 7. Undo Last Action");
            System.out.println(" 0. Logout");
            System.out.print(" Option: ");
            String op = scanner.nextLine();

            if (op.equals("0")) break;
            if (op.equals("1")) { m.showNotifications(); continue; }
            if (op.equals("7")) { system.undoLastAction(); continue; }

            // Book Selection Logic
            if (op.matches("[23456]")) {
                System.out.println("\n--- BOOK CATALOG ---");

                // UPDATED: Loop now shows full cards in the list
                for (int i = 0; i < system.getInventory().size(); i++) {
                    IBook ib = system.getInventory().get(i);
                    System.out.println("\n[ BOOK INDEX: " + i + " ]");
                    ib.displayDetails(); // Shows tags, edition, and status
                }

                System.out.print("\n Enter Book Index to select (or -1 to cancel): ");
                try {
                    int idx = Integer.parseInt(scanner.nextLine());
                    if (idx < 0) continue;

                    IBook selectedIBook = system.getInventory().get(idx);
                    Book realBook = system.resolveBook(selectedIBook);

                    // REMOVED: selectedIBook.displayDetails(); -> We don't need this again
                    // Just execute the action immediately

                    if (op.equals("2")) system.executeAction(new BorrowCommand(realBook, m));
                    else if (op.equals("3")) system.executeAction(new ReturnCommand(realBook, m));
                    else if (op.equals("4")) system.executeAction(new ReserveCommand(realBook, m));
                    else if (op.equals("5")) system.executeAction(new LeaveReviewCommand(realBook, m));
                    else if (op.equals("6")) system.executeAction(new CancelReservationCommand(realBook, m));

                } catch (Exception e) { System.out.println(" Invalid Input or Index."); }
            }
        }
    }

    private static void registerMemberFlow() {
        System.out.println("\n--- NEW MEMBER REGISTRATION ---");
        System.out.print(" ID: "); String id = scanner.nextLine();
        System.out.print(" Name: "); String name = scanner.nextLine();
        System.out.print(" Email: "); String email = scanner.nextLine();
        System.out.print(" Contact: "); String contact = scanner.nextLine();
        System.out.print(" Password: "); String pass = scanner.nextLine();
        System.out.print(" Type (Student/Faculty/Guest): "); String type = scanner.nextLine();

        try {
            Member m = UserFactory.createMember(type, id, name, email, contact, pass);
            system.registerMember(m);
        } catch (IllegalArgumentException e) {
            System.out.println(" Error: " + e.getMessage());
        }
    }
}