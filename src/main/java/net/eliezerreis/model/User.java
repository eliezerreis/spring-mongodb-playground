package net.eliezerreis.model;

import java.time.LocalDateTime;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Document(collection = "users")
public class User {

  @Id private String id;

  private String name;

  private String email;

  private String phone;

  private Address address;

  private LocalDateTime createdAt = LocalDateTime.now();
}
