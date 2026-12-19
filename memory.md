# LangRong memory

## Core/Common/external/storage/file
- `PureFileManager<T>` extends `MapManager<String, T>` and implements `FileManager`.
- Abstract methods: `parse(Reader)`, `sync(T, T, Set<String>)`, `write(Writer, T)`.
- Public methods: `load(Path)`; nested `public record SyncResult(added, extra)`, where `dirty()` checks `added` only.
- Private methods: `read(Path)`, `save(Path, T)`.
- `YAMLManager` uses `MappingNode`; `JSONManager` uses `JsonObject`. Both implement `parse`, `sync`, and `write`.
- `FileAccessException extends IOException` represents file I/O failures.

## Decisions
- Design comments are the spec.
- `read` and `save` throw raw `IOException`; `load` wraps I/O failures once in `FileAccessException`.
- `save` writes sibling `<file>.tmp`, then uses `ATOMIC_MOVE`; it does not create parent directories. On failure, it deletes the temp file and rethrows the original exception; cleanup failures are suppressed.
- `load(Path)` uses `Files.walk` for files or directories. It accepts only files ending in `getExtension()`.
- File keys and bundled template resource names use the data-directory-relative path with `/` separators and no extension.
- Files without bundled templates are read without sync. Valid files with templates are synced; added keys log at info, extra keys at warn, and dirty results are saved.
- Parse corruption, including empty files, returns `null`. `load` backs up the file as `broken`; it restores from the bundled template or skips the file when no template exists.
- `load` wraps `IOException` and `UncheckedIOException` once in `FileAccessException`.
- `sync` keeps user key order, inserts missing keys after the preceding template key, warns on extra keys, and skips dynamic paths for both.

## Open
- Type mismatch handling is not in `sync` or `load`; decide at key access or `reload`.
- `reload` remains to be designed with `load`.
