# LangRong — project memory

## 1. Design latitude
- Legacy code is evidence of behavior and requirements, not a blueprint.
- Keep accepted architecture decisions distinct from implementation status and open design questions.
- The project is not in production; prefer clean replacement over preserving weak architecture for compatibility.
- Avoid unnecessary blank lines; keep closely related fields together.

## 2. Core architecture
- `LRCore` exposes managers such as `LRPlayerManager` and `LRServerManager`. `PureCore` holds the managers, `HookManager`, `PureAPIProvider<?>`, and `PureEventBus<?>`.
- Core tree: `Core/API` is the public contract for 3RD; `Core/Common/internal` owns Core runtime with `global`, `backend`, and `proxy` branches; `Core/Common/external` contains contracts/shared bases for INTER, grouped directly by responsibility (such as `api`, `plugin`, `storage`, `event`), not split into `global/backend/proxy`; each `Core/<Platform>` has its own `internal` runtime and `external` bootstrap/scheduler contracts.
- 3RD uses `Core/API`; INTER uses `Core/API` plus `Core/Common/external` and the platform's `external` contracts. CHILD must not import Core `common.internal`.
- `LRPluginBootstrap`: `getType`, `getVersion`, `isPluginEnabled(String)`, `getDataDirectory`, `getPluginLogger`, `getConsole(): Sender`, `getResourceStream`.
- Disable must be idempotent. No universal `shutdown()` in a cross-platform contract without a concrete need.
- Core coordinates lifecycle and shutdown for the child plugins it manages; individual plugins must not own cross-plugin lifecycle responsibilities.
- Hub supports Bukkit, Paper, and Purpur backend artifacts. Bungee/Velocity proxy modules and `common.internal.proxy.plugin.AbsHub` are removed; `Hub/Common` remains for `PureHub` and backend `AbsHub`.

### Events and hooks
- `LRPlayerJoinEvent`, `LRPlayerSwitchEvent`, and `LRPlayerQuitEvent` have API interfaces in `Core/API` and matching implementations in `Core/Common/.../common/internal/global/event/player/`. Their implementations expose the associated `LRPlayer` through `getPlayer()`.
- `PureEventBus` implements `EventPublisher` and `AutoCloseable`, with plugin subscriptions, hierarchy/cache handling, and `shouldPost`.
- `Hook` and `HookManager` are Core runtime components in `common.internal.global.hook`; external INTER contracts do not contain Core hook implementations.
- Hook package: `common.internal.global.hook`. Check availability through `bootstrap.isPluginEnabled(...)`.
- Provider entrypoints: `Core/API.LRProvider` exposes public `LRCore` to 3RD; `Core/Common/external/api.LRProvider` exposes an INTER `LRCore` extending the public contract with `PluginStorageManager`. One `PureAPIProvider` instance implements the INTER contract and is registered in both providers.
- `LuckPermsHook` should call `LuckPermsProvider.get()` when used, not cache the provider.

### Player and command design
- Common `Sender` wrapper instead of `LRAudience` for command execution; `CommandDispatcher`/`CommandNode` operate on the invoking caller.
- `Sender.audienceResolver(String type)` supplies MiniMessage placeholders for the represented player and falls back to `<type>_name = System` without an `LRPlayer`. Server placeholders are named `_previous_server` and `_current_server`.
- `Sender.getPlugin()` returns the owning `LRPlugin`; every platform sender adapter stores it (`BukkitSender`, inherited by `PaperSender`, and the separate Bungee/Velocity adapters). `Sender` also provides `serverResolver(LRServer)`, MiniMessage `parse` overloads with optional prefix/custom tags, and `sendMessage(String path)`. The path overload reads `YAMLConfigManager` from the owning plugin's `ConfigDispatcher`, returns only when the manager is absent, reads `message.<path>` and `message.prefix`, prepends the plugin-name header, then parses and delivers the message. It has no null guard for the plugin or config dispatcher. `PureLRPlugin` lifecycle calls `bootstrap.getConsole().sendMessage(path)`.
- Next message port: legacy `BaseMessage.send(plugin, Audience, path, tags)` for a normal recipient message without the plugin header. Keep it separate from lifecycle messaging; do not combine broadcast, kick, or title methods.
- `Sender.getLRPlayer()` returns `null` when the sender is not represented by a registered `LRPlayer`; handlers must explicitly check it before player-only logic.
- `getConsole()` returns the platform console wrapped in its platform `Sender` adapter. Paper and Velocity forward Adventure `Component` messages; Bukkit and Bungee `sendMessage` remain `// TODO Later`.
- `BukkitSender` wraps Bukkit `CommandSender`; `PaperSender` extends it and overrides Adventure `Component` message delivery. Bungee and Velocity have their own sender adapters. Bukkit and Bungee `sendMessage` remain marked `// TODO Later`; Paper and Velocity forward messages.
- Keep caller identity separate from scheduler context. `LRPlayer` is not a command sender.
- `LRPlayer` exposes `getAvatar()` and `getCurrentServer()` alongside `getPreviousServer()`. Bukkit derives the avatar from the player profile; Bungee reads the login profile texture; Velocity reads `GameProfile` texture properties. Backend current-server lookup uses `config.yml:id`; proxy platforms resolve the active server connection.
- `CommandNode` in `Core/Common` uses `Sender` for argument suggestions and handlers, extends `MapManager<String, CommandNode>`, and supports literal/argument children, permissions, and handlers. `CommandDispatcher` uses `Sender` for execution/completion, preserves hierarchical wildcard permission checks, and uses `StringFormat.lower` for case normalization. Platform adapters remain to be ported.
- `%lr_player_name%` has a Bukkit Player limitation; sender/player/context and MiniMessage design must not assume Bukkit.

