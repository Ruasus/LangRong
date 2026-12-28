# LangRong — project memory

## 1. Design latitude

- Legacy code is evidence of behavior and requirements, not a blueprint.
- Keep accepted architecture decisions distinct from implementation status and open design questions.
- The project is not in production; prefer clean replacement over preserving weak architecture for compatibility.
- Avoid unnecessary blank lines; keep closely related fields together.

## 2. Core architecture

- `PureCore` implements `common.external.api.LRCore`, extending `Core/API.LRCore` with the Core-owned `StorageManager` service for INTERs. The service creates plugin-owned storage; Core does not own per-plugin storage handles.
- Core tree: `Core/API` is the public contract for 3RD; `Core/Common/internal` owns Core runtime with `global`, `backend`, and `proxy` branches; `Core/Common/external` contains contracts/shared bases for INTER, grouped by responsibility, not split into `global/backend/proxy`; each `Core/<Platform>` has its own `internal` runtime and `external` bootstrap/scheduler contracts.
- `CHILD` denotes an internal plugin that does not package Core and declares a hard plugin dependency on Core via the plugin descriptor's `depend`, not merely a Gradle/module dependency.
- 3RD uses `Core/API`; INTER uses `Core/API`, `Core/Common/external`, and the platform's `external` contracts. CHILD must not import Core `common.internal`.
- `LRPluginBootstrap`: `getType`, `getVersion`, `isPluginEnabled(String)`, `getDataDirectory`, `getPluginLogger`, `getConsole(): Sender`, `getScheduler`, `getResourceStream`.
- `LRPluginLoader` selects the `LRPluginFactory<B>` whose bootstrap type exactly matches the nearest class in the bootstrap superclass chain. Do not use `ServiceLoader.findFirst()` or numeric priority; the shaded Paper jar contains both Bukkit and Paper factories, so `PaperBootstrap` must select `CorePaperFactory`.
- Platform lifecycle is expected to invoke `disable()` once; do not add a separate disabled flag or idempotence guard to `PureLRPlugin`. No universal `shutdown()` in a cross-platform contract without a concrete need.
- Core coordinates lifecycle and shutdown for the child plugins it manages; individual plugins must not own cross-plugin lifecycle responsibilities.
- Hub supports Bukkit, Paper, and Purpur backend artifacts. Bungee/Velocity Hub modules and `common.internal.proxy.plugin.AbsHub` are removed; `Hub/Common` keeps `PureHub` and backend `AbsHub`.

### Events and hooks

- Event handler methods use `on` + event class name without the `Event` suffix (e.g. `onPlayerJoin`, `onPostLogin`, `onDisconnect`). Bukkit `BukkitListener` stores `CoreBukkit`; `PlayerJoinEvent` caches `BukkitPlayer` and `PlayerQuitEvent` removes the UUID from the player manager. Bungee `BungeeListener` caches on `PostLoginEvent` (the first event with a `ProxiedPlayer`) and removes on `PlayerDisconnectEvent`. Velocity `VelocityListener` caches on `LoginEvent` (the first event with a `Player`) and removes on `DisconnectEvent`. Listener registration is not yet implemented. Startup online players are seeded in `CoreBukkit.setupManagers()`.
- `LRPlayerJoinEvent`, `LRPlayerSwitchEvent`, `LRPlayerQuitEvent` have API interfaces in `Core/API` and implementations in `Core/Common` `common.internal.global.event.player`, exposing `LRPlayer` through `getPlayer()`.
- `PureEventBus` implements `EventPublisher` and `AutoCloseable`, with plugin subscriptions, hierarchy/cache handling, and `shouldPost`.
- `Hook`/`HookManager` are Core runtime components in `common.internal.global.hook`; external INTER contracts hold no hook implementations. Check availability through `bootstrap.isPluginEnabled(...)`.
- `Core/API.LRProvider` is the single entry point shared by 3RD and INTER. `PureCore` registers itself during enable and unregisters itself during disable; there is no Common API provider, API adapter, or reflection registration utility.
- `LRCore.getAuthenticatePluginManager()` is public to 3RD; backend Core overrides it, while the default implementation throws on proxy platforms. INTER and 3RD may register/unregister authenticated plugins.
- `LuckPermsHook` should call `LuckPermsProvider.get()` when used, not cache the provider.

