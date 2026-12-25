package com.ivanfranchin.productapi.product.dto;

import com.ivanfranchin.productapi.product.model.Product;
import com.ivanfranchin.productapi.product.review.dto.ReviewResponse;
import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

public record ProductResponse(
    String id,
    String reference,
    String name,
    String description,
    BigDecimal price,
    Set<String> categories,
    List<ReviewResponse> reviews,
    String created) {

  public static ProductResponse from(Product product) {
    List<ReviewResponse> reviews = product.getReviews().stream().map(ReviewResponse::from).toList();
    return new ProductResponse(
        product.getId(),
        product.getReference(),
        product.getName(),
        product.getDescription(),
        product.getPrice(),
        product.getCategories(),
        reviews,
        product.getCreated());
  }
}