## 3. Config resources and file managers
- `provideResources()` is on the plugin contract; entries are exact names or directories. `PureLRPlugin` adds `message.yml`; `PureCore` adds `config.yml` via `StringFormat.concat`. `FileAccess` is in `common.external.file`; `ConfigDispatcher` notifies `ConfigReloadListener` after config reload.
- `ConfigDispatcher` creates a manager only when a matching resource exists.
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
- `ConnectionKey` identifies effective connection configuration: driver, JDBC URL, username/password identity, and Hikari pool sizing/timeouts. Never log credentials; its `toString()` redacts them. Exclude `table_prefix` because it does not affect the connection.
- Pool configuration belongs only in Core config. INTER config contains its storage method and backend data settings; no `use_core_storage`, `use_core_connection`, or per-INTER pool configuration.
- Core owns pool creation, reuse, reference counting, release, and shutdown. `PoolEntry` contains `HikariDataSource` and uses `CountManager`'s atomic counter. Acquire increments; release decrements; when the count reaches zero, close and remove the pool. Synchronize acquire/release to prevent races. Do not track plugin sets or scan/count consumers.
- Each INTER holds a stable `StorageHandle`. It caches repository adapters; hot-swap registers existing schemas in the replacement, then rebinds adapters under a write lock. If registration fails, close the replacement and keep the old backend. The write lock drains in-flight repository operations before replacement or close. Do not migrate data implicitly.
- Core tracks active INTER storage handles and shared pools. On INTER disable, release its storage and decrement the pool reference count. On Core shutdown, release all remaining storage and pools.
- Reconcile on config reload and plugin lifecycle changes; do not use polling. No provider means no storage creation for that method.
- `StorageManager` orchestrates creation, reconciliation, hot-swap, release, and lifecycle. `StorageProviderRegistry` maps `Method.Type` to `StorageProvider`. `StorageRegistry` maps `LRPlugin` to `StorageHandle`. `ConnectionPoolRegistry` maps `ConnectionKey` to `PoolEntry`.
- `StorageFactory` provider functions receive `(LRPlugin, ConfigReader)`, and `create` receives `(Method.Type, LRPlugin, ConfigReader)`. The owning plugin context is required by file backends to resolve that plugin's data directory; SQL providers may ignore it. The factory is not bound to one INTER's config.
- Repository operations must provide atomic insert-if-absent, upsert, and conditional update on every backend. Conditional update predicates/updaters may be invoked repeatedly by SQL compare-and-set retries and must be side-effect-free; updates cannot change primary keys.
- Schema evolution uses explicit, ordered, versioned migrations. Never infer destructive changes, conversions, renames, or transformations.
- MessageBus is independent of the repository abstraction. It may use Core-managed pool resources, but owns reconnect, subscriptions, dedicated connections, reload, and shutdown behavior, coordinated by Core.
- `Method.Type` remains the built-in backend identifier. Add enum values for new built-in methods rather than introducing a second identifier type without a demonstrated need.
- Built-in file methods are JSON and YAML; embedded methods are H2 and SQLite; relational methods are MariaDB, MySQL, and PostgreSQL.
- Provider registration is centralized in Core's internal registry. Do not expose internal storage registries to 3RD. A public provider SPI for 3RD is deferred and requires an explicit API design.

### Implementation targets and open details
- Keep each INTER's storage/schema/repository ownership isolated. Cross-INTER access goes through the owning plugin's API/service; no cross-INTER transactions.
- Unregister releases only that INTER's in-memory registrations/resources; it never deletes persisted data.
- No storage-specific `switch`, `instanceof`, or unwrap escapes in common orchestration.
- Repository and storage registration calls are synchronous and may block; callers must schedule them off the platform main thread using the bootstrap `SchedulerAdapter`. Do not assume storage and platform executors are the same.
- `Schema.Column` uses `Class<?>`; SQL and file/document type mapping remain in `internal`.
- `Schema.Key(List<Object>)` stores ordered primary-key values. SQL, JSON, and YAML implementations support composite keys; shared `SchemaValidator` checks schema shape, encoded values, key count, non-nullness, and key value types.
- SQL connection factories connect directly to the configured relational database URL. H2 file storage uses `<pluginDataDirectory>/storage`; SQLite uses `<pluginDataDirectory>/storage.db` and a single-connection pool. Database creation/provisioning policy is not designed.
- `Migration` remains a design area: the current `Schema`/`Repository` contracts do not expose migration/version operations.
- Runtime replacement is implemented by `StorageHandle`; schema migration/versioning remains unimplemented. Preserve per-INTER backend ownership, Core-managed shared SQL pools, and reference-counted pool lifecycle.

