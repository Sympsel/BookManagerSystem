package prev.sympsel;

import prev.sympsel.entity.BookManageSystem;

public class Main {
    public static void main(String[] args) {
        BookManageSystem bookManageSystem = new BookManageSystem();
//        bookManageSystem.addBook("001", "Spring Boot", 19.9);
//        bookManageSystem.addBook("003", "Spring Cloud Alibaba", 39.9);
//        bookManageSystem.addBook("003", "Spring Cloud Alibaba", 39.9);
//        bookManageSystem.addBook("003", "Spring Cloud Alibaba", 39.9);
//        bookManageSystem.addBook("002", "Spring Cloud", 29.9);
        bookManageSystem.loadData();
        bookManageSystem.sortBy(BookManageSystem.SortType.ID, false);
        bookManageSystem.listBooks();
        bookManageSystem.addBook("004", "Ciallo Map", 23.9);
        bookManageSystem.saveData();

//        System.out.println("Count of 'Spring Cloud' is: " + bookManageSystem.getBookCount(bookManageSystem.findBookByTitle("Spring Cloud")));
//        System.out.println("Count of book_id = 1 is: " + bookManageSystem.getBookCount(bookManageSystem.findBookById("1")));
    }
}
