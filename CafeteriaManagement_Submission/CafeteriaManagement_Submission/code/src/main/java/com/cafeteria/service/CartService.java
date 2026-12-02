package com.cafeteria.service;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

import com.cafeteria.dao.CartDAO;
import com.cafeteria.dao.FoodDAO;
import com.cafeteria.dao.OrderDAO;
import com.cafeteria.model.CartItemView;
import com.cafeteria.model.Food;

public class CartService {

    private final CartDAO cartDAO;
    private final FoodDAO foodDAO;
    private final OrderDAO orderDAO;

    public CartService() {
        this.cartDAO = new CartDAO();
        this.foodDAO = new FoodDAO();
        this.orderDAO = new OrderDAO();
    }

    public List<CartItemView> getCartItems(int userId) throws SQLException {
        return cartDAO.getCartItems(userId);
    }

    public BigDecimal getCartTotal(int userId) throws SQLException {
        // Goi MySQL Function fn_GetCartTotal
        return cartDAO.getCartTotalByFunction(userId);
    }

    public void addToCart(int userId, int foodId, int quantity) throws SQLException {
        if (quantity <= 0) {
            throw new IllegalArgumentException("So luong phai lon hon 0!");
        }
        Food food = foodDAO.getFoodById(foodId);
        if (food == null) {
            throw new IllegalArgumentException("Khong tim thay mon an voi ID = " + foodId);
        }
        if (!"AVAILABLE".equals(food.getStatus())) {
            throw new IllegalStateException(
                    "Mon an nay hien dang o trang thai " + food.getStatus() + ", khong the dat!");
        }
        cartDAO.addOrIncrementItem(userId, foodId, quantity);
    }

    public boolean updateCartItemQuantity(int userId, int foodId, int newQuantity)
            throws SQLException {
        if (newQuantity <= 0) {
            return cartDAO.removeItem(userId, foodId);
        }
        Food food = foodDAO.getFoodById(foodId);
        if (food == null) {
            throw new IllegalArgumentException("Mon an khong ton tai!");
        }
        return cartDAO.updateItemQuantity(userId, foodId, newQuantity);
    }

    public boolean removeCartItem(int userId, int foodId) throws SQLException {
        return cartDAO.removeItem(userId, foodId);
    }

    public void clearCart(int userId) throws SQLException {
        cartDAO.clearCart(userId);
    }

    public void checkout(int userId, String paymentMethod) throws SQLException {
        if (!"CASH".equals(paymentMethod)
                && !"MOMO".equals(paymentMethod)
                && !"BANK_TRANSFER".equals(paymentMethod)) {
            throw new IllegalArgumentException("Phuong thuc thanh toan khong hop le!");
        }
        // Goi Stored Procedure + Transaction sp_Checkout_Cart
        orderDAO.checkoutCart(userId, paymentMethod);
    }
}
