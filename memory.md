## Core/Common/external/plugin
- `PureLRPlugin<B>` no longer owns file managers; `load()` only runs the pre/post-load hooks. Lifecycle enable/disable hooks remain unchanged.
- `LRPlugin.provideResources()` declares bundled resource names. `PureLRPlugin` returns `message.yml`; `PureCore` appends `config.yml` to the superclass resources.

## Core/Common/external/model/manager
- `MapManager<K, V>.replaceAll(Consumer<Map<K, V>>)` builds a new `ConcurrentHashMap` and swaps the volatile map reference after the builder completes.
- `MapManager<K, V>.removeIf(Predicate<? super K>)` removes mappings whose keys match the predicate.
- `SetManager<I>.replaceAll(Consumer<Set<I>>)` builds a new concurrent key set and swaps the volatile set reference after the builder completes.

## Core/Common/external/storage/file
- `FileManager` declares only `getExtension()`. `provideDefaultResources()` is removed from the interface and from `YAMLManager`.
- `PureFileManager<T>` extends `MapManager<String, T>` and implements `FileManager`. Constructor `(LRPlugin, List<Path> files)` loads the supplied files directly.
- Public methods: `load(Path)` (walks the path, then loads the result), `reload()`, `get(file, path, type, fallback)`; nested `public record SyncResult(added, extra)`, where `dirty()` checks `added` only.
- Abstract methods: `parse(Reader)`, `sync(T, T, Set<String>)`, `write(Writer, T)`, `extract(T, path)`; private methods: `load(List<Path>)`, `read(Path)`, `save(Path, T)`.
- `YAMLManager` uses `MappingNode`; `JSONManager` uses `JsonObject`. Both implement `parse`, `sync`, `write`, and `extract`.
- `YAMLManager.extract` resolves scalar leaves only through a private nested `ScalarConstructor extends SafeConstructor`, which exposes protected `constructObject`; sequences and nested mappings return `null`. `JSONManager.extract` resolves primitive leaves only; arrays, objects, and JSON null return `null`.
- `get` returns fallback for absent files/keys or type mismatches; type mismatches log severe.
- `FileAccessException extends IOException` represents file I/O failures.
- `FileDispatcher(LRPlugin)` reads `plugin.provideResources()` (`null` means none; it appends no defaults itself). Each resource is a file or directory in the plugin jar; directories are walked recursively and only missing files are copied to the data directory (existing files are never overwritten). It then walks the data directory once and passes the file list to both manager constructors. A manager whose map is empty after loading is dropped and its getter returns `null`.
- The jar is read through `plugin.getClass().getProtectionDomain().getCodeSource()` because `LRPluginBootstrap` has no directory-listing API; this is correct only when the plugin class and its resources share one jar.

## Decisions
- Design comments are the spec. Source: commit `41a7610` ("Update"), the most recent trailing-comment design block on `PureFileManager.java`'s history.
- Loading: a file loads directly; a directory loads recursively. Map keys are data-directory-relative paths without extension (`a/b.yml` → `a/b`); empty directories are not stored; a file and a same-named directory don't collide (`a.yml` → `a`, `a/b.yml` → `a/b`).
- `load(Path)` walks the path and delegates to private `load(List<Path>)`. The private loader accepts only regular files ending in `getExtension()`, updates each map entry with `put` in file order, and does not replace the whole map. If a later file fails with an I/O error, earlier entries remain updated. Checked I/O failures are wrapped once in `FileAccessException`.
- `reload()` calls `load(directory)` only when the data directory exists, then removes entries whose corresponding data file no longer exists using `removeIf`. It does not copy resources. Existing in-memory entries remain available during loading so corrupted files can be restored from memory.
- Bundled template names are data-directory-relative and include their extension. Files without bundled templates are read without sync. Valid files with templates are synced; added keys log at info, extra keys at warn, and dirty results are saved.
- `sync()` keeps user key order, inserts missing keys after the preceding template key, warns on extra keys (never auto-deleted), and skips dynamic paths for both. It does not reorder existing keys or validate/repair other data. Lists are leaf values, never merged by index; an empty list is valid. YAML comments are preserved if the library supports it; JSON comment preservation is not required.
- Type mismatch: log severe, use the template default for that key; do not disable the plugin, a later reload must pick up the fix.
- Corrupted files (including empty) are parse corruption: `read` returns `null` and `load` backs up the file as `broken`. If the key already has an in-memory value, that value is written back to disk and retained; otherwise the bundled template is used, or the file is skipped when no template exists. Parse corruption does not disable the plugin.
- I/O failures (permission, disk-full, file-lock) must raise `FileAccessException` and disable the plugin.
- `read` and `save` throw raw `IOException`. `save` writes sibling `<file>.tmp`, then uses `ATOMIC_MOVE`; it does not create parent directories. On failure, it deletes the temp file and rethrows the original exception; cleanup failures are suppressed. The existing timestamp-based `Backup` is reused; no separate key-rename migration (renames surface naturally as one extra + one missing key).
- Dynamic-key exclusions: `Map<filename, Set|List<path>>`, choosing Set or List by the lookup pattern needed.
- No special handling for encoding variants, symlinks, non-regular files, recursion limits, missing save directories, null values, or bundled-template defects — user's responsibility.

## Open
- Nothing uses `FileDispatcher` yet; no plugin class owns or reloads file managers.
- Disabling the plugin on a real `FileAccessException` (permission, disk-full, file-lock) is unimplemented.
- `extract()` only resolves scalar/primitive leaves; YAML sequences/nested mappings and JSON arrays/objects are unsupported in typed `get()`.
