public interface Command {
    void execute();
    void undo();
}

// --- CONCRETE COMMANDS ---

class BorrowCommand implements Command {
    private Book book;
    private Member member;

    public BorrowCommand(Book book, Member member) {
        this.book = book;
        this.member = member;
    }
    public void execute() { book.borrow(member); }
    public void undo() {
        System.out.println(">> UNDOING BORROW...");
        book.returnBook(member);
    }
}

class ReturnCommand implements Command {
    private Book book;
    private Member member;

    public ReturnCommand(Book book, Member member) {
        this.book = book;
        this.member = member;
    }
    public void execute() { book.returnBook(member); }
    public void undo() {
        System.out.println(">> UNDOING RETURN (Attempting to re-borrow)...");
        book.borrow(member);
    }
}

class ReserveCommand implements Command {
    private Book book;
    private Member member;

    public ReserveCommand(Book book, Member member) {
        this.book = book;
        this.member = member;
    }
    public void execute() { book.reserve(member); }
    public void undo() {
        System.out.println(">> UNDOING RESERVATION...");
        book.cancelReservation(member);
    }
}