### Comparison with LuckPerms
- LuckPerms `StorageFactory` is useful as a reference for provider creation and runtime lifecycle, not as a mandate to share one backend across INTERs.
- LangRong gives each INTER its own storage/backend while Core shares only matching SQL connection pools. Do not introduce a process-wide shared `Storage` facade or shared schemas/repositories.

### Current implementation state
- Each plugin instance owns one `Storage storage` field in `PureLRPlugin`; it schedules storage reconciliation on enable and config reload, and releases its handle on disable. `StorageDispatcher` reads the owning plugin's `config.yml` and delegates backend work to `StorageManager`. `PureCore` owns one `StorageDispatcher` field, grouping provider registration, `StorageManager`, and shared SQL pools.
- `StorageDispatcher` implements the external `PluginStorageManager` contract, resolves each plugin's configured method, and delegates backend reconciliation and release to `StorageManager`. `StorageManager` keeps `StorageHandle` internal and passes the owning `LRPlugin` into `StorageFactory.create`. `StorageHandle` caches stable repository adapters and rebinds them when the backend is replaced. Missing providers return `Optional.empty()`.
- `ImplStorageFactory` extends `MapManager<Method.Type, BiFunction<LRPlugin, ConfigReader, Storage>>`; Core registers built-in providers and permits plugin-specific provider registration through `PureCore.registerStorageProviders`.
- `StorageManager` owns active plugin handles and the Core-managed `ConnectionPoolRegistry`. Matching SQL connection configurations reuse a pool through reference counting.
- `SQLStorage` and `SQLRepository` provide the SQL storage and repository implementation. Core registers H2, SQLite, MariaDB, MySQL, and PostgreSQL providers.
- `FileStorageProviders` registers JSON and YAML. `JSONStorage`/`YAMLStorage` implement `Storage`; their repository implementations provide find, find-all, insert-if-absent, upsert, conditional update, and delete.
- `JSONFile`/`YAMLFile` are initialized lazily on first schema registration, so creating a storage handle during synchronous plugin enable does not read data. JSON uses copy-on-write for root/table mutations; YAML uses immutable node-tree replacements. Both reject malformed table/row shapes with `StorageException` instead of silently replacing or skipping data. Supported column types are String, UUID, Integer, Long, and Boolean.
- `PureCore.registerStorageProviders` remains an extension hook; built-in SQL and JSON/YAML providers are registered in `onPreEnable()`. SQL upsert distinguishes target-primary-key races from unrelated constraint violations; conditional update uses compare-and-set on non-key columns. SQL currently creates missing tables with `CREATE TABLE IF NOT EXISTS`; it does not migrate existing table schemas.
- Default SQL table prefixes in bundled templates are separated by plugin (`lr_core_`, `lr_auth_`, `lr_discord_`, `lr_vanish_`); platform variants of the same plugin share a prefix. Existing user config values are preserved by template sync and are not automatically rewritten.

## 5. Legacy evidence (`d7282fb`)
- Root: static Hikari pool in `CoreRDBMS`, one per process. Auth, Discord, Vanish extended shared `lr_players`/`lr_servers`; ownership and migration were ambiguous.
- Root operations: Auth conditional update then insert-ignore; Vanish upsert; Discord player/server metadata; Core server data and SQL message polling. Auth SQL async.
- `another`: `Database`, static `SQL`, read/write locks, closed enum/switch, `PollingMessageBus`, `PostgresMessageBus` dedicated `LISTEN` connection. Its `ServerRepository` was not shown wired into runtime. Reuse build-then-publish only.
- Key paths: `Core/Common/.../common/managers/{CoreRDBMS,CoreMessenger}.java`; `another/Core/Common/.../external/{storage,messaging}/`.

## 6. Scheduling
- Folia is registered as a backend platform. `Core/Folia` depends on `CorePaper`; `FoliaBootstrap` extends `PaperBootstrap`, reports `Platform.Type.FOLIA`, and selects `FoliaSchedulerAdapter` for `SchedulerAdapter.async()` via `Server.getAsyncScheduler()`. Since Core has a separate Folia artifact and bootstrap, no runtime `isFolia()` probe is needed.
- Current source: `SchedulerAdapter` (`async`, `executeAsync`).
- Reference: LuckPerms `6505d454` `SchedulerAdapter` and Bukkit/Folia/Bungee implementations; sync work dispatches by context, falling back to async.
- Direction: one common abstraction from bootstrap, platform implementations, context-aware dispatch.
- No `LRLocation` solely for scheduling. Do not assume Storage and platform executors are the same.
