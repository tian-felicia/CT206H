
package com.cafeteria.model;

public class CartDetail {

    private int cartDetailId;
    private int cartId;
    private int foodId;
    private int quantity;

    public CartDetail() {
    }

    public CartDetail(int cartDetailId, int cartId,
                      int foodId, int quantity) {
        this.cartDetailId = cartDetailId;
        this.cartId = cartId;
        this.foodId = foodId;
        this.quantity = quantity;
    }

    public int getCartDetailId() {
        return cartDetailId;
    }

    public void setCartDetailId(int cartDetailId) {
        this.cartDetailId = cartDetailId;
    }

    public int getCartId() {
        return cartId;
    }

    public void setCartId(int cartId) {
        this.cartId = cartId;
    }

    public int getFoodId() {
        return foodId;
    }

    public void setFoodId(int foodId) {
        this.foodId = foodId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
}
