package com.eshop.controllers;

import com.eshop.repositories.ProductRepository;
import io.javalin.http.Context;
import java.util.Map;
import org.jdbi.v3.core.JdbiException;

public class ProductController {
    private final ProductRepository productRepository;

    public ProductController(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public void getAll(Context ctx) {
        String categoryParam = ctx.queryParam("category_id");

        try {
            if (categoryParam != null && !categoryParam.isBlank()) {
                int categoryId;
                try {
                    categoryId = Integer.parseInt(categoryParam);
                } catch (NumberFormatException e) {
                    ctx.status(400).json(Map.of("error", "Invalid category_id"));
                    return;
                }
                ctx.json(productRepository.findByCategoryId(categoryId));
                return;
            }

            ctx.json(productRepository.findAll());
        } catch (JdbiException e) {
            e.printStackTrace();
            ctx.status(500).json(Map.of("error", "Database error while fetching products"));
        }
    }

    public void getById(Context ctx) {
        int id;
        try {
            id = Integer.parseInt(ctx.pathParam("id"));
        } catch (NumberFormatException e) {
            ctx.status(400).json(Map.of("error", "Invalid product id"));
            return;
        }

        try {
            productRepository.findById(id)
                .ifPresentOrElse(
                    ctx::json,
                    () -> ctx.status(404).json(Map.of("error", "Product not found"))
                );
        } catch (JdbiException e) {
            e.printStackTrace();
            ctx.status(500).json(Map.of("error", "Database error while fetching product"));
        }
    }
}