package prev.sympsel;

import prev.sympsel.entity.BookManageSystem;

public class Main {
    public static void main(String[] args) {
        BookManageSystem bookManageSystem = new BookManageSystem();
        bookManageSystem.addBook("1", "Spring Boot", 19.9);
        bookManageSystem.addBook("2", "Spring Cloud", 29.9);
        bookManageSystem.addBook("3", "Spring Cloud Alibaba", 39.9);
        bookManageSystem.listBooks();
    }
}
