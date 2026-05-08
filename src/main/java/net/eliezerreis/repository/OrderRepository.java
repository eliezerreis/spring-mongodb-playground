package net.eliezerreis.repository;

import java.util.List;
import net.eliezerreis.model.Order;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderRepository extends MongoRepository<Order, String>, OrderRepositoryCustom {
  List<Order> findByUserId(String userId);

  List<Order> findByUserIdAndStatus(String userId, String status);

  @Query("{ 'userId': ?0, 'items.productName': { $regex: ?1, $options: 'i' } }")
  List<Order> findByUserIdAndProduct(String userId, String productName);
}
