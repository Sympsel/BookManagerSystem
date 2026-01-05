package prev.sympsel.entity;

import java.util.ArrayList;
import java.util.List;

public class BookManageSystem {

    private List<Book> books;

    public BookManageSystem() {
        books = new ArrayList<>();
    }
    public void addBook(String id, String title, Double price) {
        addBook(new Book(id, title, price));
    }
    public void addBook(Book book) {
        this.books.add(book);
    }

    public void listBooks() {
        for (Book book : books) {
            System.out.println(book);
        }
    }
}
