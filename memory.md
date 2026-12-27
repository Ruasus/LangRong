# LangRong — project memory

## 1. Design latitude
- Legacy code is evidence of behavior and requirements, not a blueprint.
- Keep accepted architecture decisions distinct from implementation status and open design questions.
- The project is not in production; prefer clean replacement over preserving weak architecture for compatibility.
- Avoid unnecessary blank lines; keep closely related fields together.

## 2. Core architecture
- `LRCore` exposes managers such as `LRPlayerManager` and `LRServerManager`. `PureCore` holds the managers, `HookManager`, `PureAPIProvider<?> `, and `PureEventBus<?> `.
- `LRPluginBootstrap`: `getType`, `getVersion`, `isPluginEnabled(String)`, `getDataDirectory`, `getPluginLogger`, `getResourceStream`.
- Disable must be idempotent. No universal `shutdown()` in a cross-platform contract without a concrete need.
- Core coordinates lifecycle and shutdown for the child plugins it manages; individual plugins must not own cross-plugin lifecycle responsibilities.
- Hub `Common` is justified by shared behavior such as `getPluginName()`. Do not force Paper/Purpur through Bukkit when they need distinct overrides.

### Events and hooks
- `PureEventBus` implements `EventPublisher` and `AutoCloseable`, with plugin subscriptions, hierarchy/cache handling, and `shouldPost`.
- Hook package: `common.internal.global.hook`. Check availability through `bootstrap.isPluginEnabled(...)`.
- `LuckPermsHook` should call `LuckPermsProvider.get()` when used, not cache the provider.

### Player and command design (directions, verify in source)
- Common `Sender` wrapper instead of `LRAudience` for command execution; `CommandDispatcher`/`CommandNode` operate on the invoking caller.
- Final `Sender` contract is open. `LRPlayer getLRPlayer()` returns `null` for non-players; no `Optional` there until the sender design is complete.
- Platform adapters wrap and retain the native source. Keep native types out of the common contract.
- Keep caller identity separate from scheduler context. `LRPlayer` is not a command sender.
- First command API is narrow: `CommandNode.literal(String)`, `CommandNode.permission(String)`.
- `%lr_player_name%` has a Bukkit Player limitation; sender/player/context and MiniMessage design must not assume Bukkit.

## 3. Config resources and file managers
- `provideResources()` is on the plugin contract; entries are exact names or directories. `PureLRPlugin` adds `message.yml`; `PureCore` adds `config.yml` via `StringFormat.concat`.
- `FileDispatcher` creates a manager only when a matching resource exists.
- `PureConfigManager<T>`: `MapManager<String, Snapshot<T>>`, parsing, template sync, load/reload.
- Sync restores missing static keys in template order and preserves/reports extra keys. Dynamic missing keys are not inserted; dynamic extras are not warned.
- `SyncResult` added keys mark dirty. Reject YAML aliases/anchors where required.
- Save via `.tmp` and atomic move where supported. Directory load uses relative paths without extension, ignores temp/backup files, backs up/restores corrupt or empty results.
- Failure type: `FileAccessException`.
- Config managers/templates and persistent application-data storage are separate concerns. Each INTER selects its own storage method and connection settings from its own config. Core owns shared SQL connection pools and pool configuration.

## 4. Storage

### Accepted architecture decisions
- Each INTER/CHILD owns an independent `Storage` instance/backend. Do not share a `Storage` facade, schema, repository, or backend runtime between plugins.
- Each INTER chooses its own `Method.Type` and connection settings. FILE/EMBEDDED backends store `storage.<suffix>` directly under that INTER's user data directory.
- Users who directly modify SQL data or storage files do so at their own risk and accept all resulting consequences; LangRong code has no obligation to detect or repair damage caused by those edits.
- Core centrally owns SQL connection pools and their lifecycle. Reuse a pool only when the full effective connection configuration matches; different methods or connection settings require distinct pools.
- A Hikari pool contains multiple physical JDBC connections. INTERs borrow connections through their own SQL storage; they do not own or close shared pools.
- `ConnectionKey` identifies effective connection configuration: method/driver, JDBC URL, username, password identity (never log plaintext), and relevant connection parameters. Exclude `table_prefix` because it does not affect the connection.
- Pool configuration belongs only in Core config. INTER config contains its storage method and backend data settings; no `use_core_storage`, `use_core_connection`, or per-INTER pool configuration.
- Core owns pool creation, reuse, reference counting, release, and shutdown. `PoolEntry` contains `HikariDataSource` and an `int references` count. Acquire increments; release decrements; when the count reaches zero, close and remove the pool. Synchronize acquire/release to prevent races. Do not track plugin sets or scan/count consumers.
- Each INTER holds a stable `StorageHandle`. Hot-swap creates and validates the replacement first, then atomically replaces the active backend. If creation fails, keep the old backend. Drain in-flight operations before closing the old backend and releasing its pool. Do not migrate data implicitly.
- Core tracks active INTER storage handles and shared pools. On INTER disable, release its storage and decrement the pool reference count. On Core shutdown, release all remaining storage and pools.
- Reconcile on config reload and plugin lifecycle changes; do not use polling. No provider means no storage creation for that method.
- `StorageManager` orchestrates creation, reconciliation, hot-swap, release, and lifecycle. `StorageProviderRegistry` maps `Method.Type` to `StorageProvider`. `StorageRegistry` maps `LRPlugin` to `StorageHandle`. `ConnectionPoolRegistry` maps `ConnectionKey` to `PoolEntry`.
- `StorageFactory` provider functions receive `(LRPlugin, ConfigReader)`, and `create` receives `(Method.Type, LRPlugin, ConfigReader)`. The owning plugin context is required by file backends to resolve that plugin's data directory; SQL providers may ignore it. The factory is not bound to one INTER's config.
- Repository operations must provide atomic insert-if-absent, upsert, and conditional update on every backend.
- Schema evolution uses explicit, ordered, versioned migrations. Never infer destructive changes, conversions, renames, or transformations.
- MessageBus is independent of the repository abstraction. It may use Core-managed pool resources, but owns reconnect, subscriptions, dedicated connections, reload, and shutdown behavior, coordinated by Core.
- `Method.Type` remains the built-in backend identifier. Add enum values for new built-in methods rather than introducing a second identifier type without a demonstrated need.
- Built-in file methods are JSON and YAML; embedded methods are H2 and SQLite; relational methods are MariaDB, MySQL, and PostgreSQL.
- Provider registration is centralized in Core's internal registry. Do not expose internal storage registries to 3RD. A public provider SPI for 3RD is deferred and requires an explicit API design.

