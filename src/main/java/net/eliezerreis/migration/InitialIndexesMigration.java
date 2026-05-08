package net.eliezerreis.migration;

import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.IndexOptions;
import com.mongodb.client.model.Indexes;
import io.mongock.api.annotations.ChangeUnit;
import io.mongock.api.annotations.Execution;
import io.mongock.api.annotations.RollbackExecution;

@ChangeUnit(id = "initial-indexes", order = "001", author = "eliezer")
public class InitialIndexesMigration {

  @Execution
  public void execution(MongoDatabase db) {
    db.getCollection("users")
        .createIndex(Indexes.ascending("email"), new IndexOptions().unique(true));

    db.getCollection("orders").createIndex(Indexes.ascending("userId"));
  }

  @RollbackExecution
  public void rollback(MongoDatabase db) {
    db.getCollection("users").dropIndex("email_1");
    db.getCollection("orders").dropIndex("userId_1");
  }
}
