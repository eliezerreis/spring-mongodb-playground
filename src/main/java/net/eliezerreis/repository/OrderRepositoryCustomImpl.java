package net.eliezerreis.repository;

import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import net.eliezerreis.model.Order;
import net.eliezerreis.model.UserOrderSummary;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;

@RequiredArgsConstructor
public class OrderRepositoryCustomImpl implements OrderRepositoryCustom {

  private final MongoTemplate mongoTemplate;

  @Override
  public List<Order> search(String userId, String status, Double minAmount) {
    List<Criteria> filters = new ArrayList<>();
    if (userId != null) filters.add(Criteria.where("userId").is(userId));
    if (status != null) filters.add(Criteria.where("status").is(status));
    if (minAmount != null) filters.add(Criteria.where("totalAmount").gte(minAmount));

    Query query = filters.isEmpty() ? new Query() : new Query(new Criteria().andOperator(filters));

    return mongoTemplate.find(query, Order.class);
  }

  @Override
  public List<UserOrderSummary> summarizeByUser() {
    Aggregation agg =
        Aggregation.newAggregation(
            Aggregation.group("userId")
                .count()
                .as("orderCount")
                .sum("totalAmount")
                .as("totalSpent"),
            Aggregation.project("orderCount", "totalSpent").and("_id").as("userId"));
    return mongoTemplate.aggregate(agg, "orders", UserOrderSummary.class).getMappedResults();
  }
}
