# LangRong memory

## Core/Common/external/storage/file
- HEAD 2af07fe.
- `FileManager`: `getExtension()`, default `provideDefaultResources()`.
- `PureFileManager<T>` extends `MapManager<String, T>` implements `FileManager`; abstract `parse(Reader)`, `write(Writer, T)`, and `sync(T, T, Set<String>)`; private `read(Path)`.
- `YAMLManager` is `PureFileManager<MappingNode>`; `JSONManager` is `PureFileManager<JsonObject>`. Both implement `parse` and `write`.
- `SyncResult(List<String> added, List<String> extra)`; `dirty()` checks only `added`.
- `sync` mutates the user tree, inserts missing non-dynamic keys in template order, and preserves extra user keys. Dynamic paths are excluded from insertion.
- `parse`: corrupt gives `null`. I/O failure throws `IOException`.
- `FileAccessException extends IOException` replaces `CorruptedFileException`. Used for I/O failure.

## Decisions
- Design comments are the spec.
- Write order: `sync`, `load(Path)`, `reload`.
- Atomic write (temp file, rename) and `Backup` go in a later concrete method, not in `write`.
- I/O failures use `FileAccessException`; parse corruption returns `null` and triggers backup.
