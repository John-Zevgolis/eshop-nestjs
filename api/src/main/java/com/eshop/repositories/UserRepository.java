package com.eshop.repositories;

import com.eshop.models.User;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;
import javax.sql.DataSource;
import org.jdbi.v3.core.Jdbi;

public class UserRepository {
    private final Jdbi jdbi;

    public UserRepository(DataSource dataSource) {
        this.jdbi = Jdbi.create(dataSource);
    }

    private User mapUser(ResultSet rs) throws SQLException {
        return new User(
            rs.getInt("id"),
            rs.getString("username"),
            rs.getString("email"),
            rs.getString("password")
        );
    }

    public Optional<User> findByEmail(String email) {
        return jdbi.withHandle(handle ->
            handle.createQuery("SELECT id, username, email, password FROM users WHERE email = :email")
                .bind("email", email)
                .map((rs, ctx) -> mapUser(rs))
                .findFirst()
        );
    }

    public int create(String username, String email, String passwordHash) {
        return jdbi.withHandle(handle ->
            handle.createUpdate("INSERT INTO users (username, email, password) VALUES (:username, :email, :password)")
                .bind("username", username)
                .bind("email", email)
                .bind("password", passwordHash)
                .executeAndReturnGeneratedKeys("id")
                .map((rs, ctx) -> rs.getInt(1))
                .one()
        );
    }
}