### Player, command, and message design

- Common `Sender` wrapper instead of `LRAudience`; `CommandDispatcher`/`CommandNode` operate on the invoking caller.
- `Sender.getPlugin()` returns the owning `LRPlugin`; every platform adapter stores it (`BukkitSender`, inherited by `PaperSender`; separate Bungee/Velocity adapters).
- `Sender.audienceResolver(type)` supplies MiniMessage placeholders, falling back to `<type>_name = System` without an `LRPlayer`. Server placeholders: `_previous_server`, `_current_server`. `Sender` also has `serverResolver(LRServer)` and `parse` overloads.
- `sendMessage(String path)` (committed): reads the owning plugin's `YAMLConfigManager`, `message.<path>` and `message.prefix`, prepends the plugin-name header, delivers. Returns only when the manager is absent; no guard for plugin or config dispatcher. `PureLRPlugin` lifecycle uses it on `getConsole()`.
- `send(String path, TagResolver... tags)` (committed): port of legacy `BaseMessage.send(plugin, Audience, path, tags)`; resolves the same config and prefix, sends through the current `Sender`, and omits the plugin header. Keep separate from lifecycle messaging; do not combine with broadcast, kick, or title.
- Open: `CommandDispatcher` sends `Component.translatable("sender.message.no_permission")` instead of the `message.yml` path.
- `Sender.getLRPlayer()` returns `null` when unregistered/not a player; handlers must check before player-only logic.
- `getConsole()` returns the platform console in its `Sender` adapter. Paper and Velocity forward Adventure `Component`; Bukkit and Bungee `sendMessage(Component)` remain `// TODO Later`.
- Keep caller identity separate from scheduler context. `LRPlayer` is not a command sender.
- `LRPlayer` exposes `getAvatar()`, `getCurrentServer()`, `getPreviousServer()`. Bukkit derives avatar from player profile; Bungee reads login profile texture; Velocity reads `GameProfile` texture properties. Backend current-server lookup uses `config.yml:id`; proxies resolve the active server connection.
- `CommandNode` uses `Sender` for suggestions and handlers, extends `MapManager<String, CommandNode>`, supports literal/argument children, permissions, handlers. `CommandDispatcher` keeps hierarchical wildcard permission checks and uses `StringFormat.lower`. Platform command adapters remain to be ported.
- `%lr_player_name%` has a Bukkit Player limitation; sender/context and MiniMessage design must not assume Bukkit.

### Sender layering (proposed, not accepted, not committed; checked at `c2b6c42`)

- User idea: one type owns sending, `LRPlayer` and console implement/extend it, another holds data. Advice: apply at delivery level (`LRAudience`), not `Sender`. Awaiting decision.
- Delivery: `Core/API.LRAudience` (`hasPermission`, `sendMessage(Component)`). `LRPlayer` extends it. One platform wrapper over the native command source covers console, command block, RCON.
- Messaging: final `common.external.command.Sender` holds `LRPlugin` + `LRAudience`. `LRPlayer` never extends `Sender`: it is Core-owned and shared, but message config is per INTER.
- Differs from reverted `e9f1f17`: the wrapper covers every non-player source, not only console.
- Open: Bukkit/Bungee Component delivery; main-thread delivery for non-player, non-console sources.
- Evidence: v1 static `BaseMessage` on Adventure `Audience`; v2 `AbsAudience`; LuckPerms `4e7b97a` `Sender`/`AbstractSender`/`SenderFactory` (composition).
- Bridge build (committed): root `build.gradle.kts` creates one `bridge` configuration per subproject immediately after applying `java-library`, then extends that subproject’s `compileOnly` and `runtimeClasspath`. `Core/Bukkit` and `Core/Bungee` only add their respective Adventure Platform dependency with `"bridge"(...)`; neither declares the configuration locally. Their Shadow jars package the bridge without exposing it to dependent platform modules. Keep Bukkit classes that reference the bridge out of Paper’s class-loading path. The observed bridge release is 4.4.1 while the catalog resolves Adventure 5.x; 5.2.0 is stated to restore binary compatibility for code built against 4.x, but this pairing has not been runtime-tested.

