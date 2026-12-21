package me.ruasus.lrcore.common.internal.global.storage;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import me.ruasus.lrcore.common.external.storage.Schema;

/**
 * Represents a Core server record.
 *
 * @param id the server identifier
 * @param display the server display name
 * @param maxPlayers the maximum player count
 */
public record CoreServerRecord(String id, String display, int maxPlayers) {
  public static final Schema<String, CoreServerRecord> SCHEMA = new Schema<>(
      "servers",
      "id",
      String.class,
      List.of(
          new Schema.Field("display", Schema.Type.STRING),
          new Schema.Field("max_players", Schema.Type.INT)),
      new Codec());

  private static final class Codec implements Schema.Codec<CoreServerRecord> {
    @Override
    public CoreServerRecord decode(final Map<String, Object> row) {
      return new CoreServerRecord(
          (String) row.get("id"),
          (String) row.get("display"),
          ((Number) row.get("max_players")).intValue());
    }

    @Override
    public Map<String, Object> encode(final CoreServerRecord value) {
      Map<String, Object> row = new HashMap<>();
      row.put("id", value.id());
      row.put("display", value.display());
      row.put("max_players", value.maxPlayers());
      return row;
    }
  }
}
