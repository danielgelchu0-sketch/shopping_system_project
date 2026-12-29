package com.shopping.dao;

import com.shopping.model.Order;
import com.shopping.model.OrderItem;
import com.shopping.model.OrderSort;
import com.shopping.model.OrderStatus;

import java.math.BigDecimal;
import java.sql.Connection;
import java.util.List;
import java.util.Optional;

public interface OrderDao {

    Optional<Order> findById(int id);

    Optional<Order> findByCode(String code);

    List<Order> findByUserId(int userId);

    List<Order> findAll();

    List<Order> search(String keyword, OrderStatus statusFilter, OrderSort sortBy);

    List<OrderItem> findItemsByOrderId(int orderId);

    String nextOrderCode();

    String nextOrderCode(Connection conn);

    Order insertOrder(Connection conn, Order order);

    void insertOrderItems(Connection conn, int orderId, List<OrderItem> items);

    void updateStatus(int orderId, OrderStatus status);

    void updateStatus(Connection conn, int orderId, OrderStatus status);

    void deleteById(int orderId);

    int countAll();

    int countByStatus(OrderStatus status);

    BigDecimal sumRevenue();
}
