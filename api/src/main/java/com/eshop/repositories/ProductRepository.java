package com.eshop.repositories;

import com.eshop.models.Product;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import javax.sql.DataSource;
import org.jdbi.v3.core.Jdbi;

public class ProductRepository {
    private static final String BASE_SELECT = """
        SELECT p.id, p.title, p.description, p.price, p.image, p.category_id, c.name AS category_name
        FROM products p
        JOIN categories c ON p.category_id = c.id
        """;

    private final Jdbi jdbi;

    public ProductRepository(DataSource dataSource) {
        this.jdbi = Jdbi.create(dataSource);
    }

    private Product mapProduct(ResultSet rs) throws SQLException {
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

    public List<Product> findAll() {
        return jdbi.withHandle(handle ->
            handle.createQuery(BASE_SELECT + " ORDER BY p.id ASC")
                .map((rs, ctx) -> mapProduct(rs))
                .list()
        );
    }

    public Optional<Product> findById(int id) {
        return jdbi.withHandle(handle ->
            handle.createQuery(BASE_SELECT + " WHERE p.id = :id")
                .bind("id", id)
                .map((rs, ctx) -> mapProduct(rs))
                .findFirst()
        );
    }

    public List<Product> findByCategoryId(int categoryId) {
        return jdbi.withHandle(handle ->
            handle.createQuery(BASE_SELECT + " WHERE p.category_id = :categoryId ORDER BY p.id ASC")
                .bind("categoryId", categoryId)
                .map((rs, ctx) -> mapProduct(rs))
                .list()
        );
    }
}