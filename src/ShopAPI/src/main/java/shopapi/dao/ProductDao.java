
package shopapi.dao;

import org.springframework.stereotype.Repository;
import shopapi.model.Product;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.time.OffsetDateTime;

import shopapi.repository.ProductRepository;

import shopapi.dto.CreateProductRequest;

@Repository
public class ProductDao implements ProductRepository {
    private final DataSource dataSource;

    public ProductDao(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public List<Product> findAll() throws SQLException {
        String sql = """
                SELECT id, name, category_id, price, available_stock,
                       last_update_date, supplier_id, image_id
                FROM product
                WHERE available_stock > 0
                ORDER BY name, id
                """;

        List<Product> products = new ArrayList<>();

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                products.add(mapProduct(resultSet));
            }
        }

        return products;
    }

    public Optional<Product> findById(UUID id) throws SQLException {
        String sql = """
                SELECT id, name, category_id, price, available_stock,
                       last_update_date, supplier_id, image_id
                FROM product
                WHERE id = ?
                """;

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setObject(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapProduct(resultSet));
                }
            }
        }

        return Optional.empty();
    }

    private Product mapProduct(ResultSet resultSet) throws SQLException {
        UUID imageId = resultSet.getObject("image_id", UUID.class);

        return new Product(
                resultSet.getObject("id", UUID.class),
                resultSet.getString("name"),
                resultSet.getObject("category_id", UUID.class),
                resultSet.getBigDecimal("price"),
                resultSet.getInt("available_stock"),
                resultSet.getObject("last_update_date", OffsetDateTime.class),
                resultSet.getObject("supplier_id", UUID.class),
                imageId
        );
    }


    public Product create(CreateProductRequest request) throws SQLException {
        String sql = """
            INSERT INTO product (
                name,
                category_id,
                price,
                available_stock,
                supplier_id,
                image_id
            )
            VALUES (?, ?, ?, ?, ?, ?)
            RETURNING id, name, category_id, price, available_stock,
                      last_update_date, supplier_id, image_id
            """;

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, request.name());
            statement.setObject(2, request.categoryId());
            statement.setBigDecimal(3, request.price());
            statement.setObject(4, request.availableStock());
            statement.setObject(5, request.supplierId());
            statement.setObject(6, request.imageId());

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapProduct(resultSet);
                }
            }
        }

        throw new SQLException("Не удалось создать товар");
    }


    public Optional<Product> update(UUID id, CreateProductRequest request) throws SQLException {
        String sql = """
            UPDATE product
            SET name = ?,
                category_id = ?,
                price = ?,
                available_stock = ?,
                supplier_id = ?,
                image_id = ?,
                last_update_date = now()
            WHERE id = ?
            RETURNING id, name, category_id, price, available_stock,
                      last_update_date, supplier_id, image_id
            """;

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, request.name());
            statement.setObject(2, request.categoryId());
            statement.setBigDecimal(3, request.price());
            statement.setObject(4, request.availableStock());
            statement.setObject(5, request.supplierId());
            statement.setObject(6, request.imageId());
            statement.setObject(7, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapProduct(resultSet));
                }
            }
        }

        return Optional.empty();
    }


    public boolean deleteById(UUID id) throws SQLException {
        String sql = "DELETE FROM product WHERE id = ?";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setObject(1, id);

            int rowsDeleted = statement.executeUpdate();
            return rowsDeleted > 0;
        }
    }


    public Optional<Product> decreaseStock(UUID id, int quantity) throws SQLException {
        String sql = """
            UPDATE product
            SET available_stock = available_stock - ?,
                last_update_date = now()
            WHERE id = ?
              AND ? > 0
              AND available_stock >= ?
            RETURNING id, name, category_id, price, available_stock,
                      last_update_date, supplier_id, image_id
            """;

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, quantity);
            statement.setObject(2, id);
            statement.setInt(3, quantity);
            statement.setInt(4, quantity);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapProduct(resultSet));
                }
            }
        }

        return Optional.empty();
    }
}
