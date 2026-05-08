package net.eliezerreis.repository;

import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import net.eliezerreis.model.User;
import org.bson.types.ObjectId;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;

@RequiredArgsConstructor
public class UserRepositoryCustomImpl implements UserRepositoryCustom {

  private final MongoTemplate mongoTemplate;

  @Override
  public void updateFields(String id, Map<String, Object> fields) {
    Query query = new Query(Criteria.where("_id").is(id));
    Update update = new Update();
    fields.forEach(update::set);
    mongoTemplate.updateFirst(query, update, User.class);
  }

  @Override
  public List<User> findWithCursor(String cursor, int size) {
    Criteria criteria =
        cursor != null && !cursor.isBlank()
            ? Criteria.where("_id").gt(new ObjectId(cursor))
            : new Criteria();
    Query query = new Query(criteria).with(Sort.by(Sort.Direction.ASC, "_id")).limit(size);
    return mongoTemplate.find(query, User.class);
  }
}
