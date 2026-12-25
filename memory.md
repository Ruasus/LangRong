# LangRong — project memory

## 1. Design latitude
- Legacy code is evidence of behavior and requirements, not a blueprint.
- Keep accepted architecture decisions distinct from implementation status and open design questions.
- The project is not in production; prefer clean replacement over preserving weak architecture for compatibility.
- Avoid unnecessary blank lines; keep closely related fields together.

## 2. Core architecture
- `LRCore` exposes managers such as `LRPlayerManager` and `LRServerManager`. `PureCore` holds the managers, `HookManager`, `PureAPIProvider<?>`, and `PureEventBus<?>`.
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
- Config managers/templates and persistent application-data storage are separate concerns. Storage method and credentials are read from Core's config through `ConfigReader` in `external.plugin.config`; do not select a different storage method or connection configuration per INTER.

## 4. Storage

### Accepted architecture decisions
- There is one active `Storage` instance/backend for the process, created and owned by Core. All INTER/CHILD plugins use this same instance; do not create a separate `Storage` facade or backend runtime per INTER.
- `Storage` contracts live in `Core/Common/external/storage` for INTER/CHILD. The concrete backend, provider registry, and lifecycle live in `Core/Common/internal`. Do not expose these contracts through `Core/API` to 3RD.
- Core reads the storage method and its credentials/settings once from Core's own config, selects one `Method.Type`, and creates one active `Storage` through `StorageFactory`. Every INTER/CHILD uses that same method and configuration. Per-INTER backend selection, per-INTER SQL credentials, and simultaneous backend types are not part of this design.
- The shared `Storage` uses maps keyed by `LRPlugin` to keep each plugin's registrations, schemas/repositories, and plugin-owned resources isolated. Keep the current map-based ownership model; registration identifies the owning plugin, e.g. `storage.register(plugin, schema)`, and unregister releases only that plugin's in-memory state.
- Each INTER owns its schemas/tables and must not query or modify another INTER's schemas. Cross-INTER access goes through the owning plugin's API/service; no cross-INTER transactions.
- FILE backends maintain one file per registering plugin, named `storage.<suffix>` directly under that plugin's user data directory. The shared backend maps each `LRPlugin` to its file holder; do not create extra storage files or move the path.
- For SQL, the one Core-owned `SQLStorage` runtime owns one shared Hikari pool for the selected process-wide connection configuration. All plugin registrations use that runtime and borrow/return their own connections. Do not create a pool per INTER.
- Core owns creation, replacement, and shutdown of the shared `Storage` runtime. The active SQL backend may own its `HikariDataSource` as a resource of that single runtime; individual INTERs must not close it.
- Repository operations must provide atomic insert-if-absent, upsert, and conditional update on every backend.
- Schema evolution uses explicit, ordered, versioned migrations. Never infer destructive changes, conversions, renames, or transformations.
- Changing the process-wide backend does not implicitly copy data. Data transfer needs an explicit migration/import.
- MessageBus is independent of the repository abstraction. It may use Core storage resources, but owns its reconnect, subscriptions, dedicated connections, reload, and shutdown behavior, coordinated by Core.
- `Method.Type` remains the built-in backend identifier. Add enum values for new built-in methods rather than introducing a second identifier type without a demonstrated need.
- Provider registration is centralized in Core's internal registry. Providers construct the selected backend; the registry is not an INTER-specific backend selector.
- Do not grant 3RD access to the internal storage registry by implication. A separate public provider SPI for 3RD is deferred and requires an explicit API design.

