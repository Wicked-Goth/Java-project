public class Book extends Item implements Borrowable {
    private final String author;
    private final int price;
    private boolean borrowed;

    public Book(int id, String title, String author, int price, boolean borrowed) {
        super(id, title);
        this.author = author;
        this.price = price;
        this.borrowed = borrowed;
    }

    public String getAuthor() {
        return author;
    }

    public int getPrice() {
        return price;
    }

    @Override
    public boolean isBorrowed() {
        return borrowed;
    }

    @Override
    public void borrow() {
        borrowed = true;
    }

    @Override
    public void returnItem() {
        borrowed = false;
    }

    @Override
    public String getDescription() {
        return "ID: " + getId()
                + "\nTitle: " + getTitle()
                + "\nAuthor: " + author
                + "\nPrice: " + price
                + "\nStatus: " + (borrowed ? "Borrowed" : "Available");
    }

    @Override
    public String toString() {
        return getId() + ";" + getTitle() + ";" + author + ";" + price + ";" + borrowed;
    }
}
