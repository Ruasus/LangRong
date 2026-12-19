package me.ruasus.lrcore.common.external.storage.file;

import java.util.Map;
import me.ruasus.lrcore.common.external.model.manager.MapManager;
import me.ruasus.lrcore.common.external.plugin.LRPlugin;

public abstract class PureFileManager extends MapManager<String, Map<String, Object>> {
  private final LRPlugin plugin;

  protected PureFileManager(final LRPlugin plugin) {
    this.plugin = plugin;
  }

  /**
   * Returns the file extension handled by this manager.
   *
   * @return the file extension
   */
  protected abstract String getExtension();

  /**
   * Provides additional bundled resources to load for this manager.
   *
   * @return resource names, or {@code null} if none are provided
   */
  protected String[] provideDefaultResources() {
    return null;
  }
}



// Update design decisions:
//
// Loading:
// - If the path is a file, load that file; if it is a directory, recursively load its files.
// - Store files in the manager map using their relative paths without extensions.
//   For example, a/b.yml maps to "a/b". Empty directories are not stored.
// - A file and a directory with the same name do not collide: "a.yml" maps to "a",
//   while files inside a/ map to keys such as "a/b".
//
// Template synchronization:
// - sync() only dumps missing keys and warns about extra keys. It does not validate or
//   repair other data.
// - Missing keys must be dumped at their template-defined positions.
// - Extra keys must be preserved and warned about; never delete them automatically.
// - Do not reorder existing keys when no keys are missing.
// - YAML comments should be preserved if supported by the selected library.
//   JSON comment preservation is not required.
// - Lists are leaf values: never merge by index. An empty list is valid.
//
// Invalid data and failures:
// - Type mismatch: log severe and use the template default for that key.
//   Do not disable the plugin; a subsequent reload must pick up the corrected value.
// - Corrupted files, including empty files: back up and restore from the template.
// - I/O failures such as permission, disk-full, or file-lock errors: raise
//   FileCorruptException and disable the plugin. Do not treat them as parse corruption.
// - Other exceptional cases are the user's responsibility; do not add special handling.
//
// Improvements to consider before porting:
// - Use atomic writes (temporary file followed by rename) to prevent partial writes.
// - Reuse the existing timestamp-based Backup implementation.
// - Do not add a separate key-rename migration mechanism. Renamed keys naturally become
//   extra keys and missing keys during synchronization.
//
// Dynamic keys:
// - Represent dynamic-key exclusions as Map<filename, Set|List<path>>.
// - Choose Set or List according to the lookup operations required.
//
// Lifecycle and state:
// - Redesign reload() and loadAll() together; do not preserve their old inconsistency
//   or blindly port the old implementation.
// - Prefer replacing the stored map object directly through a volatile reference
//   rather than introducing copy-on-write machinery.
//
// No special handling is required for encoding variants, symlinks, non-regular files,
// recursion limits, missing directories during save, null values, or bundled-template
// defects. These cases remain the user's responsibility.