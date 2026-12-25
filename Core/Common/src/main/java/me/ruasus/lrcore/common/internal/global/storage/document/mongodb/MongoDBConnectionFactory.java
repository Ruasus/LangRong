package me.ruasus.lrcore.common.internal.global.storage.document.mongodb;

import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.MongoCredential;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;

import me.ruasus.lrcore.common.external.plugin.config.PureConfigManager;

public final class MongoDBConnectionFactory {
  private MongoDBConnectionFactory() {}

  public static MongoClient create(final PureConfigManager<?> config) {
    final String database = config.getString("config", "storage.data.database", "");
    final String username = config.getString("config", "storage.data.username", "");
    final MongoClientSettings.Builder settings = MongoClientSettings.builder()
      .applyConnectionString(new ConnectionString("mongodb://" + config.getString("config", "storage.data.address", "localhost:27017") + "/" + database + "?" + config.getString("config", "storage.data.params", "")));
    if (!username.isEmpty())
      settings.credential(MongoCredential.createCredential(username, database.isEmpty() ? "admin" : database, config.getString("config", "storage.data.password", "").toCharArray()));
    return MongoClients.create(settings.build());
  }
}
