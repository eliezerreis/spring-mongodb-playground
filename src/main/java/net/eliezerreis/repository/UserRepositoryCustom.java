package net.eliezerreis.repository;

import java.util.List;
import java.util.Map;
import net.eliezerreis.model.User;

public interface UserRepositoryCustom {

  void updateFields(String id, Map<String, Object> fields);

  List<User> findWithCursor(String cursor, int size);
}
