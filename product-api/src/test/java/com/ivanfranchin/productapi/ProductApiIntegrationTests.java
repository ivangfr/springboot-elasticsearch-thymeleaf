package com.ivanfranchin.productapi;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.ivanfranchin.productapi.product.ProductRepository;
import com.ivanfranchin.productapi.product.dto.CreateProductRequest;
import com.ivanfranchin.productapi.product.dto.ProductResponse;
import com.ivanfranchin.productapi.product.model.Product;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.client.RestTestClient;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
class ProductApiIntegrationTests {

  private static final String PRODUCTS_URL = "/api/products";

  @Autowired private RestTestClient restTestClient;

  @MockitoBean private ProductRepository productRepository;

  // -- helpers --

  private Product buildProduct(String id, String name) {
    Product product = new Product();
    product.setId(id);
    product.setReference("SBES@abcd-12345");
    product.setName(name);
    product.setDescription(name + " description");
    product.setPrice(BigDecimal.TEN);
    return product;
  }

  private ProductResponse addProduct(String id, String name) {
    CreateProductRequest request =
        new CreateProductRequest(name, name + " description", BigDecimal.TEN, null);
    return restTestClient
        .post()
        .uri(PRODUCTS_URL)
        .contentType(MediaType.APPLICATION_JSON)
        .body(request)
        .exchange()
        .expectStatus()
        .isCreated()
        .returnResult(ProductResponse.class)
        .getResponseBody();
  }

  // -- GET /api/products --

  @Test
  void testGetProductsReturnsEmptyPageWhenNoProductsExist() {
    when(productRepository.findAll(ArgumentMatchers.<Pageable>any()))
        .thenReturn(new PageImpl<>(List.of()));

    restTestClient
        .get()
        .uri(PRODUCTS_URL)
        .exchange()
        .expectStatus()
        .isOk()
        .expectBody()
        .jsonPath("$.content")
        .isEmpty();
  }

  @Test
  void testGetProductsReturnsPersistedProducts() {
    Product product = buildProduct("123", "Test");
    when(productRepository.findAll(ArgumentMatchers.<Pageable>any()))
        .thenReturn(new PageImpl<>(List.of(product), PageRequest.of(0, 10), 1));

    restTestClient
        .get()
        .uri(PRODUCTS_URL)
        .exchange()
        .expectStatus()
        .isOk()
        .expectBody()
        .jsonPath("$.content.length()")
        .isEqualTo(1)
        .jsonPath("$.content[0].id")
        .isEqualTo("123")
        .jsonPath("$.content[0].name")
        .isEqualTo("Test");
  }

  // -- GET /api/products/{id} --

  @Test
  void testGetProductReturnsProductWhenFound() {
    when(productRepository.findById("123")).thenReturn(Optional.of(buildProduct("123", "Test")));

    restTestClient
        .get()
        .uri(PRODUCTS_URL + "/123")
        .exchange()
        .expectStatus()
        .isOk()
        .expectBody()
        .jsonPath("$.id")
        .isEqualTo("123")
        .jsonPath("$.reference")
        .isEqualTo("SBES@abcd-12345")
        .jsonPath("$.name")
        .isEqualTo("Test");
  }

  @Test
  void testGetProductReturns404WhenNotFound() {
    when(productRepository.findById("999")).thenReturn(Optional.empty());

    restTestClient.get().uri(PRODUCTS_URL + "/999").exchange().expectStatus().isNotFound();
  }

  // -- POST /api/products --

  @Test
  void testAddProductReturns201WithCreatedProduct() {
    when(productRepository.save(any(Product.class)))
        .thenAnswer(invocation -> {
          Product product = invocation.getArgument(0);
          product.setId("123");
          return product;
        });

    CreateProductRequest request =
        new CreateProductRequest("Test", "Test description", BigDecimal.TEN, null);

    ProductResponse body =
        restTestClient
            .post()
            .uri(PRODUCTS_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .body(request)
            .exchange()
            .expectStatus()
            .isCreated()
            .returnResult(ProductResponse.class)
            .getResponseBody();

    assertThat(body).isNotNull();
    assertThat(body.id()).isEqualTo("123");
    assertThat(body.name()).isEqualTo("Test");
    assertThat(body.reference()).startsWith("SBES@");
  }

  @Test
  void testAddProductReturns400WhenNameIsBlank() {
    CreateProductRequest request =
        new CreateProductRequest("", "Test description", BigDecimal.TEN, null);

    restTestClient
        .post()
        .uri(PRODUCTS_URL)
        .contentType(MediaType.APPLICATION_JSON)
        .body(request)
        .exchange()
        .expectStatus()
        .isBadRequest();
  }

  // -- DELETE /api/products/{id} --

  @Test
  void testDeleteProductReturns204AndRemovesIt() {
    Product product = buildProduct("123", "Test");
    when(productRepository.findById("123")).thenReturn(Optional.of(product));

    restTestClient
        .delete()
        .uri(PRODUCTS_URL + "/123")
        .exchange()
        .expectStatus()
        .isNoContent()
        .expectBody(Void.class);
  }

  @Test
  void testDeleteProductReturns404WhenNotFound() {
    when(productRepository.findById("999")).thenReturn(Optional.empty());

    restTestClient.delete().uri(PRODUCTS_URL + "/999").exchange().expectStatus().isNotFound();
  }
}
