package com.example.bikeshop.repository;

import com.example.bikeshop.model.Bike;
import com.example.bikeshop.model.Customer;
import com.example.bikeshop.model.Rental;
import com.example.bikeshop.model.RentalStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class JdbcRentalRepository implements RentalRepository {

    private static final String BASE_SQL =
            "SELECT r.id, r.hours, r.status, r.created_at, c.id AS customer_id, c.name, c.email "
                    + "FROM rentals r JOIN customers c ON c.id = r.customer_id";

    private static final RowMapper<Rental> RENTAL_MAPPER = (rs, rowNum) -> {
        Customer customer = new Customer();
        customer.setId(rs.getLong("customer_id"));
        customer.setName(rs.getString("name"));
        customer.setEmail(rs.getString("email"));

        Rental rental = new Rental();
        rental.setId(rs.getLong("id"));
        rental.setHours(rs.getInt("hours"));
        rental.setStatus(RentalStatus.valueOf(rs.getString("status")));
        rental.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        rental.setCustomer(customer);
        return rental;
    };

    private final JdbcTemplate jdbcTemplate;
    private final SimpleJdbcInsert insert;

    public JdbcRentalRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        this.insert = new SimpleJdbcInsert(jdbcTemplate)
                .withTableName("rentals")
                .usingGeneratedKeyColumns("id");
    }

    @Override
    public List<Rental> findAll() {
        return query(" ORDER BY r.created_at DESC, r.id DESC");
    }

    @Override
    public Optional<Rental> findById(long id) {
        return query(" WHERE r.id = ?", id).stream().findFirst();
    }

    @Override
    public List<Rental> findByCustomerId(long customerId) {
        return query(" WHERE c.id = ? ORDER BY r.created_at DESC, r.id DESC", customerId);
    }

    @Override
    public List<Rental> findByCustomerEmail(String email) {
        return query(" WHERE c.email = ? ORDER BY r.created_at DESC, r.id DESC", email);
    }

    @Override
    public Rental save(Rental rental) {
        Number key = insert.executeAndReturnKey(Map.of(
                "customer_id", rental.getCustomer().getId(),
                "hours", rental.getHours(),
                "status", rental.getStatus().name(),
                "created_at", Timestamp.valueOf(rental.getCreatedAt())));
        rental.setId(key.longValue());
        for (Bike bike : rental.getBikes()) {
            jdbcTemplate.update("INSERT INTO rental_items (rental_id, bike_id) VALUES (?, ?)",
                    rental.getId(), bike.getId());
        }
        return rental;
    }

    @Override
    public boolean updateStatus(long id, RentalStatus status) {
        return jdbcTemplate.update("UPDATE rentals SET status = ? WHERE id = ?", status.name(), id) > 0;
    }

    private List<Rental> query(String suffix, Object... args) {
        List<Rental> rentals = jdbcTemplate.query(BASE_SQL + suffix, RENTAL_MAPPER, args);
        for (Rental rental : rentals) {
            rental.setBikes(loadBikes(rental.getId()));
        }
        return rentals;
    }

    private List<Bike> loadBikes(long rentalId) {
        return jdbcTemplate.query(
                "SELECT b.id, b.brand, b.bike_type, b.price, b.gears, b.quantity, b.hourly_rate "
                        + "FROM bikes b JOIN rental_items ri ON ri.bike_id = b.id "
                        + "WHERE ri.rental_id = ? ORDER BY b.brand, b.id",
                JdbcBikeRepository.BIKE_MAPPER, rentalId);
    }
}
