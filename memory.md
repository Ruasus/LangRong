# LangRong memory

## Core/Common/external/storage/file
- HEAD 4449efe.
- `FileManager`: `getExtension()`, default `provideDefaultResources()`.
- `PureFileManager<T>` extends `MapManager<String, T>` implements `FileManager`; has abstract `parse(Reader)` and private `read(Path)`.
- `YAMLManager` is `PureFileManager<MappingNode>`; `JSONManager` is `PureFileManager<JsonObject>`.
- Both `parse` done: corrupt gives `null`, I/O failure throws `IOException`.

## Decisions
- Design comments at the bottom of `PureFileManager` are the spec.
- Write order: `write(Writer, T)`, `sync`, `load(Path)`, `reload`.
- Atomic write (temp file, rename) and `Backup` go in a later concrete method, not in `write`.

## Open
- Exception name: `FileCorruptException` or `CorruptedFileException`.
- `write(Writer, T)` awaiting approval.