package com.example.bikeshop.repository;

import com.example.bikeshop.model.Customer;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class JdbcCustomerRepository implements CustomerRepository {

    private static final RowMapper<Customer> CUSTOMER_MAPPER = (rs, rowNum) -> {
        Customer customer = new Customer();
        customer.setId(rs.getLong("id"));
        customer.setName(rs.getString("name"));
        customer.setEmail(rs.getString("email"));
        return customer;
    };

    private final JdbcTemplate jdbcTemplate;
    private final SimpleJdbcInsert insert;

    public JdbcCustomerRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        this.insert = new SimpleJdbcInsert(jdbcTemplate)
                .withTableName("customers")
                .usingGeneratedKeyColumns("id");
    }

    @Override
    public List<Customer> findAll() {
        return jdbcTemplate.query("SELECT id, name, email FROM customers ORDER BY name", CUSTOMER_MAPPER);
    }

    @Override
    public Optional<Customer> findById(long id) {
        return jdbcTemplate.query("SELECT id, name, email FROM customers WHERE id = ?", CUSTOMER_MAPPER, id)
                .stream().findFirst();
    }

    @Override
    public Optional<Customer> findByEmail(String email) {
        return jdbcTemplate.query("SELECT id, name, email FROM customers WHERE email = ?", CUSTOMER_MAPPER, email)
                .stream().findFirst();
    }

    @Override
    public Customer save(Customer customer) {
        Number key = insert.executeAndReturnKey(Map.of(
                "name", customer.getName(),
                "email", customer.getEmail()));
        customer.setId(key.longValue());
        return customer;
    }
}
