import java.util.*;

abstract class Item {
    // Encapsulated fields (private)
    private final String id;
    private String title;
    private boolean borrowed;
    private String borrower;

    public Item(String id, String title) {
        this.id = id;
        setTitle(title); // use setter to enforce validation
        this.borrowed = false;
        this.borrower = null;
    }

    // Encapsulation: controlled access via getters/setters
    public String getId() { return id; }
    public String getTitle() { return title; }
    public void setTitle(String title) {
        if (title == null || title.trim().isEmpty()) throw new IllegalArgumentException("Title required");
        this.title = title.trim();
    }
    public boolean isBorrowed() { return borrowed; }
    protected void setBorrowed(boolean b) { this.borrowed = b; }
    public String getBorrower() { return borrower; }
    protected void setBorrower(String borrower) { this.borrower = borrower; }

    // Abstraction: define common operations without implementation
    public abstract boolean checkout(String user);
    public abstract void returnItem();

    // A concrete helper method shared by subclasses
    public void info() {
        System.out.printf("Item[%s] title='%s' borrowed=%s by=%s%n",
            id, title, borrowed, borrower == null ? "none" : borrower);
    }
}

// Inheritance: Book extends Item
class Book extends Item {
    private final String author;

    public Book(String id, String title, String author) {
        super(id, title);
        this.author = author;
    }

    public String getAuthor() { return author; }

    // Polymorphism (runtime): override checkout/returnItem
    @Override
    public boolean checkout(String user) {
        if (isBorrowed()) {
            System.out.println("Book already borrowed: " + getTitle());
            return false;
        }
        setBorrowed(true);
        setBorrower(user);
        System.out.println(user + " checked out book: " + getTitle());
        return true;
    }

    @Override
    public void returnItem() {
        if (!isBorrowed()) {
            System.out.println("Book was not borrowed: " + getTitle());
            return;
        }
        System.out.println(getBorrower() + " returned book: " + getTitle());
        setBorrower(null);
        setBorrowed(false);
    }

    // Compile-time polymorphism (method overloading)
    public boolean checkout(String user, int days) {
        System.out.println("Checked out for " + days + " days.");
        return checkout(user);
    }
}

// Another subclass
class Magazine extends Item {
    private final int issueNumber;

    public Magazine(String id, String title, int issueNumber) {
        super(id, title);
        this.issueNumber = issueNumber;
    }

    public int getIssueNumber() { return issueNumber; }

    @Override
    public boolean checkout(String user) {
        if (isBorrowed()) {
            System.out.println("Magazine already borrowed: " + getTitle());
            return false;
        }
        // Suppose magazines are only allowed 3-day checkout (business rule)
        setBorrowed(true);
        setBorrower(user);
        System.out.println(user + " checked out magazine: " + getTitle() + " (issue " + issueNumber + ")");
        return true;
    }

    @Override
    public void returnItem() {
        if (!isBorrowed()) {
            System.out.println("Magazine was not borrowed: " + getTitle());
            return;
        }
        System.out.println(getBorrower() + " returned magazine: " + getTitle());
        setBorrower(null);
        setBorrowed(false);
    }
}

public class LibraryDemo {
    public static void main(String[] args) {
        List<Item> items = new ArrayList<>();
        items.add(new Book("B001", "Effective Java", "Joshua Bloch"));
        items.add(new Magazine("M101", "Science Monthly", 42));
        items.add(new Book("B002", "Clean Code", "Robert C. Martin"));

        // Polymorphism: treat all as Item
        for (Item it : items) it.info();

        // Runtime polymorphism in action:
        Item chosen = items.get(0); // reference type Item, runtime object Book
        chosen.checkout("Sriharsha"); // calls Book.checkout() at runtime
        items.get(1).checkout("Anitha"); // Magazine.checkout()

        // Demonstrate compile-time polymorphism (overload)
        if (items.get(0) instanceof Book) {
            Book b = (Book) items.get(0);
            b.checkout("Pradeep", 14); // overloaded method
        }

        // Show polymorphic iteration (different behavior depending on subclass)
        System.out.println("\n--- After checkouts ---");
        for (Item it : items) it.info();

        // Returning items
        for (Item it : items) it.returnItem();

        System.out.println("\n--- Final state ---");
        for (Item it : items) it.info();
    }
}
