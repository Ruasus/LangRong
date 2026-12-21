## Core/Common/external/plugin
- `LRPlugin` declares `FileDispatcher getFileDispatcher()`. `PureLRPlugin<B>` holds a `volatile FileDispatcher fileDispatcher`; `load()` creates it with `new FileDispatcher(this)` before `onPreLoad()` and `onPostLoad()`, wrapping `FileAccessException` as `IllegalStateException("Failed to initialize file dispatcher")`. `getFileDispatcher()` is final and returns `null` before `load()`. Bootstraps call `plugin.load()` without catching, so the exception reaches the platform, and `onDisable` still calls `plugin.disable()` afterwards (hooks must tolerate an unloaded plugin).
- `LRPlugin.provideResources()` returns `List<String>` of bundled resource names. `PureLRPlugin` returns `List.of("message.yml")`; `PureCore` appends `config.yml` with `Strings.concat(List<String>, String...)`. No CHILD overrides it yet, so bundled CHILD `config.yml` files are not copied to the data directory.

## Core/Common/external/model/manager
- `MapManager<K, V>` stores its objects in a `final` map backed by `ConcurrentHashMap`; `removeIf(Predicate<? super K>)` removes mappings whose keys match the predicate.
- `SetManager<I>` stores its objects in a `final` concurrent key set. Neither manager has a `replaceAll` method.

## Core/Common/external/storage — current state at HEAD `8604c20`
- `Method.Type.Category`: `EMBEDDED`, `FILE`, `RELATIONAL`. Methods: H2, SQLITE, JSON, HOCON, YAML, TOML, MARIADB, MYSQL, POSTGRESQL. DOCUMENT and MONGODB are intentionally unsupported.
- `Schema<K,V>` is a record: `name`, `keyName`, `keyType`, immutable `fields`, and `Codec<V>`. `Schema.Type`: BOOLEAN, INT, LONG, STRING, UUID. `Field(name,type)`.
- `Repository<K,V>`: `delete`, `find`, `findAll`, `save`, `saveIfAbsent`.
- `Storage`: `close()` and `repository(Schema<K,V>)`. It represents one opened backend instance.
- `Settings` is sealed with `Embedded(type,prefix,params)`, `Local(type)`, and `Relational(type,address,username,password,database,prefix,params,maxPoolSize,minIdle,connectionTimeout,idleTimeout,maxLifetime)`. No Document variant.
- `Dialect` currently provides `getType()`, `provideDriver()`, `quote()`, and helpers `join()`/ `placeholders()`. It also declares `columnType(Schema.Type)`, `insertIfAbsent(...)`, `upsert(...)`, and `url(Settings.Embedded,Path)`; these four currently throw `UnsupportedOperationException` pending dialect implementations.
- `StorageManager`, `SQLManager`, and `FileStorage` are not currently present. No concrete `Storage` implementation exists yet.

## Decisions (storage lifecycle and repository creation)
- Opening a Storage/backend is schema-agnostic. It validates and opens the backend only; it does not register, preload, or create schemas.
- `StorageManager.makeIfChanged()` only compares settings and replaces the active Storage when backend settings change. It does not create, cache, migrate, or manage schemas/repositories.
- Each Storage instance caches Repository instances by schema name using get-or-make semantics (e.g. `computeIfAbsent`). First `repository(schema)` request on that instance creates/verifies the corresponding table or file section using the supplied schema. For SQL, this means `CREATE TABLE IF NOT EXISTS` plus adding missing columns from `Schema.fields()`; FILE ensures its shared storage file/section exists. A newly swapped Storage has a fresh empty repository cache, so its first request for any schema performs this creation/verification automatically.
- No separate pre-creation or schema-registration phase in Storage/StorageManager.
- Core owns the StorageManager. CHILD plugins do not access Storage or Repository directly; they call Core-owned internal APIs/managers (e.g. ServerManager, PlayerManager), like existing Core player/server manager access. Those domain managers own their Repository usage and data-loading policy.
- Small finite domains such as servers should bulk-load into the manager cache at initialization (LuckPerms groups/tracks pattern). Large domains such as players should load by key on demand (LuckPerms users pattern). This policy belongs to the domain manager, not Storage.
- Decide whether a domain manager retains a Repository or reacquires it from real usage/demo code; do not assume a cache/handle design before that usage exists.
- The previous memory description of `makeIfChanged()` managing schemas/repositories was incorrect and is superseded by these decisions.

