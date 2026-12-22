package com.ivanfranchin.productapi.product;

import static org.apache.commons.lang3.RandomStringUtils.secure;

import com.ivanfranchin.productapi.product.exception.ProductNotFoundException;
import com.ivanfranchin.productapi.product.model.Product;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Slf4j
@RequiredArgsConstructor
@Service
public class ProductService {

  private final ProductRepository productRepository;

  public Page<Product> listProductsByPage(Pageable pageable) {
    log.info(
        "Listing products, page={}, size={}, sort={}",
        pageable.getPageNumber(),
        pageable.getPageSize(),
        pageable.getSort());
    return productRepository.findAll(pageable);
  }

  public Product validateAndGetProductById(String id) {
    return productRepository
        .findById(id)
        .orElseThrow(() -> {
          log.info("Product '{}' not found", id);
          return new ProductNotFoundException(id);
        });
  }

  public Product createProduct(Product product) {
    product.setReference(
        "SBES@%s-%s".formatted(secure().nextAlphanumeric(4), secure().nextNumeric(5)));
    log.info(
        "Creating product '{}' with reference '{}'", product.getName(), product.getReference());
    return productRepository.save(product);
  }

  public Product updateProduct(Product product) {
    log.info("Updating product '{}' with reference '{}'", product.getId(), product.getReference());
    return productRepository.save(product);
  }

  public void deleteProduct(Product product) {
    log.info("Deleting product '{}' with reference '{}'", product.getId(), product.getReference());
    productRepository.delete(product);
  }

  public Page<Product> search(String text, Pageable pageable) {
    log.info(
        "Searching products with text '{}', page={}, size={}, sort={}",
        text,
        pageable.getPageNumber(),
        pageable.getPageSize(),
        pageable.getSort());
    return productRepository.findByReferenceOrNameOrDescription(text, text, text, pageable);
  }
}
