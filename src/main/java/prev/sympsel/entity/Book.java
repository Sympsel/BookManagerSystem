package prev.sympsel.entity;

import lombok.Data;

@Data
public class Book {
    private String id;
    private String title;
    private Double price;

    public Book(String id, String title, Double price) {
        if (!checkFormat(id, title, price)) {
            throw new IllegalArgumentException("Invalid book format");
        }
        this.id = id;
        this.title = title;
        this.price = price;
    }

    public String toString() {
        return "[id: " + id + ", title: " + title + ", price: " + price + "]";
    }

    private boolean checkFormat(String id, String title, Double price) {
        return checkId(id) && checkTitle(title) && checkPrice(price);
    }

    public static boolean checkId(String id) {
        return id != null && id.matches("[0-9]+") && id.length() == ConstValue.ID_LENGTH;
    }

    public static boolean checkPrice(Double price) {
        return price != null && price >= 0 && price <= Math.pow(10, ConstValue.PRICE_MAX_LENGTH - 2);
    }

    public static boolean checkTitle(String title) {
        return title != null && !title.isEmpty() && title.length() <= ConstValue.TITLE_MAX_LENGTH;
    }
}
