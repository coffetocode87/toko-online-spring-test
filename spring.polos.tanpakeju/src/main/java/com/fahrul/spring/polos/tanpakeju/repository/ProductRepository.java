package com.fahrul.spring.polos.tanpakeju.repository;

 import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import com.fahrul.spring.polos.tanpakeju.dto.ProductRequest;
import com.fahrul.spring.polos.tanpakeju.model.Product;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

@Repository
public class ProductRepository {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Product> rowMapper = (rs, rowNum) -> new Product(
            rs.getLong("id"),
            rs.getLong("category_id"),
            rs.getString("category_name"),
            rs.getString("name"),
            rs.getString("description"),
            rs.getBigDecimal("price"),
            rs.getInt("stock"),
            rs.getTimestamp("created_at").toLocalDateTime(),
            rs.getTimestamp("updated_at").toLocalDateTime()
    );

    private final String baseQuery = """
            SELECT p.id, p.category_id, c.name AS category_name, p.name, p.description, p.price, p.stock, p.created_at, p.updated_at
            FROM products p
            JOIN categories c ON c.id = p.category_id
            """;

    public ProductRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Product> findAll() {
        return jdbcTemplate.query(baseQuery + " ORDER BY p.id ASC", rowMapper);
    }

    public Optional<Product> findById(Long id) {
        List<Product> result = jdbcTemplate.query(baseQuery + " WHERE p.id = ?", rowMapper, id);
        return result.stream().findFirst();
    }

    public List<Product> findByCategoryId(Long categoryId) {
        return jdbcTemplate.query(baseQuery + " WHERE p.category_id = ? ORDER BY p.name ASC", rowMapper, categoryId);
    }

    public boolean existsByCategoryId(Long categoryId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM products WHERE category_id = ?",
                Integer.class,
                categoryId
        );
        return count != null && count > 0;
    }

    public Product save(ProductRequest request) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement statement = connection.prepareStatement(
                    "INSERT INTO products(category_id, name, description, price, stock) VALUES (?, ?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS
            );
            statement.setLong(1, request.categoryId());
            statement.setString(2, request.name());
            statement.setString(3, request.description());
            statement.setBigDecimal(4, request.price());
            statement.setInt(5, request.stock());
            return statement;
        }, keyHolder);
        return findById(keyHolder.getKey().longValue()).orElseThrow();
    }

    public Product update(Long id, ProductRequest request) {
        jdbcTemplate.update(
                "UPDATE products SET category_id = ?, name = ?, description = ?, price = ?, stock = ? WHERE id = ?",
                request.categoryId(), request.name(), request.description(), request.price(), request.stock(), id
        );
        return findById(id).orElseThrow();
    }

    public void updateStock(Long id, Integer stock) {
        jdbcTemplate.update("UPDATE products SET stock = ? WHERE id = ?", stock, id);
    }

    public void delete(Long id) {
        jdbcTemplate.update("DELETE FROM products WHERE id = ?", id);
    }
}
