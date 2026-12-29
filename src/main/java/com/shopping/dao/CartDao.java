package com.shopping.dao;

import com.shopping.model.CartItem;

import java.sql.Connection;
import java.util.List;
import java.util.Optional;

public interface CartDao {

    List<CartItem> findByUserId(int userId);

    Optional<CartItem> findItem(int userId, int productId);

    /** Inserts a new cart item or updates its quantity if already present. */
    void upsertItem(int userId, int productId, int quantity);

    void updateQuantity(int userId, int productId, int quantity);

    void removeItem(int userId, int productId);

    void clearCart(int userId);

    void clearCart(Connection conn, int userId);

    int countItems(int userId);
}
