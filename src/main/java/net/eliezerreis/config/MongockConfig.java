package net.eliezerreis.config;

import com.mongodb.client.MongoClient;
import io.mongock.driver.mongodb.sync.v4.driver.MongoSync4Driver;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.core.MongoTemplate;

@Configuration
public class MongockConfig {

  @Bean
  public MongoSync4Driver connectionDriver(MongoClient mongoClient, MongoTemplate mongoTemplate) {
    return MongoSync4Driver.withDefaultLock(mongoClient, mongoTemplate.getDb().getName());
  }
}