## 3. Config resources and file managers

- `provideResources()` returns `ArrayList<String>` on the plugin contract and overrides so `StringFormat.concat` can append in place. Entries are exact names or directories. `PureLRPlugin` adds `message.yml`; `PureCore` adds `config.yml`. `FileAccess` is in `common.external.file`; `ConfigDispatcher` supports reload subscriptions, and storage handles subscribe directly rather than making plugins implement a listener.
- `ConfigDispatcher` creates a manager only when a matching resource exists. Child storage handles also subscribe to Core's dispatcher so pool setting changes in Core `config.yml` rebuild their SQL backends.
- `PureConfigManager<T>`: `MapManager<String, Snapshot<T>>`, parsing, template sync, load/reload.
- Sync restores missing static keys in template order and preserves/reports extra keys. Dynamic missing keys are not inserted; dynamic extras are not warned.
- `SyncResult` added keys mark dirty. Reject YAML aliases/anchors where required.
- Save via `.tmp` and atomic move where supported. Directory load uses relative paths without extension, ignores temp/backup files, backs up/restores corrupt or empty results.
- Failure type: `FileAccessException`.
- Config managers and persistent data storage are separate. Each INTER selects storage method and connection settings from its own config. Core owns shared SQL pools and pool configuration.

## 4. Storage

### Accepted architecture decisions

- `Storage` is each INTER/CHILD's persistence facade: its configured `Method` routes that plugin's repository operations to its own backend. Core is the coordinator for provider registration and reusable infrastructure, not the owner of plugin data or storage handles.
- Each INTER/CHILD owns an independent `Storage` instance/backend. Do not share the `Storage` facade, schemas, repositories, or backend runtime across plugins.
- Each INTER chooses its `Method` and connection settings. FILE/EMBEDDED backends store `storage.<suffix>` directly under that INTER's data directory.
- Users who directly modify SQL data or storage files accept all consequences; LangRong need not detect or repair such damage.
- Each INTER owns and closes its backend/storage handle. Core owns only shared SQL pool creation, reuse, reference counting, and shutdown. Reuse a pool only when the full effective connection configuration matches.
- A Hikari pool holds multiple JDBC connections. INTERs borrow through their own SQL storage and never own or close shared pools.
- `ConnectionKey`: driver, JDBC URL, username/password identity, pool sizing/timeouts. Never log credentials (`toString()` redacts). Exclude `table_prefix`.
- Pool config only in Core config. INTER config holds storage method and backend data settings; no `use_core_storage`, `use_core_connection`, or per-INTER pool config. SQL providers resolve Core's current `YAMLConfigManager` through its dispatcher whenever a backend is created; do not capture a manager instance across reloads.
- Core owns pool creation, reuse, reference counting, release, shutdown. `PoolEntry` holds `HikariDataSource` and `CountManager`'s atomic counter; acquire increments, release decrements, zero closes and removes. Synchronize acquire/release. `ConnectionPoolRegistry` has no closed flag or post-close guards: CHILD hard-depends on Core, so Core closes pools only after CHILD shutdown. No plugin sets or consumer scans.
- Each INTER holds and closes its own stable `StorageHandle`, which caches repository adapters and subscribes to both its own and Core's `ConfigDispatcher`; Core config reloads rebuild SQL backends with updated pool settings. Hot-swap registers existing schemas in the replacement, then rebinds under a write lock. On registration failure, close the replacement and keep the old backend. The write lock drains in-flight operations before replacement/close. No implicit data migration. The handle's write lock serializes backend register/close; repository adapters use its read lock. JSON/YAML repositories share one `ReentrantLock` per storage, and their update methods use an unlocked internal read helper to avoid nested lock acquisition. Keep `StorageHandle.closed` to reject already-queued async reloads and post-close API calls; `close()` needs no early-return guard because it nulls the backend under the write lock. Do not add a separate disabled flag to `PureLRPlugin` or a closed flag to `ConnectionPoolRegistry`.
- Core does not track plugin storage handles. INTER disable closes its own handle and decrements its pool reference; Core shutdown closes only the remaining shared pools.
- Existing storage handles rebuild on `config.yml` reload; `getStorage()` lazily creates the backend on enable or first access. No polling. No provider means no storage for that method.
- `PureStorageManager` creates plugin-local handles and owns the provider factory plus `ConnectionPoolRegistry`; there is no per-plugin `StorageManager` or `StorageRegistry`. `ConnectionPoolRegistry`: `ConnectionKey` → `PoolEntry`.
- `StorageFactory` provider functions receive `(LRPlugin, ConfigReader)`; `create` receives `(Method, LRPlugin, ConfigReader)`. File backends need the plugin context; SQL may ignore it. Factory is not bound to one INTER's config.
- Repositories provide atomic insert-if-absent, upsert, and conditional update on every backend. Predicates/updaters may rerun under SQL compare-and-set, must be side-effect-free, and cannot change primary keys.
- Schema evolution uses explicit, ordered, versioned migrations; never infer destructive changes, conversions, renames, transformations.
- MessageBus is independent of repositories; may use Core pools but owns reconnect, subscriptions, dedicated connections, reload, shutdown, coordinated by Core.
- `Method` is the built-in backend identifier; add enum values rather than a second identifier without demonstrated need.
- File: JSON, YAML. Embedded: H2, SQLite. Relational: MariaDB, MySQL, PostgreSQL.
- Provider registration is in Core's internal registry, not exposed to 3RD. A public 3RD provider SPI is deferred.

