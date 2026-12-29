package com.shopping.dao;

import com.shopping.model.Product;
import com.shopping.model.ProductSort;

import java.math.BigDecimal;
import java.sql.Connection;
import java.util.List;
import java.util.Optional;

public interface ProductDao {

    Optional<Product> findById(int id);

    Optional<Product> findByCode(String code);

    List<Product> findAll(boolean includeInactive);

    List<Product> search(String keyword, Integer categoryId, BigDecimal minPrice,
                         BigDecimal maxPrice, boolean inStockOnly,
                         ProductSort sortBy, boolean includeInactive);

    boolean existsByName(String name);

    boolean existsByNameExcludingId(String name, int excludeProductId);

    String nextProductCode();

    Product insert(Product product);

    void update(Product product);

    void deleteById(int id);

    List<Product> findLowStock(int threshold);

    /**
     * Atomically decrements product stock ONLY if stock >= quantity.
     * Used inside checkout transactions to prevent overselling.
     */
    boolean decrementStockIfAvailable(Connection conn, int productId, int quantity);

    /**
     * Restores product stock inside an order cancellation transaction.
     */
    void restoreStock(Connection conn, int productId, int quantity);

    int countAll(boolean includeInactive);

    int countOutOfStock();
}
