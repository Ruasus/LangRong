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
- Config managers/templates and persistent application-data storage are separate concerns. Storage configuration is read from the owning INTER's config through `ConfigReader` in `external.plugin.config`; do not add a separate config entry point without need.

## 4. Storage

### Accepted architecture decisions
- Each INTER owns exactly one plugin-scoped `Storage` instance. Do not share the `Storage` facade/repository cache between INTER plugins.
- `Storage` contracts live in `Core/Common/external/storage` for INTER/CHILD. Runtime, provider registry, shared resources, and lifecycle orchestration live in `Core/Common/internal`. Do not expose these contracts through `Core/API` to 3RD.
- Core owns storage creation and lifecycle. It creates/provides a separate `Storage` facade for each INTER and coordinates release when that INTER is disabled. An INTER uses only its own facade and schemas.
- Each INTER's own configuration selects its backend method and backend credentials/settings. Storage settings are not process-wide Core settings.
- Core shares underlying backend resources when their effective connection configuration is equivalent. For SQL, INTER facades using the same database connection configuration share a Core-owned Hikari pool/runtime; materially different connection configurations use distinct runtimes/pools. Do not create one pool per INTER when it can safely be shared, and do not force unrelated configurations into one pool.
- Core owns SQL pool creation, reuse, reference/lifecycle tracking, replacement, and shutdown. A plugin-scoped SQL `Storage` uses an injected Core-managed runtime; it must not create or close the shared `HikariDataSource` itself. Each SQL operation borrows and returns its own connection.
- FILE backends keep each INTER's data isolated in one file named `storage.<suffix>` directly under that plugin's user data directory. Do not create extra storage files or move the path.
- Schema/table ownership is per INTER. One INTER must not query or modify another INTER's schemas. Cross-INTER access goes through the owning plugin's API/service; no cross-INTER transactions.
- The plugin-scoped `Storage` API should not require passing `LRPlugin` to each schema registration/unregistration operation; plugin identity belongs to the facade's creation scope. Exact release/close method shape remains an implementation detail.
- Repository operations must provide atomic insert-if-absent, upsert, and conditional update on every backend.
- Schema evolution uses explicit, ordered, versioned migrations. Never infer destructive changes, conversions, renames, or transformations.
- Switching an INTER's backend does not implicitly copy data. Backend changes require an explicit migration/import when data must be retained.
- MessageBus is independent of the repository abstraction. It may use Core-managed connection resources, but owns its reconnect, subscriptions, dedicated connections, reload, and shutdown behavior, coordinated by Core.
- `Method.Type` remains the built-in backend identifier. Add enum values for new built-in methods rather than introducing a second identifier type without a demonstrated need.
- Provider registration is centralized in Core's internal registry; providers create plugin-scoped facades and acquire shared resources through Core. The exact provider/factory class layout is not fixed.
- Do not grant 3RD access to the internal storage registry by implication. A separate public provider SPI for 3RD is deferred and requires an explicit API design.

### Implementation targets and open details
- Keep the per-INTER facade separate from the Core-managed backend runtime. A `StorageManager`-style coordinator is justified if Core needs to create, track, or release these facades; do not add another orchestration layer without that need.
- Releasing an INTER facade must clear its in-memory schema/repository state and release its runtime reference without deleting persisted data or closing a runtime still used by another INTER.
- A runtime replacement should build and validate the candidate first, prepare the affected INTER schemas, publish atomically, drain the old generation, and close its resources only after no facade is using it. On failure, keep the old runtime active.
- No storage-specific `switch`, `instanceof`, or unwrap escapes in common orchestration.
- Calls may be synchronous if callers schedule them off the main thread. Do not assume storage and platform executors are the same.
- `Schema.Column` uses `Class<?>`; SQL and file/document type mapping remain in `internal`.
- `Schema.Key(List<Object>)` can represent multiple key values at the contract level. Composite-key support must be verified per backend; do not claim universal support until implementations enforce it.
- The current SQL connection factories connect directly to the configured database URL. Database creation/provisioning policy is not yet designed.
- `Migration` remains a design area: the current `Schema`/`Repository` contracts do not expose migration/version operations.
- Exact facade release semantics, runtime cache key/equality rules, provider registration path, and hot-swap API are not finalized. Preserve the ownership decisions above while those details are designed.

### Comparison with LuckPerms
- LuckPerms `StorageFactory` is useful as a reference for provider creation and runtime lifecycle, not as a blueprint for LangRong's ownership model.
- LangRong has per-INTER schema/repository scopes with Core-managed shared backend resources. Do not reintroduce a single multi-tenant `Storage` facade or a single process-wide connection configuration merely to mirror another project.

### Current source state (HEAD 9522716d3545535f7e10ce9ddb330277163ad456)
- `external/storage` contains `Method`, `StorageException`, `Schema`, `Repository`, `Storage`, and `StorageFactory` contracts.
- `Storage` still exposes `register(LRPlugin, Schema)` and `unregister(LRPlugin)`; this is not yet aligned with the accepted per-INTER facade scope.
- `StorageFactory` currently exposes `register(Method.Type, Function<ConfigReader, Storage>)` and no-argument `create()`. `ImplStorageFactory` is bound to one `LRPlugin`, reads `storage.method` from that plugin's YAML config, and resolves a provider. No call site, provider registration, or `PureCore` wiring exists yet.
- `JSONFile` and `YAMLFile` provide file load/save holders. `JSONStorage` and `YAMLStorage` currently map multiple `LRPlugin` instances to file holders; they are not yet complete plugin-scoped implementations of the `Storage` contract.
- `SQLStorage` currently constructs and closes its own `HikariDataSource`, which conflicts with the accepted Core-owned shared-runtime design.
- `SQLConnectionFactory` and per-backend connection factories create `HikariConfig` from `ConfigReader`. Dialects exist for H2, SQLite, MariaDB, MySQL, and PostgreSQL.
- `PureCore` currently has no storage facade creation, injection, runtime ownership, or storage shutdown wiring.
- No complete concrete `Storage`/`Repository` backend implementation is present in the tracked source at this HEAD. Do not rely on the older source-state notes that mentioned a MariaDB storage/repository implementation.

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
