package com.eshop.repositories;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javax.sql.DataSource;
import org.jdbi.v3.core.Jdbi;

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

    private final Jdbi jdbi;

    public OrderRepository(DataSource dataSource) {
        this.jdbi = Jdbi.create(dataSource);
    }

    public int createOrder(int userId, String cardHolder, List<OrderItemInput> items) {
        String selectPriceSql = "SELECT price FROM products WHERE id = :productId";
        String insertOrderSql = "INSERT INTO orders (user_id, card_holder, total_amount, created_at) VALUES (:userId, :cardHolder, :totalAmount, NOW())";
        String insertItemSql = "INSERT INTO order_items (order_id, product_id, quantity, unit_price) VALUES (:orderId, :productId, :quantity, :unitPrice)";

        return jdbi.inTransaction(handle -> {
            BigDecimal subtotal = BigDecimal.ZERO;
            List<ResolvedItem> resolvedItems = new ArrayList<>();

            if (items != null) {
                for (OrderItemInput item : items) {
                    if (item.quantity <= 0) {
                        continue;
                    }
                    Optional<BigDecimal> priceOpt = handle.createQuery(selectPriceSql)
                        .bind("productId", item.productId)
                        .map((rs, ctx) -> rs.getBigDecimal("price"))
                        .findFirst();

                    if (priceOpt.isPresent()) {
                        BigDecimal unitPrice = priceOpt.get();
                        BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(item.quantity));
                        subtotal = subtotal.add(lineTotal);
                        resolvedItems.add(new ResolvedItem(item.productId, item.quantity, unitPrice));
                    }
                }
            }

            if (resolvedItems.isEmpty()) {
                throw new IllegalArgumentException("No valid products found in order.");
            }

            BigDecimal totalAmount = subtotal.add(SHIPPING_FEE);

            int orderId = handle.createUpdate(insertOrderSql)
                .bind("userId", userId)
                .bind("cardHolder", cardHolder)
                .bind("totalAmount", totalAmount)
                .executeAndReturnGeneratedKeys("id")
                .map((rs, ctx) -> rs.getInt(1))
                .one();

            var batch = handle.prepareBatch(insertItemSql);
            for (ResolvedItem r : resolvedItems) {
                batch.bind("orderId", orderId)
                     .bind("productId", r.productId)
                     .bind("quantity", r.quantity)
                     .bind("unitPrice", r.unitPrice)
                     .add();
            }
            batch.execute();

            return orderId;
        });
    }
}