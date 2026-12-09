
package model;

public class Category {

    private final String categoryId;
    private String categoryName;

    public Category(String categoryId, String categoryName) {

        if (categoryId == null || categoryId.isBlank()) {
            throw new IllegalArgumentException("Category ID cannot be empty.");
        }

        if (categoryName == null || categoryName.isBlank()) {
            throw new IllegalArgumentException("Category name cannot be empty.");
        }

        this.categoryId = categoryId;
        this.categoryName = categoryName;
    }

    public String getCategoryId() {
        return categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {

        if (categoryName == null || categoryName.isBlank()) {
            throw new IllegalArgumentException("Category name cannot be empty.");
        }

        this.categoryName = categoryName;
    }

    @Override
    public String toString() {
        return "Category ID: " + categoryId
                + "\nCategory Name: " + categoryName;
    }
}