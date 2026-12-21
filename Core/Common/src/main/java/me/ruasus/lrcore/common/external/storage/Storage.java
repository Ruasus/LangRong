package me.ruasus.lrcore.common.external.storage;

public interface Storage {
  void close();

  Method.Type getType();

  <K, V> Repository<K, V> repository(Schema<K, V> schema);
}
