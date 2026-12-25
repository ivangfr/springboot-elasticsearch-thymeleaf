package com.ivanfranchin.productapi.product.review;

import com.ivanfranchin.productapi.product.ProductService;
import com.ivanfranchin.productapi.product.model.Product;
import com.ivanfranchin.productapi.product.review.dto.ReviewResponse;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/products/{id}/reviews")
public class ProductReviewController {

  private final ProductService productService;

  @Operation(summary = "Get reviews about product")
  @GetMapping
  public List<ReviewResponse> getProductReviews(@PathVariable String id) {
    log.info("Getting reviews for product '{}'", id);
    Product product = productService.validateAndGetProductById(id);
    return product.getReviews().stream().map(ReviewResponse::from).toList();
  }

  @Operation(summary = "Add review about product")
  @ResponseStatus(HttpStatus.CREATED)
  @PostMapping
  public ReviewResponse addProductReview(
      @PathVariable String id, @Valid @RequestBody AddReviewRequest addReviewRequest) {
    log.info("Adding review to product '{}'", id);
    Product product = productService.validateAndGetProductById(id);

    Review review = addReviewRequest.toDomain();
    product.getReviews().add(review);
    productService.updateProduct(product);

    log.info("Review with {} stars added to product '{}'", review.getStars(), id);
    return ReviewResponse.from(review);
  }
}
