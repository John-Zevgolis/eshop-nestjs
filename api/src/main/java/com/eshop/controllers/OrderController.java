package com.eshop.controllers;

import com.eshop.repositories.OrderRepository;
import com.eshop.security.JwtService;
import io.javalin.http.Context;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import org.jdbi.v3.core.JdbiException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class OrderController {
    private static final Logger log = LoggerFactory.getLogger(OrderController.class);
    private static final Pattern EXPIRY_PATTERN = Pattern.compile("^(0[1-9]|1[0-2])/\\d{2}$");
    private static final Pattern CVV_PATTERN = Pattern.compile("^\\d{3}$");

    private final OrderRepository orderRepository;

    public OrderController(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public static class CreateOrderRequest {
        public Integer userId;
        public String cardName;
        public String cardNumber;
        public String cardExpiry;
        public String cardCvv;
        public List<OrderRepository.OrderItemInput> items;
    }

    public void create(Context ctx) {
        JwtService.JwtUser authUser = ctx.attribute("authUser");
        if (authUser == null || authUser.userId() <= 0) {
            ctx.status(401).json(Map.of(
                "status", "error",
                "message", "Unauthorized access."
            ));
            return;
        }

        int authenticatedUserId = (int) authUser.userId();

        CreateOrderRequest body = ctx.bodyAsClass(CreateOrderRequest.class);

        if (body.items == null || body.items.isEmpty()) {
            ctx.status(400).json(Map.of(
                "status", "error",
                "message", "Your cart is empty."
            ));
            return;
        }

        String cardName = body.cardName != null ? body.cardName.trim() : "";
        String cardExpiry = body.cardExpiry != null ? body.cardExpiry.trim() : "";
        String cardCvv = body.cardCvv != null ? body.cardCvv.trim() : "";

        if (cardName.isEmpty()) {
            ctx.status(400).json(Map.of(
                "status", "error",
                "message", "Please enter the cardholder name."
            ));
            return;
        }

        if (!EXPIRY_PATTERN.matcher(cardExpiry).matches()) {
            ctx.status(400).json(Map.of(
                "status", "error",
                "message", "Expiration date must be in MM/YY format (e.g. 12/28)."
            ));
            return;
        }

        if (!CVV_PATTERN.matcher(cardCvv).matches()) {
            ctx.status(400).json(Map.of(
                "status", "error",
                "message", "CVV must be exactly 3 digits."
            ));
            return;
        }

        try {
            int orderId = orderRepository.createOrder(authenticatedUserId, cardName, body.items);
            ctx.status(201).json(Map.of(
                "status", "success",
                "orderId", orderId,
                "message", "Your order has been placed successfully! Redirecting...",
                "redirect", "/"
            ));
        } catch (IllegalArgumentException e) {
            ctx.status(400).json(Map.of(
                "status", "error",
                "message", e.getMessage()
            ));
        } catch (JdbiException e) {
            log.error("Database error while creating order for userId={}", authenticatedUserId, e);
            ctx.status(500).json(Map.of(
                "status", "error",
                "message", "Database error while creating order."
            ));
        }
    }
}