# LangRong memory

## Core/Common/external/storage/file
- HEAD 2ba8f8c.
- `FileManager`: `getExtension()`, default `provideDefaultResources()`.
- `PureFileManager<T>` extends `MapManager<String, T>` implements `FileManager`; has abstract `parse(Reader)` and `write(Writer, T)`, private `read(Path)`.
- `YAMLManager` is `PureFileManager<MappingNode>`; `JSONManager` is `PureFileManager<JsonObject>`. Both implement `parse` and `write`.
- `parse`: corrupt gives `null`, I/O failure throws `IOException`.

## Decisions
- Design comments are the spec.
- Write order: `sync`, `load(Path)`, `reload`.
- Atomic write (temp file, rename) and `Backup` go in a later concrete method, not in `write`.
- I/O failures use `FileAccessException`; parse corruption returns `null` and triggers backup.
