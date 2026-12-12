package shop.support;

import shop.Cart;

public class CartWorld {

    private Cart cart;
    private Exception lastError;

    public CartWorld() {
        this.cart = new Cart();
    }

    public void reset() {
        this.cart = new Cart();
        this.lastError = null;
    }

    public Cart getCart() {
        return cart;
    }

    public Exception getLastError() {
        return lastError;
    }

    public void setLastError(Exception lastError) {
        this.lastError = lastError;
    }

    public void clearError() {
        this.lastError = null;
    }
}
