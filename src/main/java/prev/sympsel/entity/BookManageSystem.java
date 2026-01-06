package prev.sympsel.entity;

import lombok.Getter;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 图书管理系统 - 使用单列模式保证仅存在一个实例，并且通过双检保证线程安全
 */
@SuppressWarnings("unused")
@Getter
public class BookManageSystem {

    private static volatile BookManageSystem instance;

    private final List<Book> books;
    private final Map<String, Integer> bookCounts;

    private BookManageSystem() {
        books = new ArrayList<>();
        bookCounts = new HashMap<>();
    }

    /**
     * 获取单例
     * @return 图书管理系统对象的单例
     */
    public static BookManageSystem getInstance() {
        if (instance == null) {
            synchronized (BookManageSystem.class) {
                if (instance == null) {
                    instance = new BookManageSystem();
                }
            }
        }
        return instance;
    }

    public void clear() {
        books.clear();
        bookCounts.clear();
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
            bookCounts.put(book.getId(), 1);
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
        PRICE,
        COUNT
    }

    /**
     * 给图书排序
     * @param sortType 按照什么字段排序
     * @param isAsc 是否升序
     */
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
            case COUNT:
                sortByCount(isAsc);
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

    private void sortByCount(boolean isAsc) {
        if (isAsc) {
            books.sort(Comparator.comparingInt(this::getBookCount));
        } else {
            books.sort((o1, o2) -> getBookCount(o2) - getBookCount(o1));
        }
    }

    /**
     * 根据ID查找图书
     * @param id 图书ID
     * @return 找到的图书对象
     */
    public Book findBookById(String id) {
        for (Book book : books) {
            if (book.getId().equals(id)) {
                return book;
            }
        }
        return null;
    }

    /**
     * 根据标题查找图书
     * @param title 图书标题
     * @return 找到的图书对象
     */
    public Book findBookByTitle(String title) {
        for (Book book : books) {
            if (book.getTitle().equals(title)) {
                return book;
            }
        }
        return null;
    }

    /**
     * 删除图书
     * @param book 要删除的图书对象，一般为find系列方法的返回值
     */
    public void removeBook(Book book) {
        books.remove(book);
    }

    /**
     * 修改图书数量
     * @param book 要修改数量的图书对象，一般为find系列方法的返回值
     * @param countOffset 图书数量的变化量
     */
    public void modifyBookCount(Book book, int countOffset) {
        if (book == null) {
            throw new IllegalArgumentException("Book cannot be null");
        }
        String id = book.getId();
        int cnt = bookCounts.getOrDefault(id, 0) + countOffset;
        if (cnt < 0) {
            throw new IllegalArgumentException("Count cannot be negative");
        }
        bookCounts.put(id, cnt);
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

    /** 匹配
     ID '书名' 价格 数量
     格式的正则表达式
    */
    private static final String BOOK_DATA_PATTERN = "^(\\S+)\\s+'([^']*)'\\s+([\\d.]+)\\s+(\\d+)$";

    public void loadDataFromFile() {
        File file = new File(Path.books);
        if (!file.exists()) {
            return;
        }

        clear();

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
