package shopapi.repository;

import shopapi.dto.CreateProductRequest;
import shopapi.model.Product;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProductRepository {

    List<Product> findAll() throws SQLException;

    Optional<Product> findById(UUID id) throws SQLException;

    Product create(CreateProductRequest request) throws SQLException;

    Optional<Product> update(UUID id, CreateProductRequest request)
            throws SQLException;

    boolean deleteById(UUID id) throws SQLException;

    Optional<Product> decreaseStock(UUID id, int quantity)
            throws SQLException;
}