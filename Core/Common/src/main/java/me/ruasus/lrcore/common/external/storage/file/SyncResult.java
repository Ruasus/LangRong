package me.ruasus.lrcore.common.external.storage.file;

import java.util.List;

/**
 * Describes the outcome of reconciling a user file against its bundled template.
 *
 * @param added  key paths that were missing and restored from the template
 * @param resets key paths whose value type no longer matched the template and were reset
 */
public record SyncResult(List<String> added, List<String> resets) {
  /**
   * Returns whether the reconciled structure differs from the original user input.
   *
   * @return {@code true} if any key was added or reset
   */
  public boolean dirty() {
    return !added.isEmpty() || !resets.isEmpty();
  }
}