### Implementation targets and open details

- Keep each INTER's storage/schema/repository ownership isolated. Cross-INTER access goes through the owner's API/service; no cross-INTER transactions.
- Unregister releases only in-memory registrations/resources, never persisted data.
- No storage-specific `switch`, `instanceof`, or unwrap escapes in common orchestration.
- Repository and storage registration calls are synchronous and may block; schedule them off the main thread via `SchedulerAdapter`. Do not assume storage and platform executors are the same.
- `Schema.Column` uses `Class<?>`; SQL and file type mapping stay in `internal`. `Schema.name()`, `columns()`, and `keyColumns()` are stable immutable metadata after registration; `encodeKey()` must deterministically match primary-key values in `encode()`. Schema validation runs once at `StorageHandle.register()`, not again inside each backend's `Storage.register()`. `SchemaValidator.validateValues()` validates encoded values and rejects null primary-key values; JSON/YAML encoders rely on that validation rather than repeating type checks.
- `Schema.Key(List<Object>)` stores ordered primary-key values. SQL, JSON, YAML support composite keys; `SchemaValidator` checks shape, encoded values, key count, non-nullness, key types.
- SQL factories connect to the configured URL. Relational URLs append `?` plus configured `storage.data.params`, including when params are empty. H2 uses `<pluginDataDirectory>/storage`; SQLite uses `<pluginDataDirectory>/storage.db` with a single-connection pool. Database provisioning policy is not designed.
- `Schema`/`Repository` expose no migration/version operations; migration is unimplemented. Runtime replacement is done by `StorageHandle`.

### Comparison with LuckPerms

- LuckPerms `StorageFactory` is a reference for provider creation and lifecycle, not for sharing one backend. No process-wide shared `Storage` facade or shared schemas/repositories.

### Current implementation state

