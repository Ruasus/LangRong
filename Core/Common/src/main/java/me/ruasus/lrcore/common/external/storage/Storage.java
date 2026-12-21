package me.ruasus.lrcore.common.external.storage;

public interface Storage {
  void close();

  <K, V> Repository<K, V> repository(Schema<K, V> schema);
}
