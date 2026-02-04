// Interface
public interface BookState {
    void borrowBook(Book book, Member member);
    void returnBook(Book book, Member member);
    void reserveBook(Book book, Member member);
    void cancelReservation(Book book, Member member);
}

// --- CONCRETE STATE: AVAILABLE ---
class AvailableState implements BookState {
    public void borrowBook(Book book, Member member) {
        if (!member.canBorrow()) {
            System.out.println("Error: " + member.getName() + " has reached borrow limit.");
            return;
        }

        // Successful Borrow
        book.currentUser = member;
        book.dueDate = LibraryClock.getCurrentDay() + member.getMaxLoanDays();
        member.addBorrowedBook(book);
        book.incrementBorrowCount();
        book.addToLog("Borrowed by " + member.getName() + " on Day " + LibraryClock.getCurrentDay());

        book.setState(new BorrowedState());
        System.out.println("Success: Book borrowed. Due: Day " + book.dueDate);
    }
    public void returnBook(Book book, Member member) {
        System.out.println("Error: Book is already in the library.");
    }
    public void reserveBook(Book book, Member member) {
        System.out.println("Error: Book is available. Borrow it directly.");
    }
    public void cancelReservation(Book book, Member member) {
        System.out.println("Error: No reservation to cancel.");
    }
}

// --- CONCRETE STATE: BORROWED ---
class BorrowedState implements BookState {
    public void borrowBook(Book book, Member member) {
        System.out.println("Error: Book is currently borrowed by " + book.currentUser.getName());
    }
    public void returnBook(Book book, Member member) {
        // 1. Check for Fines
        int today = LibraryClock.getCurrentDay();
        if (today > book.dueDate) {
            int overdue = today - book.dueDate;
            double fine = member.getFineStrategy().calculateFine(overdue);
            member.addFine(fine);
            System.out.println("ALERT: Overdue by " + overdue + " days.");
        }

        // 2. Remove from Member
        member.removeBorrowedBook(book);
        book.addToLog("Returned by " + member.getName() + " on Day " + today);
        book.currentUser = null;

        // 3. Check Reservation Queue
        if (!book.getReservationQueue().isEmpty()) {
            book.setState(new ReservedState());
            // Notify the first person in the queue
            Member nextUser = book.getReservationQueue().peek();
            book.notifyObservers("Book '" + book.getTitle() + "' is returned and held for you (Reservation).");
            System.out.println("Book set to RESERVED for " + nextUser.getName());
        } else {
            book.setState(new AvailableState());
            System.out.println("Book is now AVAILABLE.");
        }
    }
    public void reserveBook(Book book, Member member) {
        if (book.getReservationQueue().contains(member)) {
            System.out.println("Error: You already reserved this.");
            return;
        }
        book.getReservationQueue().add(member);
        book.addObserver(member); // Subscribe to alerts
        System.out.println("Success: Added to reservation queue. Position: " + book.getReservationQueue().size());
    }
    public void cancelReservation(Book book, Member member) {
        if (book.getReservationQueue().remove(member)) {
            book.removeObserver(member);
            System.out.println("Success: Reservation canceled.");
        } else {
            System.out.println("Error: You are not in the queue.");
        }
    }
}

// --- CONCRETE STATE: RESERVED ---
class ReservedState implements BookState {
    public void borrowBook(Book book, Member member) {
        Member firstInQueue = book.getReservationQueue().peek();

        if (member.equals(firstInQueue)) {
            // Fulfill Reservation
            book.getReservationQueue().poll(); // Remove from queue
            book.removeObserver(member);

            // Standard Borrow Logic
            if (!member.canBorrow()) {
                System.out.println("Error: You reached your borrow limit. Reservation forfeited.");
                // Logic to notify next person could go here, but for simplicity, we keep it reserved or make available
                return;
            }

            book.currentUser = member;
            book.dueDate = LibraryClock.getCurrentDay() + member.getMaxLoanDays();
            member.addBorrowedBook(book);
            book.incrementBorrowCount();
            book.addToLog("Reservation Fulfilled for " + member.getName() + " on Day " + LibraryClock.getCurrentDay());

            book.setState(new BorrowedState());
            System.out.println("Success: Reservation claimed. Book borrowed.");
        } else {
            System.out.println("Error: This book is Reserved for " + firstInQueue.getName());
        }
    }

    public void returnBook(Book book, Member member) {
        System.out.println("Error: Book is currently awaiting pickup (Reserved status).");
    }

    public void reserveBook(Book book, Member member) {
        // Add to the back of the queue
        book.getReservationQueue().add(member);
        book.addObserver(member);
        System.out.println("Success: Added to reservation queue. Position: " + book.getReservationQueue().size());
    }

    public void cancelReservation(Book book, Member member) {
        if (book.getReservationQueue().remove(member)) {
            book.removeObserver(member);
            System.out.println("Success: Reservation canceled.");

            // If queue becomes empty, make available
            if (book.getReservationQueue().isEmpty()) {
                book.setState(new AvailableState());
                System.out.println("Queue empty. Book is now AVAILABLE.");
            }
        } else {
            System.out.println("Error: You are not in the queue.");
        }
    }
}