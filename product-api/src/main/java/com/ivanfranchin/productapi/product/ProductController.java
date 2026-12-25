package com.ivanfranchin.productapi.product;

import com.ivanfranchin.productapi.product.dto.CreateProductRequest;
import com.ivanfranchin.productapi.product.dto.ProductResponse;
import com.ivanfranchin.productapi.product.dto.SearchRequest;
import com.ivanfranchin.productapi.product.dto.UpdateProductRequest;
import com.ivanfranchin.productapi.product.model.Product;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/products")
public class ProductController {

  private final ProductService productService;

  @Operation(summary = "Get Products")
  @GetMapping
  public Page<ProductResponse> getProducts(@ParameterObject Pageable pageable) {
    log.info(
        "Getting products, page={}, size={}, sort={}",
        pageable.getPageNumber(),
        pageable.getPageSize(),
        pageable.getSort());
    return productService.listProductsByPage(pageable).map(ProductResponse::from);
  }

  @Operation(summary = "Get Product")
  @GetMapping("/{id}")
  public ProductResponse getProduct(@PathVariable String id) {
    log.info("Getting product '{}'", id);
    return ProductResponse.from(productService.validateAndGetProductById(id));
  }

  @Operation(summary = "Create Product")
  @ResponseStatus(HttpStatus.CREATED)
  @PostMapping
  public ProductResponse createProduct(
      @Valid @RequestBody CreateProductRequest createProductRequest) {
    log.info("Creating product '{}'", createProductRequest.name());
    Product product = createProductRequest.toDomain();
    return ProductResponse.from(productService.createProduct(product));
  }

  @Operation(summary = "Update Product")
  @PutMapping("/{id}")
  public ProductResponse updateProduct(
      @PathVariable String id, @Valid @RequestBody UpdateProductRequest updateProductRequest) {
    log.info("Updating product '{}'", id);
    Product product = productService.validateAndGetProductById(id);
    updateProductRequest.update(product);
    return ProductResponse.from(productService.updateProduct(product));
  }

  @Operation(summary = "Delete Product")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  @DeleteMapping("/{id}")
  public void deleteProduct(@PathVariable String id) {
    log.info("Deleting product '{}'", id);
    Product product = productService.validateAndGetProductById(id);
    productService.deleteProduct(product);
  }

  @Operation(
      summary = "Search for Products",
      description =
          "This endpoint queries for a 'text' informed in the following fields: 'reference', 'name' and 'description'")
  @PutMapping("/search")
  public Page<ProductResponse> searchProducts(
      @Valid @RequestBody SearchRequest searchRequest, @ParameterObject Pageable pageable) {
    log.info("Searching products with text '{}'", searchRequest.text());
    return productService.search(searchRequest.text(), pageable).map(ProductResponse::from);
  }
}
