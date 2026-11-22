package com.eshop.repositories;

import com.eshop.models.Product;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javax.sql.DataSource;

public class ProductRepository {
    private static final String BASE_SELECT = """
        SELECT p.id, p.title, p.description, p.price, p.image, p.category_id, c.name AS category_name
        FROM products p
        JOIN categories c ON p.category_id = c.id
        """;

    private final DataSource dataSource;

    public ProductRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    private Product mapRow(ResultSet rs) throws SQLException {
        int rawCatId = rs.getInt("category_id");
        Integer categoryId = rs.wasNull() ? null : rawCatId;

        return new Product(
            rs.getInt("id"),
            rs.getString("title"),
            rs.getString("description"),
            rs.getBigDecimal("price"),
            rs.getString("image"),
            categoryId,
            rs.getString("category_name")
        );
    }

    public List<Product> findAll() throws SQLException {
        String sql = BASE_SELECT + " ORDER BY p.id ASC";
        List<Product> products = new ArrayList<>();

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                products.add(mapRow(rs));
            }
        }

        return products;
    }

    public Optional<Product> findById(int id) throws SQLException {
        String sql = BASE_SELECT + " WHERE p.id = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        }

        return Optional.empty();
    }

    public List<Product> findByCategoryId(int categoryId) throws SQLException {
        String sql = BASE_SELECT + " WHERE p.category_id = ? ORDER BY p.id ASC";
        List<Product> products = new ArrayList<>();

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, categoryId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    products.add(mapRow(rs));
                }
            }
        }

        return products;
    }
}