## Decisions (storage, general)
- INTER plugins other than Core and all CHILD plugins use Core's storage and backend. Only Core owns a `StorageManager` and the `storage` config block. Sharing domain functionality with CHILD belongs in `Core/.../external` (internal-only), not `Plugin/API`.
- One table/file section/collection per plugin domain, named by the plugin's own convention (for example `auth_players`, `vanish_players`, `discord_servers`); SQL prepends `table_prefix`. Duplicate schema names within one Storage instance are an error.
- Callers do not write SQL. Dialects own quoting, upsert, type mapping and table creation. UUID keys/fields use two BIGINT columns (`<name>_most`, `<name>_least`) for SQL; FILE stores UUID values natively as strings.
- SQL messaging/polling is not part of storage; it needs its own MessageBus design.
- `SQLManager.export()` is not planned; physical backups belong to `mysqldump`/`pg_dump` or file copies for H2/SQLite. Cross-backend migration uses domain-level JSON export (LuckPerms `/lp export` pattern).
- LuckPerms reference: groups/tracks are bulk-loaded into manager caches; users are loaded on demand. Use this as the domain-manager caching precedent, not as a reason for Storage to preload schemas.

## Core/Common/external/storage/file
- `FileManager` declares only `getExtension()`. `PureFileManager<T>` extends `MapManager<String, PureFileManager.Snapshot<T>>` and implements `FileManager`; `JSONManager` and `YAMLManager` extend it with constructor `(LRPlugin, List<Path> files)`. Map keys are data-directory-relative paths without extension (`config.yml` → `config`).
- `Snapshot<R>(R root, Map<String, Object> leaves)`: `root` is the parsed tree; `leaves` is an immutable map of dot-separated paths to scalar values, built once after `sync`. `get(file, path, type, fallback)` reads only `leaves`, returns the fallback for absent files/keys or type mismatches and logs severe on a mismatch.
- Public: `load(Path)`, `load(List<Path>)` (final), `reload()`, `get(...)`, `Snapshot`, `SyncResult(added, extra)`. Abstract: `parse(Reader)`, `sync(T, T, Set<String>)`, `write(Writer, T)`, `leaves(T)`. `JSONManager.leaves` skips arrays and JSON null; `YAMLManager.leaves` resolves scalars through a private `ScalarConstructor extends SafeConstructor`.
- `FileAccessException extends IOException`; loading wraps `IOException` once as `Failed to load files`.
- `FileDispatcher(LRPlugin)` holds JSON and YAML managers in volatile fields that are `null` when a manager holds no entries; the constructor calls `reload(null)` and throws `FileAccessException`. `reload(List<String> names)` is synchronized: `null` reloads all declared resource files, an empty list reloads nothing; names are data-directory-relative file paths with extensions; it copies missing bundled resources through `LRPluginBootstrap.getResourceStream(String)`, loads the selected files into both managers, removes entries whose files are gone, then nulls any empty manager. Callers read the getter each time.
- Bundled resources are individual file names only; directories are not supported because the bootstrap has no resource listing API.
- This config-sync machinery (`sync`, template diff, comment preservation) is config-specific, not the mechanism planned for FILE-category `Schema` data storage (see below).

## Decisions (file manager)
- Loading: a file loads directly; a directory loads recursively; empty directories are not stored; a file and a same-named directory don't collide. Hot-swap per key: each loaded file is `put` as a new `Snapshot`; a later I/O failure leaves earlier keys updated. `reload()` removes entries whose files no longer exist and keeps in-memory entries during loading so corrupted files restore from `previous.root()`.
- Bundled template names include their extension. Files without templates are read without sync. `sync()` keeps user key order, inserts missing keys after the preceding template key, warns on extra keys (never deleted), skips dynamic paths, treats lists as leaves, and preserves YAML comments where the library allows. Added keys log at info, extra keys at warn; dirty results are saved.
- Type mismatch: log severe, use the template default, do not disable the plugin. Corrupted files (including empty): `read` returns `null`, `load` backs the file up as `broken`, then restores it from memory or the bundled template, or skips it when neither exists; the plugin stays enabled. I/O failures raise `FileAccessException` and disable the plugin.
- `read` and `save` throw raw `IOException`. `save` writes sibling `<file>.tmp` then `ATOMIC_MOVE`, does not create parent directories, deletes the temp file on failure and rethrows the original exception. The timestamp-based `Backup` is reused; no key-rename migration.
- Dynamic-key exclusions: `Map<String, Set<String>>` keyed by data-directory-relative file path with extension; the single check is `PureFileManager.isDynamic(Set<String>, String)`.
- Leaf snapshots are built eagerly at `put` time in the same record as the tree; no Caffeine. A shared cached-property abstraction is deferred until a second derived-data use exists.
- No special handling for encoding variants, symlinks, non-regular files yet.

## Config (Core)
- `config.yml` template: `storage.method` (`"MARIADB"`), `storage.data.address` (`"localhost:3306"`, host or `host:port`), `username`, `password`, `database`, `table_prefix`, `params`, and `pool.*` (`maximum_pool_size`, `minimum_idle`, `connection_timeout`, `idle_timeout`, `max_lifetime`). Port-default per method belongs in the dialect, not in the template (a new method, unauthorized).
- Reads per category (as designed pre-revert, to be reinstated without `Document`): RELATIONAL uses `address`, `username`, `password`, `database`, `table_prefix`, `params`, `pool.*`; EMBEDDED only `table_prefix` and `params` (fixed engine file, see below; H2 opens with empty credentials); FILE nothing.

