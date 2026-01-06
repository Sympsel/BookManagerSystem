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
        return id != null && id.matches("[0-9]+") && id.length() == 3 &&
                title != null && !title.isEmpty() && title.length() <= 50 &&
                price != null && price >= 0;
    }
}
