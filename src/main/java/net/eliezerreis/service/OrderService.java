package net.eliezerreis.service;

import java.util.List;
import lombok.RequiredArgsConstructor;
import net.eliezerreis.model.Order;
import net.eliezerreis.model.UserOrderSummary;
import net.eliezerreis.repository.OrderRepository;
import net.eliezerreis.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OrderService {

  private final OrderRepository orderRepository;
  private final UserRepository userRepository;

  public List<Order> findByUserId(String userId) {
    if (!userRepository.existsById(userId)) {
      throw new RuntimeException("User not found with id: " + userId);
    }
    return orderRepository.findByUserId(userId);
  }

  public Order create(String userId, Order order) {
    if (!userRepository.existsById(userId)) {
      throw new RuntimeException("User not found with id: " + userId);
    }
    order.setUserId(userId);
    order.setTotalAmount(
        order.getItems().stream().mapToDouble(i -> i.getPrice() * i.getQuantity()).sum());
    return orderRepository.save(order);
  }

  public List<Order> search(String userId, String status, Double minAmount) {
    return orderRepository.search(userId, status, minAmount);
  }

  public List<Order> findByUserIdAndProduct(String userId, String productName) {
    return orderRepository.findByUserIdAndProduct(userId, productName);
  }

  public List<Order> findByUserIdAndStatus(String userId, String status) {
    return orderRepository.findByUserIdAndStatus(userId, status);
  }

  public List<UserOrderSummary> summarizeByUser() {
    return orderRepository.summarizeByUser();
  }

  public void delete(String id) {
    if (!orderRepository.existsById(id)) {
      throw new RuntimeException("Order not found with id: " + id);
    }
    orderRepository.deleteById(id);
  }
}
