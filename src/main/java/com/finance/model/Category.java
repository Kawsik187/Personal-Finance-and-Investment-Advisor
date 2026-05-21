package com.finance.model;

public class Category {
    private int categoryId;
    private int userId;
    private String name;
    private String type; // 'Income' or 'Expense'
    private Integer parentCategoryId; // Null if no parent

    public Category() {}

    public Category(int categoryId, int userId, String name, String type, Integer parentCategoryId) {
        this.categoryId = categoryId;
        this.userId = userId;
        this.name = name;
        this.type = type;
        this.parentCategoryId = parentCategoryId;
    }

    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public Integer getParentCategoryId() { return parentCategoryId; }
    public void setParentCategoryId(Integer parentCategoryId) { this.parentCategoryId = parentCategoryId; }
}
