package net.eliezerreis.model;

import java.time.LocalDateTime;
import java.util.List;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Document(collection = "orders")
public class Order {

  @Id private String id;

  private String userId;

  private List<OrderItem> items;

  private double totalAmount;

  private String status;

  private LocalDateTime createdAt = LocalDateTime.now();
}
