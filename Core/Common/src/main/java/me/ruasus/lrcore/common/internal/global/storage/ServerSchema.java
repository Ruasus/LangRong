package me.ruasus.lrcore.common.internal.global.storage;

import java.util.List;
import java.util.Map;

import me.ruasus.lrcore.common.external.storage.Schema;

public enum ServerSchema implements Schema<String, ServerSchema.Value> {
  INSTANCE;

  private static final List<Column> COLUMNS = List.of(
    new Column("id", String.class),
    new Column("display", String.class),
    new Column("max_players", Integer.class)
  );
  private static final List<String> KEY_COLUMNS = List.of("id");

  /**
   * {@inheritDoc}
   */
  @Override
  public String name() {
    return "servers";
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public List<Column> columns() {
    return COLUMNS;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public List<String> keyColumns() {
    return KEY_COLUMNS;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public Key encodeKey(final String key) {
    return new Key(List.of(key));
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public Map<String, Object> encode(final Value value) {
    return Map.of("id", value.id(), "display", value.display(), "max_players", value.maxPlayers());
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public Value decode(final Map<String, Object> row) {
    return new Value((String) row.get("id"), (String) row.get("display"), ((Number) row.get("max_players")).intValue());
  }

  public record Value(String id, String display, int maxPlayers) {}
}
