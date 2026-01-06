package prev.sympsel.entity;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

//@SuppressWarnings("unused")
public class BookManageSystem {

    private final List<Book> books;
    private final Map<String, Integer> bookCounts;

    public BookManageSystem() {
        books = new ArrayList<>();
        bookCounts = new HashMap<>();
    }

    public void addBook(String id, String title, Double price) {
        addBook(new Book(id, title, price));
    }

    public void addBook(Book book) {
        if (book == null) {
            return;
        }
        if (bookCounts.containsKey(book.getId())) {
            modifyBookCount(book, 1);
        } else {
            this.books.add(book);
            String id = book.getId();
            bookCounts.put(id, bookCounts.getOrDefault(id, 0) + 1);
        }
    }

    public void listBooks() {
        for (Book book : books) {
            System.out.println("{" + book + ", count: " + getBookCount(book) + "}");
        }
    }

    public enum SortType {
        ID,
        TITLE,
        PRICE
    }

    public void sortBy(SortType sortType, boolean isAsc) {
        switch (sortType) {
            case ID:
                sortById(isAsc);
                break;
            case TITLE:
                sortByTitle(isAsc);
                break;
            case PRICE:
                sortByPrice(isAsc);
                break;
        }
    }

    public int getBookCount(Book book) {
        if (book == null) {
            return 0;
        }
        return bookCounts.getOrDefault(book.getId(), 0);
    }

    private void sortById(boolean isAsc) {
        if (isAsc) {
            books.sort(Comparator.comparing(Book::getId));
        } else {
            books.sort((o1, o2) -> o2.getId().compareTo(o1.getId()));
        }
    }

    private void sortByTitle(boolean isAsc) {
        if (isAsc) {
            books.sort(Comparator.comparing(Book::getTitle));
        } else {
            books.sort((o1, o2) -> o2.getTitle().compareTo(o1.getTitle()));
        }
    }

    private void sortByPrice(boolean isAsc) {
        if (isAsc) {
            books.sort(Comparator.comparing(Book::getPrice));
        } else {
            books.sort((o1, o2) -> o2.getPrice().compareTo(o1.getPrice()));
        }
    }

    public Book findBookById(String id) {
        for (Book book : books) {
            if (book.getId().equals(id)) {
                return book;
            }
        }
        return null;
    }

    public Book findBookByTitle(String title) {
        for (Book book : books) {
            if (book.getTitle().equals(title)) {
                return book;
            }
        }
        return null;
    }

    public void removeBook(Book book) {
        books.remove(book);
    }

    public int modifyBookCount(Book book, int count) {
        if (book == null) {
            throw new IllegalArgumentException("Book cannot be null");
        }
        String id = book.getId();
        bookCounts.put(id, bookCounts.getOrDefault(id, 0) + count);
        return getBookCount(book);
    }

    public void saveData() {
        File file = new File(Path.books);
        if (!file.exists()) {
            try {
                file.createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        try (FileWriter writer = new FileWriter(file)) {
            for (Book book : books) {
                writer.write(book.getId() + " '" + book.getTitle() + "' " + book.getPrice() + " " + getBookCount(book) + "\n");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // 匹配 ID '书名' 价格 数量 格式的正则表达式
    private static final String BOOK_DATA_PATTERN = "^(\\S+)\\s+'([^']*)'\\s+([\\d.]+)\\s+(\\d+)$";

    public void loadData() {
        File file = new File(Path.books);
        if (!file.exists()) {
            return;
        }

        Pattern pattern = Pattern.compile(BOOK_DATA_PATTERN);
        
        try (Scanner scanner = new Scanner(file)) { 
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                if (line.isEmpty()) {
                    continue;
                }
                Matcher matcher = pattern.matcher(line);
                if (matcher.matches()) {
                    String id = matcher.group(1);
                    String title = matcher.group(2);
                    Double price = Double.parseDouble(matcher.group(3));
                    int count = Integer.parseInt(matcher.group(4));
                    Book book = new Book(id, title, price);
//                    for (int i = 0; i < count; i++) {
//                        addBook(book);
//                    }
                    addBook(book);
                    if (count > 1) {
                        modifyBookCount(book, count - 1);
                    }
                } else {
                    System.out.println("Invalid book data: " + line);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