## Decisions (storage, general)
- INTER plugins other than Core and all CHILD plugins use Core's storage and connection; CHILD configs lose `use_core_storage`, `method` and `data`. Only Core owns a `StorageManager` and the `storage` block. Sharing `Repository` and the `Schema` registry with CHILD belongs in `Core/.../external` (internal-only), not `Plugin/API`.
- One table/file section/collection per plugin domain, named by the plugin's own convention (for example `auth_players`, `vanish_players`, `discord_servers`); the SQL layer prepends `table_prefix`. Duplicate `Schema` names are an error at registration. The old shared `lr_players` / `lr_servers` tables with `ADD COLUMN` merging and `DROP PRIMARY KEY` are not carried over.
- Old callers wrote MariaDB-only SQL (backticks, `INSERT IGNORE`, `ON DUPLICATE KEY UPDATE ... VALUES()`, `NOW() - INTERVAL`, `ENGINE=InnoDB`, `CREATE DATABASE ... CHARACTER SET`, `ADD COLUMN IF NOT EXISTS`); in the new design callers do not write SQL and dialects own quoting, upsert, type mapping and table creation. UUID stays as two `BIGINT` columns (`<name>_most`, `<name>_least`) generated by the `Schema` key, for SQL only (see FILE/representative notes below for the non-SQL encoding). Database creation is a per-dialect hook (PostgreSQL has no `CREATE DATABASE IF NOT EXISTS`, so it checks `pg_database`) — not written for any RELATIONAL dialect.
- SQL messaging (`lr_messages`, polling) is not part of storage; it needs its own `MessageBus` design.
- `SQLManager.export()` is not planned; physical backups belong to `mysqldump` / `pg_dump` or a file copy for H2 and SQLite, cross-backend migration to a domain-level JSON export (as LuckPerms `/lp export`).
- Reference: LuckPerms (`StorageImplementation.init()`) runs one explicit lifecycle step per backend at startup — SQL reads a bundled per-dialect `.sql` schema file, filters statements against `listTables()` so only missing tables are created (batch-executed, with a utf8mb4-unsupported fallback that retries as utf8), file's `init()` only `createDirectoriesIfNotExists`. LangRong's own equivalent (pre-revert) was the backend opens independently of schemas. The first `Storage.repository(schema)` request on each Storage instance creates/verifies that schema; see the lifecycle decisions above.
- Design comments are the spec. Source: commit `41a7610` ("Update"), the most recent trailing-comment design block on `PureFileManager.java`'s history.

## Proposed: `servers`/`players` schema representation per category (not committed)
- `servers` `Schema`: `name="servers"`, `keyName="id"`, `keyType=String.class`, `fields=[display:STRING, max_players:INT]`.
- `players` `Schema` (per plugin, e.g. Auth): `name="players"`, `keyName="uuid"`, `keyType=UUID.class`, `fields=[password:STRING]`.
- RELATIONAL, representative MariaDB: table `<prefix>+schema.name()`, key columns `NOT NULL` + `PRIMARY KEY`, `UUID` fields split into two `BIGINT` columns (`<name>_most`/`<name>_least`).
- EMBEDDED, representative H2: identical table shape to RELATIONAL, single fixed-name engine file `<dataDir>/storage` (one physical file holds every schema's table — this fixed name is specific to the H2/SQLite *engine file*, separate from the FILE-category convention below).
- FILE, representative JSON: **single file** `<dataDir>/storage.<suffix>` for the whole plugin (suffix per method: `.json`/`.yaml`/`.hocon`/`.toml`), not one file per schema. Top-level object keyed by schema name; each schema's value is a flat map `id -> fields`. `UUID` keys/fields are stored natively as strings (no two-column split — that split is SQL-specific). Ensuring the file exists (write `{}` once) is the FILE-category analogue of `CREATE TABLE IF NOT EXISTS`, done on first `repository()` call for any schema.

## Proposed: Core `servers` domain layer (not committed)
- No public API for this (`Core/API` gets no `ServerInfo`/`ServerRegistry`) — stays internal only.
- `Core/Common/external/model/server/ServerRecord` — internal value + `Schema.Codec<ServerRecord>`; `ServerSchema` holds the `static final Schema<String, ServerRecord> SCHEMA`.
- `Core/Common/external/server/ServerManager` — internal, plain class (no public port to implement); holds a `MapManager<String, ServerRecord>` cache loaded once from `repository.findAll()` (fires `LRServersLoadedEvent` after), `find`/`findAll`/`exists` plus admin `create/update/delete` (fires `LRServerMetaChangedEvent` on change); gets its `Repository<String, ServerRecord>` from `storageManager.repository(SCHEMA)` — no hand-written SQL/dialect code in this layer. `Core/API/.../events/servers/*` events stay as the only public-facing surface.