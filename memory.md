## Core/Common/external/plugin
- `PureLRPlugin<B>` owns `JSONManager` and `YAMLManager`; `load()` initializes both, reloads JSON then YAML, wraps `FileAccessException` in `UncheckedIOException`, then runs pre/post-load hooks.
- Final getters expose both managers. Lifecycle enable/disable hooks remain unchanged.

## Core/Common/external/model/manager
- `MapManager<K, V>.replaceAll(Consumer<Map<K, V>>)` builds a new `ConcurrentHashMap` and swaps the volatile map reference after the builder completes.
- `SetManager<I>.replaceAll(Consumer<Set<I>>)` builds a new concurrent key set and swaps the volatile set reference after the builder completes.

## Core/Common/external/storage/file
- `PureFileManager<T>` extends `MapManager<String, T>` and implements `FileManager`.
- Public methods: `load(Path)`, `reload()`, `get(file, path, type, fallback)`; nested `public record SyncResult(added, extra)`, where `dirty()` checks `added` only.
- Abstract methods: `parse(Reader)`, `sync(T, T, Set<String>)`, `write(Writer, T)`, `extract(T, path)`; private methods: `read(Path)`, `save(Path, T)`.
- `YAMLManager` uses `MappingNode`; `JSONManager` uses `JsonObject`. Both implement `parse`, `sync`, `write`, and `extract`.
- `get` returns fallback for absent files/keys or type mismatches; type mismatches log severe.
- `YAMLManager.extract` resolves scalar leaves only through a private nested `ScalarConstructor extends SafeConstructor`, which exposes protected `constructObject`; sequences and nested mappings return `null`.
- `JSONManager.extract` resolves primitive leaves only; arrays, objects, and JSON null return `null`.
- `FileAccessException extends IOException` represents file I/O failures.

## Decisions
- Design comments are the spec. Source: commit `41a7610` ("Update"), the most recent trailing-comment design block on `PureFileManager.java`'s history.
- Loading: a file loads directly; a directory loads recursively. Map keys are data-directory-relative paths without extension (`a/b.yml` → `a/b`); empty directories are not stored; a file and a same-named directory don't collide (`a.yml` → `a`, `a/b.yml` → `a/b`).
- `sync()` only dumps missing keys (at their template position) and warns on extra keys (never auto-deleted); it does not reorder existing keys or validate/repair other data. Lists are leaf values, never merged by index; an empty list is valid. YAML comments are preserved if the library supports it; JSON comment preservation is not required.
- Type mismatch: log severe, use the template default for that key; do not disable the plugin, a later reload must pick up the fix.
- Corrupted files (including empty) are backed up and restored from template.
- I/O failures (permission, disk-full, file-lock) must raise `FileCorruptException` and disable the plugin — distinct from parse corruption, which does not disable it.
- Atomic writes (temp file + rename) and the existing timestamp-based `Backup` are to be reused; no separate key-rename migration (renames surface naturally as one extra + one missing key).
- Dynamic-key exclusions: `Map<filename, Set|List<path>>`, choosing Set or List by the lookup pattern needed.
- `reload()`/`loadAll()` are to be redesigned together rather than porting the old split as-is; prefer swapping the stored map via a volatile reference over copy-on-write machinery.
- No special handling for encoding variants, symlinks, non-regular files, recursion limits, missing save directories, null values, or bundled-template defects — user's responsibility.
- `read` and `save` throw raw `IOException`; `load` wraps I/O failures once in `FileAccessException`.
- `save` writes sibling `<file>.tmp`, then uses `ATOMIC_MOVE`; it does not create parent directories. On failure, it deletes the temp file and rethrows the original exception; cleanup failures are suppressed.
- `load(Path)` uses `Files.walk` for files or directories and accepts only files ending in `getExtension()`.
- Bundled resource names include their extension.
- Files without bundled templates are read without sync. Valid files with templates are synced; added keys log at info, extra keys at warn, and dirty results are saved.
- Parse corruption, including empty files, returns `null`. `load` backs up the file as `broken`; it restores from the bundled template or skips the file when no template exists.
- `load` wraps `IOException` and `UncheckedIOException` once in `FileAccessException`.
- `sync` keeps user key order, inserts missing keys after the preceding template key, warns on extra keys, and skips dynamic paths for both.
- `load(Path)` collects matching files first, then uses `MapManager.replaceAll` to build and atomically swap the complete loaded-file map; checked I/O failures inside the builder are rethrown as `UncheckedIOException` and wrapped once in `FileAccessException`.
- `reload()` copies missing configured resources from the jar, creates parent directories, then calls `load(directory)` when the data directory exists; otherwise it swaps in an empty map with `replaceAll`. Stale entries disappear through map replacement; no post-load `removeIf` scan is used.
- Resource names in `provideResources()` and `provideDefaultResources()` include their extension. `YAMLManager` provides `message.yml`.

## Open
- Disabling the plugin on a real `FileAccessException` (permission, disk-full, file-lock) is unimplemented — nothing calls `load()`/`reload()` or catches the exception anywhere yet.
- `extract()` only resolves scalar/primitive leaves; YAML sequences/nested mappings and JSON arrays/objects are unsupported in typed `get()`.