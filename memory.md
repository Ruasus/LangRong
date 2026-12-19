# LangRong memory

## Core/Common/external/storage/file
- `YAMLManager` and `JSONManager` implement `sync`.
- `FileManager`: `getExtension()`, default `provideDefaultResources()`.
- `PureFileManager<T>` extends `MapManager<String, T>` implements `FileManager`. Abstract: `parse(Reader)`, `sync(T, T, Set<String>)`, `write(Writer, T)`. Private: `read(Path)`, `save(Path, T)`. Nested `public record SyncResult(added, extra)`; `dirty()` checks `added` only.
- `YAMLManager` uses `MappingNode`; `JSONManager` uses `JsonObject`.
- `parse`: corrupt gives `null`. `read` and `save` throw raw `IOException`; `load` wraps once into `FileAccessException`.
- `FileAccessException extends IOException` is for I/O failure.

## Decisions
- Design comments are the spec.
- Write order: `save(Path, T)`, `load(Path)`, `reload`.
- `save` writes to sibling `<file>.tmp`, then uses `ATOMIC_MOVE`; it does not create parent directories.
- On save failure, delete the temporary file and rethrow the original exception; cleanup failures are suppressed.
- Parse corruption returns `null` and triggers backup via `Backup`.
- `sync` keeps user key order, inserts missing keys after the preceding template key, warns on extra keys, and skips dynamic paths for both.
