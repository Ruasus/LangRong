# LangRong memory

## Core/Common/external/storage/file
- HEAD 44b7aea.
- `FileManager`: `getExtension()`, default `provideDefaultResources()`.
- `PureFileManager<T>` extends `MapManager<String, T>` implements `FileManager`; has abstract `parse(Reader)`.
- `YAMLManager` is `PureFileManager<MappingNode>`; `JSONManager` is `PureFileManager<JsonObject>`.
- Both `parse` done: corrupt gives `null`, I/O failure throws `IOException`.

## Decisions
- Design comments are at the bottom of `PureFileManager`. They are the spec.
- Write order: `read`, `write`, `sync`, `load(Path)`, `reload`.

## Open
- Exception name: `FileCorruptException` or `CorruptedFileException`.
- `read(Path)` awaiting approval.