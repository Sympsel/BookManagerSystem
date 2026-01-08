package prev.sympsel.entity;

import lombok.Getter;
import prev.sympsel.dadabase.DatabaseManager;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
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
    private final Map<String, Long> bookCounts;

    private BookManageSystem() {
        books = new ArrayList<>();
        bookCounts = new HashMap<>();

        DatabaseManager.initDatabase();
        DatabaseManager.initBookTable();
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
            bookCounts.put(book.getId(), 1L);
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

    public Long getBookCount(Book book) {
        if (book == null) {
            return 0L;
        }
        return bookCounts.getOrDefault(book.getId(), 0L);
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
            books.sort(Comparator.comparingLong(this::getBookCount));
        } else {
            books.sort((o1, o2) -> Long.compare(getBookCount(o2), getBookCount(o1)));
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
        bookCounts.remove(book.getId());
    }

    /**
     * 修改图书数量
     * @param book 要修改数量的图书对象，一般为find系列方法的返回值
     * @param countOffset 图书数量的变化量
     */
    public void modifyBookCount(Book book, long countOffset) {
        if (book == null) {
            throw new IllegalArgumentException("Book cannot be null");
        }
        String id = book.getId();
        long cnt = bookCounts.getOrDefault(id, 0L) + countOffset;
        if (cnt < 0) {
            throw new IllegalArgumentException("Count cannot be negative");
        }
        bookCounts.put(id, cnt);
    }

    public void saveDataToFile() {
        File file = new File(ConstValue.SAVE_PATH);
        if (!file.exists()) {
            try {
                boolean newFile = file.createNewFile();
                if (!newFile) {
                    System.out.println("Failed to create file.");
                }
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

    public void saveDataToDatabase() {
        try {
            Connection connection = DatabaseManager.getConnection();
            PreparedStatement statement = connection.prepareStatement("truncate books");
            statement.execute();
            for (Book book : books) {
                statement = connection.prepareStatement("insert into books values (?, ?, ?, ?)");
                statement.setString(1, book.getId());
                statement.setString(2, book.getTitle());
                statement.setDouble(3, book.getPrice());
                statement.setLong(4, getBookCount(book));
                statement.execute();
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /** 匹配
     ID '书名' 价格 数量
     格式的正则表达式
    */
    private static final String BOOK_DATA_PATTERN = "^(\\S+)\\s+'([^']*)'\\s+([\\d.]+)\\s+(\\d+)$";

    public void loadDataFromFile() {
        File file = new File(ConstValue.SAVE_PATH);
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

    public void loadDataFromDatabase() {
        clear();
        try {
            Connection connection = DatabaseManager.getConnection();
            PreparedStatement statement = connection.prepareStatement("select id, title, price, count from books");
            ResultSet resultSet = statement.executeQuery();
            while (resultSet.next()) {
                Book book = new Book(resultSet.getString("id"), resultSet.getString("title"), resultSet.getDouble("price"));
//                addBook(book);
                long count = resultSet.getLong("count");
                addBook(book);
                modifyBookCount(book, count - 1);
            }
//            connection.prepareStatement()
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public long getBookCountMax() {
        return bookCounts.values().stream().mapToLong(Long::longValue).max().orElse(0L);
    }

    public long getBookCountMin() {
        return bookCounts.values().stream().mapToLong(Long::longValue).min().orElse(0L);
    }

    public double getBookPriceMax() {
        return books.stream().mapToDouble(Book::getPrice).max().orElse(0.0);
    }

    public double getBookPriceMin() {
        return books.stream().mapToDouble(Book::getPrice).min().orElse(0.0);
    }

    public int getBookCountSum() {
        return bookCounts.values().stream().mapToInt(Long::intValue).sum();
    }

    public double getBookPriceSum() {
        return books.stream().mapToDouble(Book::getPrice).sum();
    }

    public long getBookCountAvg() {
        if (bookCounts.isEmpty()) {
            return -1L;
        }
        return getBookCountSum() / bookCounts.size();
    }

    public double getBookPriceAvg() {
        if (books.isEmpty()) {
            return -1.0;
        }
        return getBookPriceSum() / books.size();
    }
}
