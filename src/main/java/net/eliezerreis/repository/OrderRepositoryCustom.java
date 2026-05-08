package net.eliezerreis.repository;

import java.util.List;
import net.eliezerreis.model.Order;
import net.eliezerreis.model.UserOrderSummary;

public interface OrderRepositoryCustom {
  List<Order> search(String userId, String status, Double minAmount);

  List<UserOrderSummary> summarizeByUser();
}
