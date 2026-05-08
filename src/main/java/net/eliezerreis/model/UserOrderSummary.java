package net.eliezerreis.model;

import lombok.Data;

@Data
public class UserOrderSummary {
  private String userId;
  private long orderCount;
  private double totalSpent;
}
