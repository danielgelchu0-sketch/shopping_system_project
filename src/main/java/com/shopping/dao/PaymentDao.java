package com.shopping.dao;

import com.shopping.model.Payment;
import com.shopping.model.PaymentStatus;

import java.sql.Connection;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface PaymentDao {

    Optional<Payment> findById(int id);

    Optional<Payment> findByOrderId(int orderId);

    List<Payment> findByUserId(int userId);

    List<Payment> findAll();

    String nextPaymentCode();

    String nextPaymentCode(Connection conn);

    Payment insert(Connection conn, Payment payment);

    void updateStatus(int paymentId, PaymentStatus status, String referenceCode, LocalDateTime paidAt);

    void updateStatus(Connection conn, int paymentId, PaymentStatus status, String referenceCode, LocalDateTime paidAt);
}
