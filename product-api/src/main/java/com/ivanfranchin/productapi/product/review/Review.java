package com.ivanfranchin.productapi.product.review;

import com.ivanfranchin.productapi.util.DateTimeUtil;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Review {

  public Review() {
    this.created = DateTimeUtil.createCurrentDateAsString();
  }

  private String comment;
  private Short stars;
  private String created;
}
