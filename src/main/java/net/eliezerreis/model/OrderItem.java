package net.eliezerreis.model;

import lombok.Data;

@Data
public class OrderItem {
  private String productName;
  private int quantity;
  private double price;
}
