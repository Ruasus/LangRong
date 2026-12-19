package me.ruasus.lrcore.common.external.storage.file;

import java.util.List;

public record SyncResult(List<String> added, List<String> extra) {
  public boolean dirty() {
    return !added.isEmpty();
  }
}