### Implementation targets and open details
- Keep the map keyed by `LRPlugin` as the boundary for plugin-owned storage state. Do not add a second per-plugin `Storage` instance or backend-selection layer.
- Unregister never deletes persisted data; it only releases the plugin's in-memory registrations/resources.
- If the process-wide backend is replaced, build and validate the candidate first, prepare all registered plugin schemas, publish atomically, drain the old generation, and close its resources. On failure, keep the old runtime active. Persisted data is not moved automatically.
- No storage-specific `switch`, `instanceof`, or unwrap escapes in common orchestration.
- Calls may be synchronous if callers schedule them off the main thread. Do not assume storage and platform executors are the same.
- `Schema.Column` uses `Class<?>`; SQL and file/document type mapping remain in `internal`.
- `Schema.Key(List<Object>)` represents multiple key values at the contract level. Composite-key support must be verified per backend; do not claim universal support until implementations enforce it.
- The current SQL connection factories connect directly to the configured database URL. Database creation/provisioning policy is not yet designed.
- `Migration` remains a design area: the current `Schema`/`Repository` contracts do not expose migration/version operations.
- Exact schema preparation and runtime replacement APIs are not finalized. Preserve the single-runtime and plugin-keyed map ownership decisions above while those details are designed.

### Comparison with LuckPerms
- LuckPerms `StorageFactory` is useful as a reference for provider creation and runtime lifecycle, not as a mandate to split storage by INTER.
- LangRong uses one process-wide backend/runtime and a shared `Storage` instance with plugin-keyed maps. Do not introduce per-INTER facades, per-INTER backend settings, or simultaneous backend runtimes.

### Current source state (HEAD c72bd27cf9d0ca6c0294bae9fb132bd95f145a4e)
- `external/storage` contains `Method`, `StorageException`, `Schema`, `Repository`, `Storage`, and `StorageFactory` contracts.
- `Storage` already exposes `register(LRPlugin, Schema)` and `unregister(LRPlugin)`, matching the plugin-keyed map model.
- `StorageFactory` exposes `register(Method.Type, Function<ConfigReader, Storage>)` and no-argument `create()`. `ImplStorageFactory` is bound to an `LRPlugin` and reads `storage.method` from that plugin's YAML config; it should be bound to Core, not to each INTER. No call site, provider registration, or `PureCore` wiring exists yet.
- `JSONFile` and `YAMLFile` provide file load/save holders. `JSONStorage` and `YAMLStorage` already map multiple `LRPlugin` instances to file holders, consistent with the shared backend/map design; they are not yet complete implementations of the `Storage` contract.
- `SQLStorage` currently constructs and closes its own `HikariDataSource`. This is suitable as the resource owner of the single Core-owned SQL runtime, but it must not be instantiated per INTER.
- `SQLConnectionFactory` and per-backend connection factories create `HikariConfig` from `ConfigReader`. Dialects exist for H2, SQLite, MariaDB, MySQL, and PostgreSQL.
- `PureCore` currently has no storage creation, provider registration, or storage shutdown wiring.
- No complete concrete `Storage`/`Repository` backend implementation is present in the tracked source at this HEAD. Do not rely on older source-state notes that mentioned a MariaDB storage/repository implementation.

## 5. Legacy evidence (`d7282fb`)
- Root: static Hikari pool in `CoreRDBMS`, one per process. Auth, Discord, Vanish extended shared `lr_players`/`lr_servers`; ownership and migration were ambiguous.
- Root operations: Auth conditional update then insert-ignore; Vanish upsert; Discord player/server metadata; Core server data and SQL message polling. Auth SQL async.
- `another`: `Database`, static `SQL`, read/write locks, closed enum/switch, `PollingMessageBus`, `PostgresMessageBus` dedicated `LISTEN` connection. Its `ServerRepository` was not shown wired into runtime. Reuse build-then-publish only.
- Key paths: `Core/Common/.../common/managers/{CoreRDBMS,CoreMessenger}.java`; `another/Core/Common/.../external/{storage,messaging}/`.

## 6. Scheduling
- Current source: `SchedulerAdapter` (`async`, `executeAsync`), `SchedulerTask` (`cancel`).
- Reference: LuckPerms `6505d454` `SchedulerAdapter` and Bukkit/Folia/Bungee implementations; sync work dispatches by context, falling back to async.
- Direction: one common abstraction from bootstrap, platform implementations, context-aware dispatch.
- No `LRLocation` solely for scheduling. Do not assume Storage and platform executors are the same.
