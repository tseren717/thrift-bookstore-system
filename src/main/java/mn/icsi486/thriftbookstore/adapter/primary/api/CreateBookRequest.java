package mn.icsi486.thriftbookstore.adapter.primary.api;

public class CreateBookRequest {
    private String title;
    private String author;
    private String isbn;
    private Double price;
    private String description;
    private String condition;
    private String category;

    public CreateBookRequest() {
    }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }

    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCondition() { return condition; }
    public void setCondition(String condition) { this.condition = condition; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
}
