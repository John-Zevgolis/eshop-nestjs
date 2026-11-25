package com.eshop.repositories;

import com.eshop.models.Category;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import javax.sql.DataSource;
import org.jdbi.v3.core.Jdbi;

public class CategoryRepository {
    private final Jdbi jdbi;

    public CategoryRepository(DataSource dataSource) {
        this.jdbi = Jdbi.create(dataSource);
    }

    private Category mapCategory(ResultSet rs) throws SQLException {
        return new Category(
            rs.getInt("id"),
            rs.getString("name")
        );
    }

    public List<Category> findAll() {
        return jdbi.withHandle(handle ->
            handle.createQuery("SELECT id, name FROM categories ORDER BY id ASC")
                .map((rs, ctx) -> mapCategory(rs))
                .list()
        );
    }

    public Optional<Category> findById(int id) {
        return jdbi.withHandle(handle ->
            handle.createQuery("SELECT id, name FROM categories WHERE id = :id")
                .bind("id", id)
                .map((rs, ctx) -> mapCategory(rs))
                .findFirst()
        );
    }
}