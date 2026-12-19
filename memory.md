# LangRong memory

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
- Design comments are the spec.
- `read` and `save` throw raw `IOException`; `load` wraps I/O failures once in `FileAccessException`.
- `save` writes sibling `<file>.tmp`, then uses `ATOMIC_MOVE`; it does not create parent directories. On failure, it deletes the temp file and rethrows the original exception; cleanup failures are suppressed.
- `load(Path)` uses `Files.walk` for files or directories and accepts only files ending in `getExtension()`.
- File keys use data-directory-relative paths with `/` separators and omit the extension. Bundled resource names include the extension.
- Files without bundled templates are read without sync. Valid files with templates are synced; added keys log at info, extra keys at warn, and dirty results are saved.
- Parse corruption, including empty files, returns `null`. `load` backs up the file as `broken`; it restores from the bundled template or skips the file when no template exists.
- `load` wraps `IOException` and `UncheckedIOException` once in `FileAccessException`.
- `sync` keeps user key order, inserts missing keys after the preceding template key, warns on extra keys, and skips dynamic paths for both.
- `reload()` copies missing configured resources from the jar, creates parent directories, calls `load(directory)` when the data directory exists, and removes map entries whose files no longer exist.
- Resource names in `provideResources()` and `provideDefaultResources()` include their extension. `YAMLManager` provides `message.yml`.

## Open
- Consider support for YAML sequences and nested mappings, plus JSON arrays and objects, in typed extraction.