### Implementation targets and open details
- Keep each INTER's storage/schema/repository ownership isolated. Cross-INTER access goes through the owning plugin's API/service; no cross-INTER transactions.
- Unregister releases only that INTER's in-memory registrations/resources; it never deletes persisted data.
- No storage-specific `switch`, `instanceof`, or unwrap escapes in common orchestration.
- Calls may be synchronous if callers schedule them off the main thread. Do not assume storage and platform executors are the same.
- `Schema.Column` uses `Class<?>`; SQL and file/document type mapping remain in `internal`.
- `Schema.Key(List<Object>)` represents multiple key values at the contract level. Composite-key support must be verified per backend; do not claim universal support until implementations enforce it.
- The current SQL connection factories connect directly to the configured database URL. Database creation/provisioning policy is not yet designed.
- `Migration` remains a design area: the current `Schema`/`Repository` contracts do not expose migration/version operations.
- Exact schema preparation and runtime replacement APIs are not finalized. Preserve per-INTER backend ownership, Core-managed shared SQL pools, and reference-counted pool lifecycle while those details are designed.

### Comparison with LuckPerms
- LuckPerms `StorageFactory` is useful as a reference for provider creation and runtime lifecycle, not as a mandate to share one backend across INTERs.
- LangRong gives each INTER its own storage/backend while Core shares only matching SQL connection pools. Do not introduce a process-wide shared `Storage` facade or shared schemas/repositories.

### Current implementation state
- `LRPlugin.getStorage()` returns `Optional<Storage>`; `PureLRPlugin` reads `config.yml: storage.method` and requests storage from Core.
- `PureLRPlugin.enable()` requests storage after `onPreEnable()` and before `onPostEnable()`. Disable releases the plugin's storage.
- Config reload reconciles storage only when `config.yml` is reloaded. Reconciliation waits until the plugin is enabled and can acquire Core's manager when storage was not previously configured.
- `PureCore` owns `StorageFactory` and `StorageManager`, exposes the manager through `PureAPIProvider`, registers SQL plus JSON/YAML providers before registering its API, and closes storage on Core shutdown.
- `StorageManager` passes the owning `LRPlugin` through `open`, `replace`, and `reconcile` into `StorageFactory.create`. `StorageHandle` keeps a stable facade while the backend is replaced. Missing providers return `Optional.empty()`.
- `StorageFactory` supports provider registration by `Method.Type` and stores plugin-aware `BiFunction<LRPlugin, ConfigReader, Storage>` providers.
- `StorageManager` owns active plugin handles and the Core-managed `ConnectionPoolRegistry`. Matching SQL connection configurations reuse a pool through reference counting.
- `SQLStorage` and `SQLRepository` provide the SQL storage and repository implementation. Core registers H2, SQLite, MariaDB, MySQL, and PostgreSQL providers.
- `FileStorageProviders` registers JSON and YAML. `JSONStorage`/`YAMLStorage` implement `Storage`; their repository implementations provide find, find-all, insert-if-absent, upsert, conditional update, and delete.
- `JSONFile`/`YAMLFile` are initialized lazily on the first schema registration, so creating a storage handle in the synchronous plugin-enable lifecycle does not read the data file. File access and repository operations still need to be invoked on an appropriate non-main thread by callers.
- `PureCore.registerStorageProviders` remains an extension hook for additional providers; built-in providers are registered in `onPreEnable()`.

## 5. Legacy evidence (`d7282fb`)
- Root: static Hikari pool in `CoreRDBMS`, one per process. Auth, Discord, Vanish extended shared `lr_players`/`lr_servers`; ownership and migration were ambiguous.
- Root operations: Auth conditional update then insert-ignore; Vanish upsert; Discord player/server metadata; Core server data and SQL message polling. Auth SQL async.
- `another`: `Database`, static `SQL`, read/write locks, closed enum/switch, `PollingMessageBus`, `PostgresMessageBus` dedicated `LISTEN` connection. Its `ServerRepository` was not shown wired into runtime. Reuse build-then-publish only.
- Key paths: `Core/Common/.../common/managers/{CoreRDBMS,CoreMessenger}.java`; `another/Core/Common/.../external/{storage,messaging}/`.

## 6. Scheduling
- Current source: `SchedulerAdapter` (`async`, `executeAsync`).
- Reference: LuckPerms `6505d454` `SchedulerAdapter` and Bukkit/Folia/Bungee implementations; sync work dispatches by context, falling back to async.
- Direction: one common abstraction from bootstrap, platform implementations, context-aware dispatch.
- No `LRLocation` solely for scheduling. Do not assume Storage and platform executors are the same.
