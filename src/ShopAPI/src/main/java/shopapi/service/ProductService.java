
package shopapi.service;

import org.springframework.stereotype.Service;
import shopapi.repository.ProductRepository;
import shopapi.model.Product;

import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

import shopapi.dto.CreateProductRequest;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<Product> getAllProducts() throws SQLException {
        return productRepository.findAll();
    }

    public Product getProductById(UUID id) throws SQLException {
        return productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    public Product createProduct(CreateProductRequest request)
            throws SQLException {
        return productRepository.create(request);
    }

    public static class ProductNotFoundException extends RuntimeException {
        public ProductNotFoundException(UUID id) {
            super("Товар не найден: " + id);
        }
    }

    public Product updateProduct(UUID id, CreateProductRequest request) throws SQLException {
        return productRepository.update(id, request)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }


    public void deleteProduct(UUID id) throws SQLException {
        boolean deleted = productRepository.deleteById(id);

        if (!deleted) {
            throw new ProductNotFoundException(id);
        }
    }


    public Product decreaseStock(UUID id, int quantity) throws SQLException {
        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Количество для уменьшения должно быть больше нуля"
            );
        }

        Product currentProduct = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));

        if (currentProduct.getAvailableStock() < quantity) {
            throw new IllegalArgumentException(
                    "Недостаточно товара на складе. Доступно: "
                            + currentProduct.getAvailableStock()
            );
        }

        return productRepository.decreaseStock(id, quantity)
                .orElseThrow(() -> new IllegalStateException(
                        "Не удалось уменьшить количество товара"
                ));
    }


}
