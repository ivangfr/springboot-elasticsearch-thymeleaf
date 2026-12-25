package com.ivanfranchin.productapi.product.review.dto;

import com.ivanfranchin.productapi.product.review.Review;

public record ReviewResponse(String comment, Short stars, String created) {

  public static ReviewResponse from(Review review) {
    return new ReviewResponse(review.getComment(), review.getStars(), review.getCreated());
  }
}
