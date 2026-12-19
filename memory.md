## Core/Common/external/plugin
- `PureLRPlugin<B>` owns `JSONManager` and `YAMLManager`; `load()` initializes both, reloads JSON then YAML, wraps `FileAccessException` in `UncheckedIOException`, then runs pre/post-load hooks.
- Final getters expose both managers. Lifecycle enable/disable hooks remain unchanged.
- `LRPlugin.provideResources()` is removed; resource names are passed to `FileDispatcher` instead.

## Core/Common/external/model/manager
- `MapManager<K, V>.replaceAll(Consumer<Map<K, V>>)` builds a new `ConcurrentHashMap` and swaps the volatile map reference after the builder completes.
- `SetManager<I>.replaceAll(Consumer<Set<I>>)` builds a new concurrent key set and swaps the volatile set reference after the builder completes.

## Core/Common/external/storage/file
- `FileManager` declares only `getExtension()`. `provideDefaultResources()` is removed from the interface and from `YAMLManager`.
- `PureFileManager<T>` extends `MapManager<String, T>` and implements `FileManager`.
- Public methods: `load(Path)`, `reload()`, `get(file, path, type, fallback)`; nested `public record SyncResult(added, extra)`, where `dirty()` checks `added` only.
- Abstract methods: `parse(Reader)`, `sync(T, T, Set<String>)`, `write(Writer, T)`, `extract(T, path)`; private methods: `read(Path)`, `save(Path, T)`.
- `YAMLManager` uses `MappingNode`; `JSONManager` uses `JsonObject`. Both implement `parse`, `sync`, `write`, and `extract`.
- `YAMLManager.extract` resolves scalar leaves only through a private nested `ScalarConstructor extends SafeConstructor`, which exposes protected `constructObject`; sequences and nested mappings return `null`. `JSONManager.extract` resolves primitive leaves only; arrays, objects, and JSON null return `null`.
- `get` returns fallback for absent files/keys or type mismatches; type mismatches log severe.
- `FileAccessException extends IOException` represents file I/O failures.
- `FileDispatcher(LRPlugin, String... resources)`: appends `message.yml`, removes duplicates; each entry is a file or a directory in the plugin jar, directories are walked recursively. Missing files are copied to the data directory (existing files are never overwritten). A manager is created only when the union of the jar resources and the data directory holds at least one file with its extension; otherwise its getter returns `null`. Managers are created, not reloaded.
- The jar is read through `plugin.getClass().getProtectionDomain().getCodeSource()` because `LRPluginBootstrap` has no directory-listing API; this is correct only when the plugin class and its resources share one jar.

## Decisions
- Design comments are the spec. Source: commit `41a7610` ("Update"), the most recent trailing-comment design block on `PureFileManager.java`'s history.
- Loading: a file loads directly; a directory loads recursively. Map keys are data-directory-relative paths without extension (`a/b.yml` → `a/b`); empty directories are not stored; a file and a same-named directory don't collide (`a.yml` → `a`, `a/b.yml` → `a/b`).
- `load(Path)` uses `Files.walk`, accepts only files ending in `getExtension()`, collects matching files first, then uses `MapManager.replaceAll` to build and atomically swap the complete loaded-file map. `load` wraps `IOException` and `UncheckedIOException` once in `FileAccessException`; checked I/O failures inside the builder are rethrown as `UncheckedIOException`.
- Bundled template names are data-directory-relative and include their extension. Files without bundled templates are read without sync. Valid files with templates are synced; added keys log at info, extra keys at warn, and dirty results are saved.
- `sync()` keeps user key order, inserts missing keys after the preceding template key, warns on extra keys (never auto-deleted), and skips dynamic paths for both. It does not reorder existing keys or validate/repair other data. Lists are leaf values, never merged by index; an empty list is valid. YAML comments are preserved if the library supports it; JSON comment preservation is not required.
- Type mismatch: log severe, use the template default for that key; do not disable the plugin, a later reload must pick up the fix.
- Corrupted files (including empty) are parse corruption: `read` returns `null`, `load` backs up the file as `broken`, then restores from the bundled template or skips the file when no template exists. Parse corruption does not disable the plugin.
- I/O failures (permission, disk-full, file-lock) must raise `FileCorruptException` and disable the plugin.
- `read` and `save` throw raw `IOException`. `save` writes sibling `<file>.tmp`, then uses `ATOMIC_MOVE`; it does not create parent directories. On failure, it deletes the temp file and rethrows the original exception; cleanup failures are suppressed. The existing timestamp-based `Backup` is reused; no separate key-rename migration (renames surface naturally as one extra + one missing key).
- Dynamic-key exclusions: `Map<filename, Set|List<path>>`, choosing Set or List by the lookup pattern needed.
- `reload()` only calls `load(directory)` when the data directory exists; otherwise it swaps in an empty map with `replaceAll`. It does not copy resources. Stale entries disappear through map replacement; no post-load `removeIf` scan. `reload()`/`loadAll()` are redesigned together rather than porting the old split; prefer swapping the stored map via a volatile reference over copy-on-write machinery.
- No special handling for encoding variants, symlinks, non-regular files, recursion limits, missing save directories, null values, or bundled-template defects — user's responsibility.

## Open
- `FileDispatcher` is not wired: `PureLRPlugin.load()` still creates managers directly and calls `reload()`, so no bundled resource is copied until it uses the dispatcher.
- `PureCore.provideResources()` (line 42) still exists after the removal of `LRPlugin.provideResources()`.
- Disabling the plugin on a real `FileAccessException` (permission, disk-full, file-lock) is unimplemented — `PureLRPlugin.load()` only rethrows it as `UncheckedIOException`.
- `extract()` only resolves scalar/primitive leaves; YAML sequences/nested mappings and JSON arrays/objects are unsupported in typed `get()`.