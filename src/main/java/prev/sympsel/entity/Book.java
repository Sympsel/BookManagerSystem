package prev.sympsel.entity;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class Book {
    private String id;
    private String title;
    private Double price;

    public String toString() {
        return "[id: " + id + ", title: " + title + ", price: " + price + "]";
    }
}
