package com.eshop.controllers;

import com.eshop.models.Product;
import io.javalin.http.Context;
import io.javalin.http.HttpStatus;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ProductController {

    private final DataSource dataSource;

    public ProductController(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public void getAll(Context ctx) {
        String sql = """
                SELECT id, title, description, price, image, category_id
                FROM products
                ORDER BY id ASC
                """;

        List<Product> products = new ArrayList<>();

        try (Connection conn = dataSource.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                int rawCategoryId = rs.getInt("category_id");
                Integer categoryId = rs.wasNull() ? null : rawCategoryId;

                products.add(new Product(
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("description"),
                        rs.getBigDecimal("price"),
                        rs.getString("image"),
                        categoryId
                ));
            }

            ctx.json(products);
        } catch (Exception e) {
            ctx.status(HttpStatus.INTERNAL_SERVER_ERROR).json(Map.of(
                    "error", "Failed to fetch products",
                    "message", e.getMessage()
            ));
        }
    }
}