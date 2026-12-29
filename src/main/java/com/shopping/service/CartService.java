package com.shopping.service;

import com.shopping.dao.CartDao;
import com.shopping.dao.ProductDao;
import com.shopping.model.CartItem;
import com.shopping.model.Product;
import com.shopping.util.PricingUtil;
import com.shopping.util.ValidationUtil;

import java.util.List;

/**
 * Manages a customer's persistent shopping cart with strict stock enforcement.
 */
public class CartService {

    private final CartDao cartDao;
    private final ProductDao productDao;

    public CartService(CartDao cartDao, ProductDao productDao) {
        this.cartDao = cartDao;
        this.productDao = productDao;
    }

    public List<CartItem> getCartItems(int userId) {
        return cartDao.findByUserId(userId);
    }

    public int getCartItemCount(int userId) {
        return cartDao.countItems(userId);
    }

    public PricingUtil.OrderTotals getCartTotals(int userId) {
        List<CartItem> items = cartDao.findByUserId(userId);
        List<PricingUtil.PricedLine> lines = items.stream()
            .map(CartItem::toPricedLine)
            .toList();
        return PricingUtil.calculateOrderTotals(lines);
    }

    public void addToCart(int userId, int productId, int quantityToAdd) {
        if (!ValidationUtil.isValidQuantity(quantityToAdd)) {
            throw new ServiceException("Quantity must be at least 1.");
        }
        Product product = productDao.findById(productId)
            .orElseThrow(() -> new ServiceException("Product not found."));
        if (!product.isActive()) {
            throw new ServiceException("This product is no longer available for purchase.");
        }
        if (product.getStock() <= 0) {
            throw new ServiceException("This product is currently out of stock.");
        }

        int currentQty = cartDao.findItem(userId, productId)
            .map(CartItem::getQuantity)
            .orElse(0);
        int newTotalQty = currentQty + quantityToAdd;

        if (newTotalQty > product.getStock()) {
            throw new ServiceException(
                "Only " + product.getStock() + " unit(s) available in stock"
                    + (currentQty > 0 ? " (you already have " + currentQty + " in your cart)." : "."));
        }

        cartDao.upsertItem(userId, productId, newTotalQty);
    }

    public void updateQuantity(int userId, int productId, int newQuantity) {
        if (!ValidationUtil.isValidQuantity(newQuantity)) {
            throw new ServiceException("Quantity must be at least 1. Use Remove to delete the item.");
        }
        Product product = productDao.findById(productId)
            .orElseThrow(() -> new ServiceException("Product not found."));
        if (!product.isActive()) {
            throw new ServiceException("This product is no longer available.");
        }
        if (newQuantity > product.getStock()) {
            throw new ServiceException("Only " + product.getStock() + " unit(s) of '"
                + product.getName() + "' are available in stock.");
        }
        cartDao.updateQuantity(userId, productId, newQuantity);
    }

    public void removeFromCart(int userId, int productId) {
        cartDao.removeItem(userId, productId);
    }

    public void clearCart(int userId) {
        cartDao.clearCart(userId);
    }
}
