package com.fahrul.spring.polos.tanpakeju.repository;


import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import com.fahrul.spring.polos.tanpakeju.model.CustomerOrder;
import com.fahrul.spring.polos.tanpakeju.model.OrderItem;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

@Repository
public class OrderRepository {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<CustomerOrder> orderRowMapper = (rs, rowNum) -> new CustomerOrder(
            rs.getLong("id"),
            rs.getLong("customer_id"),
            rs.getString("customer_name"),
            rs.getString("status"),
            rs.getString("notes"),
            rs.getBigDecimal("total_amount"),
            rs.getTimestamp("created_at").toLocalDateTime(),
            List.of()
    );

    private final RowMapper<OrderItem> itemRowMapper = (rs, rowNum) -> new OrderItem(
            rs.getLong("id"),
            rs.getLong("order_id"),
            rs.getLong("product_id"),
            rs.getString("product_name"),
            rs.getInt("quantity"),
            rs.getBigDecimal("unit_price"),
            rs.getBigDecimal("sub_total")
    );

    public OrderRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<CustomerOrder> findAll() {
        String sql = """
                SELECT o.id, o.customer_id, c.name AS customer_name, o.status, o.notes, o.total_amount, o.created_at
                FROM orders o
                JOIN customers c ON c.id = o.customer_id
                ORDER BY o.id ASC
                """;
        return jdbcTemplate.query(sql, orderRowMapper)
                .stream()
                .map(order -> new CustomerOrder(
                        order.id(),
                        order.customerId(),
                        order.customerName(),
                        order.status(),
                        order.notes(),
                        order.totalAmount(),
                        order.createdAt(),
                        findItemsByOrderId(order.id())
                ))
                .toList();
    }

    public Long insertOrder(Long customerId, BigDecimal totalAmount, String status, String notes) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement statement = connection.prepareStatement(
                    "INSERT INTO orders(customer_id, total_amount, status, notes) VALUES (?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS
            );
            statement.setLong(1, customerId);
            statement.setBigDecimal(2, totalAmount);
            statement.setString(3, status);
            statement.setString(4, notes);
            return statement;
        }, keyHolder);
        return keyHolder.getKey().longValue();
    }

    public void insertOrderItem(Long orderId, Long productId, Integer quantity, BigDecimal unitPrice, BigDecimal subTotal) {
        jdbcTemplate.update(
                "INSERT INTO order_items(order_id, product_id, quantity, unit_price, sub_total) VALUES (?, ?, ?, ?, ?)",
                orderId, productId, quantity, unitPrice, subTotal
        );
    }

    public CustomerOrder findById(Long orderId) {
        String sql = """
                SELECT o.id, o.customer_id, c.name AS customer_name, o.status, o.notes, o.total_amount, o.created_at
                FROM orders o
                JOIN customers c ON c.id = o.customer_id
                WHERE o.id = ?
                """;
        CustomerOrder order = jdbcTemplate.queryForObject(sql, orderRowMapper, orderId);
        return new CustomerOrder(
                order.id(),
                order.customerId(),
                order.customerName(),
                order.status(),
                order.notes(),
                order.totalAmount(),
                order.createdAt(),
                findItemsByOrderId(order.id())
        );
    }

    private List<OrderItem> findItemsByOrderId(Long orderId) {
        String sql = """
                SELECT oi.id, oi.order_id, oi.product_id, p.name AS product_name, oi.quantity, oi.unit_price, oi.sub_total
                FROM order_items oi
                JOIN products p ON p.id = oi.product_id
                WHERE oi.order_id = ?
                ORDER BY oi.id ASC
                """;
        return jdbcTemplate.query(sql, itemRowMapper, orderId);
    }
}
