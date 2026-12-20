package com.example.bikeshop.repository;

import com.example.bikeshop.model.Bike;
import com.example.bikeshop.model.BikeType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class JdbcBikeRepository implements BikeRepository {

    static final RowMapper<Bike> BIKE_MAPPER = (rs, rowNum) -> {
        Bike bike = new Bike();
        bike.setId(rs.getLong("id"));
        bike.setBrand(rs.getString("brand"));
        bike.setBikeType(BikeType.valueOf(rs.getString("bike_type")));
        bike.setPrice(rs.getDouble("price"));
        bike.setGears(rs.getInt("gears"));
        bike.setQuantity(rs.getInt("quantity"));
        bike.setHourlyRate(rs.getDouble("hourly_rate"));
        return bike;
    };

    private static final String SELECT =
            "SELECT id, brand, bike_type, price, gears, quantity, hourly_rate FROM bikes";

    private final JdbcTemplate jdbcTemplate;
    private final SimpleJdbcInsert insert;

    public JdbcBikeRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        this.insert = new SimpleJdbcInsert(jdbcTemplate)
                .withTableName("bikes")
                .usingGeneratedKeyColumns("id");
    }

    @Override
    public List<Bike> findAll() {
        return jdbcTemplate.query(SELECT + " ORDER BY brand, id", BIKE_MAPPER);
    }

    @Override
    public List<Bike> findByType(BikeType type) {
        return jdbcTemplate.query(SELECT + " WHERE bike_type = ? ORDER BY brand, id", BIKE_MAPPER, type.name());
    }

    @Override
    public Optional<Bike> findById(long id) {
        return jdbcTemplate.query(SELECT + " WHERE id = ?", BIKE_MAPPER, id).stream().findFirst();
    }

    @Override
    public Bike save(Bike bike) {
        Number key = insert.executeAndReturnKey(Map.of(
                "brand", bike.getBrand(),
                "bike_type", bike.getBikeType().name(),
                "price", bike.getPrice(),
                "gears", bike.getGears(),
                "quantity", bike.getQuantity(),
                "hourly_rate", bike.getHourlyRate()));
        bike.setId(key.longValue());
        return bike;
    }

    @Override
    public boolean update(Bike bike) {
        return jdbcTemplate.update(
                "UPDATE bikes SET brand = ?, bike_type = ?, price = ?, gears = ?, quantity = ?, hourly_rate = ? WHERE id = ?",
                bike.getBrand(), bike.getBikeType().name(), bike.getPrice(), bike.getGears(),
                bike.getQuantity(), bike.getHourlyRate(), bike.getId()) > 0;
    }

    @Override
    public boolean deleteById(long id) {
        return jdbcTemplate.update("DELETE FROM bikes WHERE id = ?", id) > 0;
    }

    @Override
    public boolean decreaseStock(long id) {
        return jdbcTemplate.update(
                "UPDATE bikes SET quantity = quantity - 1 WHERE id = ? AND quantity > 0", id) == 1;
    }

    @Override
    public void increaseStock(long id) {
        jdbcTemplate.update("UPDATE bikes SET quantity = quantity + 1 WHERE id = ?", id);
    }
}
