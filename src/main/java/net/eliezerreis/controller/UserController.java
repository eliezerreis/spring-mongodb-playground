package net.eliezerreis.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import net.eliezerreis.model.CursorPage;
import net.eliezerreis.model.User;
import net.eliezerreis.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "Users", description = "CRUD operations for users")
public class UserController {

  private final UserService userService;

  @GetMapping
  @Operation(summary = "List all users")
  public ResponseEntity<Page<User>> findAll(Pageable pageable) {
    return ResponseEntity.ok(userService.findAll(pageable));
  }

  @GetMapping("/cursor")
  @Operation(summary = "List users with cursor-based pagination")
  public ResponseEntity<CursorPage<User>> findWithCursor(
      @RequestParam(required = false) String cursor, @RequestParam(defaultValue = "10") int size) {
    return ResponseEntity.ok(userService.findWithCursor(cursor, size));
  }

  @GetMapping("/{id}")
  @Operation(summary = "Get user by ID")
  public ResponseEntity<User> findById(@PathVariable String id) {
    return ResponseEntity.ok(userService.findById(id));
  }

  @PostMapping
  @Operation(summary = "Create a new user")
  public ResponseEntity<User> create(@RequestBody User user) {
    return ResponseEntity.status(HttpStatus.CREATED).body(userService.create(user));
  }

  @PutMapping("/{id}")
  @Operation(summary = "Update an existing user (only provided fields are changed)")
  public ResponseEntity<User> update(
      @PathVariable String id, @RequestBody Map<String, Object> fields) {
    return ResponseEntity.ok(userService.update(id, fields));
  }

  @DeleteMapping("/{id}")
  @Operation(summary = "Delete a user")
  public ResponseEntity<Void> delete(@PathVariable String id) {
    userService.delete(id);
    return ResponseEntity.noContent().build();
  }
}
