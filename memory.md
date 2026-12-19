# LangRong memory

## Core/Common/external/storage/file
- YAML and JSON `sync` implementations committed.
- `FileManager`: `getExtension()`, default `provideDefaultResources()`.
- `PureFileManager<T>` extends `MapManager<String, T>` implements `FileManager`. Abstract: `parse(Reader)`, `sync(T, T, Set<String>)`, `write(Writer, T)`. Private `read(Path)`. Nested `public record SyncResult(added, extra)`; `dirty()` checks `added` only.
- `YAMLManager` is `PureFileManager<MappingNode>`; `JSONManager` is `PureFileManager<JsonObject>`.
- `parse`: corrupt gives `null`. I/O failure throws `IOException`.
- `FileAccessException extends IOException` is for I/O failure.

## Decisions
- Design comments are the spec.
- Write order: `load(Path)`, `reload`.
- Atomic write (temp file, rename) and `Backup` go in a later concrete method, not in `write`.
- Parse corruption returns `null` and triggers backup.
- `sync` keeps user key order, inserts missing keys after the preceding template key, warns on extra keys, skips dynamic paths for both.