- `PureLRPlugin` has one plugin-owned `Storage storage` field; it closes the handle on disable. `enable()` is final and does not eagerly create storage; `getStorage()` creates it lazily. `StorageHandle` subscribes to its plugin's and Core's `ConfigDispatcher` and handles reload/hot-swap through `PureStorageManager`. `PureCore` passes its dispatcher to `PureStorageManager`, which groups provider registration and shared SQL pools.
- `PureStorageManager` implements `StorageManager`, reads the owning plugin's `config.yml`, creates a plugin-local `StorageHandle`, and passes `LRPlugin` to `StorageFactory.create`. It does not retain plugin/handle references. Missing providers return `Optional.empty()`.
- `ImplStorageFactory` extends `MapManager<Method, BiFunction<LRPlugin, ConfigReader, Storage>>`; Core registers built-ins in `onPreEnable()`; `PureCore.registerStorageProviders` is the extension hook.
- `SQLStorage`/`SQLRepository` implement SQL; H2, SQLite, MariaDB, MySQL, PostgreSQL registered.
- `FileStorageProviders` registers JSON and YAML (`JSONStorage`/`YAMLStorage`) with find, find-all, insert-if-absent, upsert, conditional update, delete.
- `JSONFile`/`YAMLFile` initialize lazily on first schema registration. JSON uses copy-on-write; YAML uses immutable node-tree replacement. Both throw `StorageException` on malformed table/row shapes. Column types: String, UUID, Integer, Long, Boolean.
- SQL insert-if-absent and upsert retry primary-key conflicts that disappear before the existence check; only a still-present key is treated as a duplicate. Conditional update uses compare-and-set on non-key columns. Missing tables use `CREATE TABLE IF NOT EXISTS`; existing schemas are not migrated.
- Bundled table prefixes: `lr_core_`, `lr_auth_`, `lr_discord_`, `lr_vanish_`; platform variants share. Template sync preserves existing user values.

## 5. Legacy evidence (`LangRong-old` `d7282fb`)

- Root: static Hikari pool in `CoreRDBMS`. Auth, Discord, Vanish extended shared `lr_players`/`lr_servers`; ownership and migration ambiguous.
- Root operations: Auth conditional update then insert-ignore; Vanish upsert; Discord player/server metadata; Core server data and SQL message polling. Auth SQL async.
- `another`: `Database`, static `SQL`, read/write locks, closed enum/switch, `PollingMessageBus`, `PostgresMessageBus` with dedicated `LISTEN` connection. `ServerRepository` not shown wired. Reuse build-then-publish only.
- Messages: `Core/Paper` `BaseMessage` + `Core/Common` `CoreMessage` (`send`, `broadcast`, `kick`, `sendTitle`).
- Key paths: `Core/Common/.../common/managers/{CoreRDBMS,CoreMessenger}.java`; `another/Core/Common/.../external/{storage,messaging}/`.

## 6. Scheduling

- Folia is a registered backend platform. `Core/Folia` depends on `CorePaper`; `FoliaBootstrap` extends `PaperBootstrap`, reports `Platform.FOLIA`, selects `FoliaSchedulerAdapter` using `Server.getAsyncScheduler()`. No runtime `isFolia()` probe.
- Current `SchedulerAdapter`: `async`, `executeAsync`.
- Reference: LuckPerms `6505d454` `SchedulerAdapter` and Bukkit/Folia/Bungee implementations; sync work dispatches by context, falling back to async.
- Direction: one common abstraction from bootstrap, platform implementations, context-aware dispatch.
- No `LRLocation` solely for scheduling.

## 7. Build and CI


- `.github/workflows/build.yml` runs on pushes to `main`, pull requests, and manual dispatch. It uses Ubuntu, Temurin JDK 25, and `gradle/actions/setup-gradle@v6` with the current stable Gradle, then compiles `:CoreCommon:compileJava` with configuration-on-demand.
- The CI invocation temporarily excludes only `common.internal.backend.plugin.AbsCore`, because it currently implements the missing `Core/API.LRBackendCore` contract. This keeps the unfinished backend adapter out of the CoreCommon compile check while compiling the remaining CoreCommon sources and CoreAPI dependency. Remove the exclusion when that adapter/API is completed.
- The workflow uses a temporary Gradle init script and disables configuration cache for that invocation. It does not modify tracked build files or source files.
- The developer's machine-specific `org.gradle.java.home` remains in the committed `gradle.properties` for local builds. CI removes that line only from its ephemeral Ubuntu checkout before Gradle setup/build. The repository does not currently include a Gradle Wrapper.
