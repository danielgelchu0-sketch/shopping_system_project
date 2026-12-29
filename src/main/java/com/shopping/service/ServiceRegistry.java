package com.shopping.service;

import com.shopping.dao.CartDao;
import com.shopping.dao.CategoryDao;
import com.shopping.dao.OrderDao;
import com.shopping.dao.PaymentDao;
import com.shopping.dao.ProductDao;
import com.shopping.dao.UserDao;
import com.shopping.dao.impl.JdbcCartDao;
import com.shopping.dao.impl.JdbcCategoryDao;
import com.shopping.dao.impl.JdbcOrderDao;
import com.shopping.dao.impl.JdbcPaymentDao;
import com.shopping.dao.impl.JdbcProductDao;
import com.shopping.dao.impl.JdbcUserDao;

/**
 * Simple dependency wiring container so all Swing frames share the same DAOs and services.
 */
public final class ServiceRegistry {

    private static final ServiceRegistry INSTANCE = new ServiceRegistry();

    private final UserDao userDao = new JdbcUserDao();
    private final CategoryDao categoryDao = new JdbcCategoryDao();
    private final ProductDao productDao = new JdbcProductDao();
    private final CartDao cartDao = new JdbcCartDao();
    private final OrderDao orderDao = new JdbcOrderDao();
    private final PaymentDao paymentDao = new JdbcPaymentDao();

    private final AuthService authService = new AuthService(userDao);
    private final ProductService productService = new ProductService(productDao, categoryDao);
    private final CartService cartService = new CartService(cartDao, productDao);
    private final OrderService orderService = new OrderService(orderDao, cartDao, productDao, paymentDao);
    private final ReceiptService receiptService = new ReceiptService();
    private final ReportService reportService = new ReportService(productDao, orderDao, userDao);

    private ServiceRegistry() {
    }

    public static ServiceRegistry get() {
        return INSTANCE;
    }

    public AuthService auth() {
        return authService;
    }

    public ProductService products() {
        return productService;
    }

    public CartService cart() {
        return cartService;
    }

    public OrderService orders() {
        return orderService;
    }

    public ReceiptService receipts() {
        return receiptService;
    }

    public ReportService reports() {
        return reportService;
    }
}
