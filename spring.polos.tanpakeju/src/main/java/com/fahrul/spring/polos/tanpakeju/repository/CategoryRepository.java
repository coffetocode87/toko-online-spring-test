package com.fahrul.spring.polos.tanpakeju.repository;


import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import com.fahrul.spring.polos.tanpakeju.dto.CategoryRequest;
import com.fahrul.spring.polos.tanpakeju.model.Category;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

@Repository
public class CategoryRepository {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Category> rowMapper = (rs, rowNum) -> new Category(
            rs.getLong("id"),
            rs.getString("name"),
            rs.getString("description"),
            rs.getTimestamp("created_at").toLocalDateTime(),
            rs.getTimestamp("updated_at").toLocalDateTime()
    );

    public CategoryRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Category> findAll() {
        return jdbcTemplate.query("SELECT * FROM categories ORDER BY id ASC", rowMapper);
    }

    public Optional<Category> findById(Long id) {
        List<Category> result = jdbcTemplate.query("SELECT * FROM categories WHERE id = ?", rowMapper, id);
        return result.stream().findFirst();
    }

    public boolean existsByName(String name) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM categories WHERE LOWER(name) = LOWER(?)",
                Integer.class,
                name
        );
        return count != null && count > 0;
    }

    public Category save(CategoryRequest request) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement statement = connection.prepareStatement(
                    "INSERT INTO categories(name, description) VALUES (?, ?)",
                    Statement.RETURN_GENERATED_KEYS
            );
            statement.setString(1, request.name());
            statement.setString(2, request.description());
            return statement;
        }, keyHolder);
        return findById(keyHolder.getKey().longValue()).orElseThrow();
    }

    public Category update(Long id, CategoryRequest request) {
        jdbcTemplate.update(
                "UPDATE categories SET name = ?, description = ? WHERE id = ?",
                request.name(), request.description(), id
        );
        return findById(id).orElseThrow();
    }

    public void delete(Long id) {
        jdbcTemplate.update("DELETE FROM categories WHERE id = ?", id);
    }
}
