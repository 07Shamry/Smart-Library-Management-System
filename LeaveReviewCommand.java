import java.util.Scanner;

public class LeaveReviewCommand implements Command {
    private Book book;
    private Member member;
    // We need scanner here to get input during execution
    private Scanner inputScanner = new Scanner(System.in);
    private String reviewText;

    public LeaveReviewCommand(Book book, Member member) {
        this.book = book;
        this.member = member;
    }

    @Override
    public void execute() {
        // User can only review if they have the book (or have had it), 
        // but for simplicity, we allow it if they currently borrow it.
        if (member.getBorrowedBooks().contains(book)) {
            System.out.print("Enter your review for '" + book.getTitle() + "': ");
            reviewText = inputScanner.nextLine();
            book.addUserReview(member.getName() + ": " + reviewText);
            System.out.println("Success: Review added!");
        } else {
            System.out.println("Error: You can only review books you are currently borrowing.");
        }
    }

    @Override
    public void undo() {
        System.out.println("Undo not supported for reviews (Review remains).");
    }
}