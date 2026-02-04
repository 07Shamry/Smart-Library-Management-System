import java.util.*;

public abstract class BookDecorator implements IBook {
    protected IBook decoratedBook;

    public BookDecorator(IBook book) {
        this.decoratedBook = book;
    }

    public void displayDetails() { decoratedBook.displayDetails(); }
    public String getTitle() { return decoratedBook.getTitle(); }
    public String getBookId() { return decoratedBook.getBookId(); }
    public String getAuthor() { return decoratedBook.getAuthor(); } // <-- Delegated
    public boolean isAvailable() { return decoratedBook.isAvailable(); }

    // Helper to get the inner book
    public IBook getDecoratedBook() { return decoratedBook; }
}

// --- CONCRETE DECORATORS ---

class FeaturedBookDecorator extends BookDecorator {
    public FeaturedBookDecorator(IBook book) { super(book); }
    @Override
    public void displayDetails() {
        super.displayDetails();
        System.out.println("   *** FEATURED SELECTION ***");
    }
}

class RecommendedBookDecorator extends BookDecorator {
    public RecommendedBookDecorator(IBook book) { super(book); }
    @Override
    public void displayDetails() {
        super.displayDetails();
        System.out.println("   *** LIBRARIAN RECOMMENDED ***");
    }
}

class SpecialEditionDecorator extends BookDecorator {
    public SpecialEditionDecorator(IBook book) { super(book); }
    @Override
    public void displayDetails() {
        super.displayDetails();
        System.out.println("   *** SPECIAL COLLECTOR'S EDITION ***");
    }
}