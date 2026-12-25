package com.ivanfranchin.productapi.product.model;

import com.ivanfranchin.productapi.product.review.Review;
import com.ivanfranchin.productapi.util.DateTimeUtil;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;

@Getter
@Setter
@Document(indexName = "ecommerce.products", createIndex = false)
public class Product {

  public Product() {
    this.created = DateTimeUtil.createCurrentDateAsString();
  }

  @Id private String id;
  private String reference;
  private String name;
  private String description;
  private BigDecimal price;
  private Set<String> categories;
  private List<Review> reviews = new ArrayList<>();
  private String created;
}
