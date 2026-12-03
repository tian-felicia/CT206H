package com.cafeteria.service;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.cafeteria.dao.CategoryDAO;
import com.cafeteria.dao.FoodDAO;
import com.cafeteria.model.Category;
import com.cafeteria.model.Food;

public class MenuService {

    private final CategoryDAO categoryDAO;
    private final FoodDAO foodDAO;

    public MenuService() {
        this.categoryDAO = new CategoryDAO();
        this.foodDAO = new FoodDAO();
    }

    public List<Category> getAllCategories() throws SQLException {
        return categoryDAO.getAllCategories();
    }

    public Map<Integer, String> getCategoryNameMap() throws SQLException {
        Map<Integer, String> map = new HashMap<>();
        for (Category c : categoryDAO.getAllCategories()) {
            map.put(c.getCategoryId(), c.getCategoryName());
        }
        return map;
    }

    public boolean addCategory(String name) throws SQLException {
        return categoryDAO.addCategory(name);
    }

    public boolean updateCategory(int categoryId, String newName) throws SQLException {
        if (categoryDAO.getCategoryById(categoryId) == null) {
            throw new IllegalArgumentException("Khong tim thay danh muc #" + categoryId);
        }
        return categoryDAO.updateCategory(categoryId, newName);
    }

    public List<Food> getAllFoods() throws SQLException {
        return foodDAO.getAllFoods();
    }

    public List<Food> getAvailableFoods() throws SQLException {
        return foodDAO.getAvailableFoods();
    }

    public List<Food> searchFoods(String keyword) throws SQLException {
        return foodDAO.searchFoodsByName(keyword);
    }

    public List<Food> getFoodsByCategory(int categoryId) throws SQLException {
        return foodDAO.getFoodsByCategory(categoryId);
    }

    public Food getFoodById(int foodId) throws SQLException {
        return foodDAO.getFoodById(foodId);
    }

    public boolean addFood(int categoryId, String foodName, BigDecimal price, String status)
            throws SQLException {
        if (categoryDAO.getCategoryById(categoryId) == null) {
            throw new IllegalArgumentException("Danh muc #" + categoryId + " khong ton tai!");
        }
        if (price.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Gia mon an phai >= 0!");
        }
        validateFoodStatus(status);
        Food food = new Food();
        food.setCategoryId(categoryId);
        food.setFoodName(foodName);
        food.setPrice(price);
        food.setStatus(status);
        return foodDAO.addFood(food);
    }

    public boolean updateFood(int foodId, String foodName, BigDecimal price, String status)
            throws SQLException {
        if (foodDAO.getFoodById(foodId) == null) {
            throw new IllegalArgumentException("Khong tim thay mon an #" + foodId);
        }
        if (price.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Gia mon an phai >= 0!");
        }
        validateFoodStatus(status);
        return foodDAO.updateFood(foodId, foodName, price, status);
    }

    public boolean updateFoodStatus(int foodId, String status) throws SQLException {
        if (foodDAO.getFoodById(foodId) == null) {
            throw new IllegalArgumentException("Khong tim thay mon an #" + foodId);
        }
        validateFoodStatus(status);
        return foodDAO.updateFoodStatus(foodId, status);
    }

    private void validateFoodStatus(String status) {
        if (!"AVAILABLE".equals(status)
                && !"SOLD_OUT".equals(status)
                && !"DISCONTINUED".equals(status)) {
            throw new IllegalArgumentException(
                    "Trang thai mon chi hop le: AVAILABLE, SOLD_OUT, hoac DISCONTINUED!");
        }
    }
}
