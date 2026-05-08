package net.eliezerreis.service;

import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import net.eliezerreis.model.CursorPage;
import net.eliezerreis.model.User;
import net.eliezerreis.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

  private final UserRepository userRepository;

  public Page<User> findAll(Pageable pageable) {
    return userRepository.findAll(pageable);
  }

  public CursorPage<User> findWithCursor(String cursor, int size) {
    List<User> users = userRepository.findWithCursor(cursor, size + 1);
    boolean hasNext = users.size() > size;
    List<User> page = hasNext ? users.subList(0, size) : users;
    String nextCursor = hasNext ? page.getLast().getId() : null;
    return new CursorPage<>(page, nextCursor);
  }

  public User findById(String id) {
    return userRepository
        .findById(id)
        .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
  }

  public User create(User user) {
    if (userRepository.existsByEmail(user.getEmail())) {
      throw new RuntimeException("Email already in use: " + user.getEmail());
    }
    return userRepository.save(user);
  }

  public User update(String id, Map<String, Object> fields) {
    if (!userRepository.existsById(id)) {
      throw new RuntimeException("User not found with id: " + id);
    }
    userRepository.updateFields(id, fields);
    return findById(id);
  }

  public void delete(String id) {
    if (!userRepository.existsById(id)) {
      throw new RuntimeException("User not found with id: " + id);
    }
    userRepository.deleteById(id);
  }
}
