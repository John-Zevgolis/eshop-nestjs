package com.eshop.repositories;

import com.zaxxer.hikari.HikariDataSource;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class OrderRepository {
    public static class OrderItemInput {
        public int productId;
        public int quantity;
    }

    private static class ResolvedItem {
        final int productId;
        final int quantity;
        final BigDecimal unitPrice;

        ResolvedItem(int productId, int quantity, BigDecimal unitPrice) {
            this.productId = productId;
            this.quantity = quantity;
            this.unitPrice = unitPrice;
        }
    }

    private static final BigDecimal SHIPPING_FEE = new BigDecimal("5.00");

    private final HikariDataSource dataSource;

    public OrderRepository(HikariDataSource dataSource) {
        this.dataSource = dataSource;
    }

    public int createOrder(int userId, String cardHolder, List<OrderItemInput> items) throws SQLException {
        String selectPriceSql = "SELECT price FROM products WHERE id = ?";
        String insertOrderSql = "INSERT INTO orders (user_id, card_holder, total_amount, created_at) VALUES (?, ?, ?, NOW())";
        String insertItemSql = "INSERT INTO order_items (order_id, product_id, quantity, unit_price) VALUES (?, ?, ?, ?)";

        try (Connection conn = dataSource.getConnection()) {
            conn.setAutoCommit(false);
            try {
                BigDecimal subtotal = BigDecimal.ZERO;
                List<ResolvedItem> resolvedItems = new ArrayList<>();

                try (PreparedStatement priceStmt = conn.prepareStatement(selectPriceSql)) {
                    for (OrderItemInput item : items) {
                        if (item.quantity <= 0) {
                            continue;
                        }
                        priceStmt.setInt(1, item.productId);
                        try (ResultSet rs = priceStmt.executeQuery()) {
                            if (rs.next()) {
                                BigDecimal unitPrice = rs.getBigDecimal("price");
                                BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(item.quantity));
                                subtotal = subtotal.add(lineTotal);
                                resolvedItems.add(new ResolvedItem(item.productId, item.quantity, unitPrice));
                            }
                        }
                    }
                }

                if (resolvedItems.isEmpty()) {
                    throw new SQLException("No valid products found in order.");
                }

                BigDecimal totalAmount = subtotal.add(SHIPPING_FEE);
                int orderId;

                try (PreparedStatement orderStmt = conn.prepareStatement(insertOrderSql, Statement.RETURN_GENERATED_KEYS)) {
                    orderStmt.setInt(1, userId);
                    orderStmt.setString(2, cardHolder);
                    orderStmt.setBigDecimal(3, totalAmount);
                    orderStmt.executeUpdate();

                    try (ResultSet keys = orderStmt.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("Failed to retrieve generated order ID.");
                        }
                        orderId = keys.getInt(1);
                    }
                }

                try (PreparedStatement itemStmt = conn.prepareStatement(insertItemSql)) {
                    for (ResolvedItem r : resolvedItems) {
                        itemStmt.setInt(1, orderId);
                        itemStmt.setInt(2, r.productId);
                        itemStmt.setInt(3, r.quantity);
                        itemStmt.setBigDecimal(4, r.unitPrice);
                        itemStmt.addBatch();
                    }
                    itemStmt.executeBatch();
                }

                conn.commit();
                return orderId;
            } catch (Exception e) {
                conn.rollback();
                if (e instanceof SQLException sqlEx) {
                    throw sqlEx;
                }
                throw new SQLException("Order creation failed.", e);
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }
}