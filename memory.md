# LangRong — source state at HEAD `c2a29af`

## Plugin lifecycle
- `LRPlugin` exposes plugin metadata, bootstrap, `FileDispatcher`, lifecycle methods, `provideResources()`, and `provideDynamicKeys()`.
- `PureLRPlugin<B>` stores its bootstrap and a volatile `FileDispatcher`. `load()` constructs the dispatcher before `onPreLoad()` / `onPostLoad()`; a `FileAccessException` becomes `IllegalStateException("Failed to initialize file dispatcher")`. The dispatcher getter returns `null` before loading.
- `PureLRPlugin.provideResources()` returns a mutable list initially containing `message.yml`. `PureCore.provideResources()` appends `config.yml` using `Strings.concat`.
- `PureCore` owns the current player manager, server manager, hook manager, API provider, and event bus. Its resource override is the only Core-specific resource extension currently present.

## File management
- `FileDispatcher` currently creates JSON and YAML managers only. Its volatile manager fields are `null` when that format has no loaded entries.
- `reload(null)` processes all resources declared by the plugin; a supplied list selects file names relative to the data directory and includes extensions. It copies missing bundled resources, loads selected files into both managers, removes entries for deleted files, and nulls empty managers.
- Bundled resources are individual file names. Directory resource discovery is not implemented.
- `FileManager` declares only `getExtension()`.
- `PureFileManager<T>` extends `MapManager<String, Snapshot<T>>`. JSON and YAML managers use constructor `(LRPlugin, List<Path>)`. Keys are data-directory-relative paths without the extension.
- `Snapshot<R>` stores the parsed root and an immutable map of dot-separated scalar paths to values. `get(file, path, type, fallback)` reads this snapshot and returns the fallback for missing values or type mismatches; mismatches are logged severe.
- Public operations: `load(Path)`, `load(List<Path>)`, `reload()`, and typed `get(...)`. Format implementations provide `parse`, `sync`, `write`, and `leaves`.
- Loading synchronizes files with bundled templates when available. Missing non-dynamic keys are inserted; extra non-dynamic keys are logged but retained. JSON arrays/null and non-scalar YAML nodes are not exposed as leaf values. YAML parsing rejects aliases and anchors.
- Corrupted or empty files are backed up with the `broken` suffix and restored from the previous in-memory snapshot or bundled template when available. I/O failures are wrapped in `FileAccessException("Failed to load files", cause)`.
- Saving writes a sibling `.tmp` file and moves it with `ATOMIC_MOVE`. `Backup` provides timestamped backup paths.

## Managers and utilities
- `MapManager<K,V>` uses a final `ConcurrentHashMap` and provides put/putAll/remove/removeIf/get/contains/size/isEmpty/getAll.
- `SetManager<I>` uses a concurrent key set and provides add/remove/contains/size/isEmpty/getAll.
- `Strings` currently provides `formatPing`, `concat(List<String>, String...)`, `lower`, and `upper`.

## Storage API currently in source
- `Method.Type.Category` contains `EMBEDDED`, `FILE`, and `RELATIONAL`.
- Supported method enum values: H2, SQLITE, JSON, HOCON, YAML, TOML, MARIADB, MYSQL, POSTGRESQL.
- `Schema<K,V>` is a record containing `name`, `keyName`, `keyType`, immutable `fields`, and `Codec<V>`. `Schema.Type` contains BOOLEAN, INT, LONG, STRING, UUID.
- `Repository<K,V>` declares delete, find, findAll, save, and saveIfAbsent.
- `Storage` declares close and `repository(Schema<K,V>)`.
- `Settings` is sealed and has `Embedded(type,prefix,params)`, `Local(type)`, and `Relational(type,address,username,password,database,prefix,params,maxPoolSize,minIdle,connectionTimeout,idleTimeout,maxLifetime)`.
- `StorageException` is a runtime exception with a message-and-cause constructor.
- `Dialect` currently implements `Method` and declares only `getType()`, `provideDriver()`, and `quote(identifier)`. Its constructor registers one JDBC driver per dialect class. H2, SQLite, MariaDB, MySQL, and PostgreSQL classes provide their method type, driver, and identifier quoting.
- There is currently no `StorageManager`, `SQLManager`, `FileStorage`, or concrete `Storage` / `Repository` implementation in source. No SQL schema creation, CRUD, type mapping, upsert, or connection-pool implementation is present.

## Current Core server model
- `CoreServerRecord` is a record of `id`, `display`, and `maxPlayers`.
- It declares `SCHEMA` named `servers`, keyed by string `id`, with `display: STRING` and `max_players: INT`, and a private codec that maps records to/from row maps.
- `PureCore` currently instantiates `ImplLRServerManager` and `ImplLRPlayerManager`; the server record schema is not shown wired to a storage repository.

## Repository workflow
- Repository: `Ruasus/LangRong`; active branch: `main`.
- Treat each requested change as a separate transaction. Fetch current HEAD and inspect only affected files before each task.
- Do not add methods or modify files outside the explicitly approved scope.
- Push only with explicit authorization; a prompt beginning with `push:` is authorization.
