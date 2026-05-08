package net.eliezerreis.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import net.eliezerreis.model.Order;
import net.eliezerreis.model.UserOrderSummary;
import net.eliezerreis.service.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users/{userId}/orders")
@RequiredArgsConstructor
@Tag(name = "Orders", description = "Orders associated with a user")
public class OrderController {

  private final OrderService orderService;

  @GetMapping
  @Operation(summary = "List all orders for a user")
  public ResponseEntity<List<Order>> findByUserId(@PathVariable String userId) {
    return ResponseEntity.ok(orderService.findByUserId(userId));
  }

  @PostMapping
  @Operation(summary = "Create an order for a user")
  public ResponseEntity<Order> create(@PathVariable String userId, @RequestBody Order order) {
    return ResponseEntity.status(HttpStatus.CREATED).body(orderService.create(userId, order));
  }

  // Derived search method filter by status
  @GetMapping("/by-status")
  @Operation(summary = "Find orders by status (derived method)")
  public ResponseEntity<List<Order>> findByStatus(
      @PathVariable String userId, @RequestParam String status) {
    return ResponseEntity.ok(orderService.findByUserIdAndStatus(userId, status));
  }

  // @Query search orders containing a product name
  @GetMapping("/by-product")
  @Operation(summary = "Find orders by product name (@Query)")
  public ResponseEntity<List<Order>> findByProduct(
      @PathVariable String userId, @RequestParam String productName) {
    return ResponseEntity.ok(orderService.findByUserIdAndProduct(userId, productName));
  }

  // Criteria,dynamic search with optional filters
  @GetMapping("/search")
  @Operation(summary = "Search orders with optional filters (Criteria)")
  public ResponseEntity<List<Order>> search(
      @PathVariable String userId,
      @RequestParam(required = false) String status,
      @RequestParam(required = false) Double minAmount) {
    return ResponseEntity.ok(orderService.search(userId, status, minAmount));
  }

  // Aggregation, summary grouped by user
  @GetMapping("/summary")
  @Operation(summary = "Order count and total spent per user (Aggregation)")
  public ResponseEntity<List<UserOrderSummary>> summarizeByUser() {
    return ResponseEntity.ok(orderService.summarizeByUser());
  }

  @DeleteMapping("/{id}")
  @Operation(summary = "Delete an order")
  public ResponseEntity<Void> delete(@PathVariable String id) {
    orderService.delete(id);
    return ResponseEntity.noContent().build();
  }
}
