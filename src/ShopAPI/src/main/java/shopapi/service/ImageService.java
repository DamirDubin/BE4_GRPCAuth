
package shopapi.service;

import org.springframework.stereotype.Service;
import shopapi.repository.ImageRepository;
import shopapi.repository.ProductRepository;
import shopapi.service.ProductService.ProductNotFoundException;

import java.sql.SQLException;
import java.util.UUID;

@Service
public class ImageService {

    private final ImageRepository imageRepository;
    private final ProductRepository productRepository;

    public ImageService(
            ImageRepository imageRepository,
            ProductRepository productRepository
    ) {
        this.imageRepository = imageRepository;
        this.productRepository = productRepository;
    }

    public UUID create(byte[] image, UUID productId) throws SQLException {
        if (image == null || image.length == 0) {
            throw new IllegalArgumentException(
                    "Изображение не должно быть пустым"
            );
        }

        if (productId == null) {
            throw new IllegalArgumentException(
                    "ID товара обязателен"
            );
        }

        return imageRepository.create(image, productId);}

    public byte[] findById(UUID id) throws SQLException {
        if (id == null) {
            throw new IllegalArgumentException("ID изображения обязателен");
        }

        return imageRepository.findById(id)
                .orElseThrow(() -> new ImageNotFoundException(
                        "Изображение с ID " + id + " не найдено"
                ));
    }

    public byte[] findByProductId(UUID productId) throws SQLException {
        if (productId == null) {
            throw new IllegalArgumentException("ID товара обязателен");
        }

        if (productRepository.findById(productId).isEmpty()) {
            throw new ProductNotFoundException(productId);
        }

        return imageRepository.findByProductId(productId)
                .orElseThrow(() -> new ImageNotFoundException(
                        "У товара с ID " + productId + " нет изображения"
                ));
    }

    public void update(UUID id, byte[] newImage) throws SQLException {
        if (id == null) {
            throw new IllegalArgumentException("ID изображения обязателен");
        }

        if (newImage == null || newImage.length == 0) {
            throw new IllegalArgumentException(
                    "Новое изображение не должно быть пустым"
            );
        }

        if (!imageRepository.update(id, newImage)) {
            throw new ImageNotFoundException(
                    "Изображение с ID " + id + " не найдено"
            );
        }
    }

    public void deleteById(UUID id) throws SQLException {
        if (id == null) {
            throw new IllegalArgumentException("ID изображения обязателен");
        }

        if (!imageRepository.deleteById(id)) {
            throw new ImageNotFoundException(
                    "Изображение с ID " + id + " не найдено"
            );
        }
    }

    public static class ImageNotFoundException extends RuntimeException {
        public ImageNotFoundException(String message) {
            super(message);
        }
    }

}
