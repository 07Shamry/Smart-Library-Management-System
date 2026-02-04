public class CancelReservationCommand implements Command {
    private Book book;
    private Member member;

    public CancelReservationCommand(Book book, Member member) {
        this.book = book;
        this.member = member;
    }

    @Override
    public void execute() {
        book.cancelReservation(member);
    }

    @Override
    public void undo() {
        System.out.println(">> UNDOING CANCEL (Attempting to re-reserve)...");
        book.reserve(member);
    }
}