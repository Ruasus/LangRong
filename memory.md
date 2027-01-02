# LangRong — project memory

## 1. Design latitude

- Legacy code is evidence of behavior and requirements, not a blueprint.
- Keep accepted architecture decisions distinct from implementation status and open design questions.
- The project is not in production; prefer clean replacement over preserving weak architecture for compatibility.
- Avoid unnecessary blank lines; keep closely related fields together.
- Before each Java `@Override`, add a three-line Javadoc containing `{@inheritDoc}`, unless it already exists or the user explicitly directs otherwise.

## 2. Core architecture

- `PureCore` implements `common.external.api.LRCore`, extending `Core/API.LRCore` with the Core-owned `StorageManager` service for INTERs. The service creates plugin-owned storage; Core does not own per-plugin storage handles.
- Core tree: `Core/API` is the public contract for 3RD; `Core/Common/internal` owns Core runtime with `global`, `backend`, and `proxy` branches; `Core/Common/external` contains contracts/shared bases for INTER, grouped by responsibility, not split into `global/backend/proxy`; each `Core/<Platform>` has its own `internal` runtime and `external` bootstrap/scheduler contracts.
- `CHILD` denotes an internal plugin that does not package Core and declares a hard plugin dependency on Core via the plugin descriptor's `depend`, not merely a Gradle/module dependency.
- 3RD uses `Core/API`; INTER uses `Core/API`, `Core/Common/external`, and the platform's `external` contracts. CHILD must not import Core `common.internal`.
- `LRPluginBootstrap`: `getType`, `getVersion`, `isPluginEnabled(String)`, `getDataDirectory`, `getPluginLogger`, `getConsole(): LRConsole`, `getScheduler`, `getResourceStream`.
- `LRPluginLoader` selects the `LRPluginFactory<B>` whose bootstrap type exactly matches the nearest class in the bootstrap superclass chain. Do not use `ServiceLoader.findFirst()` or numeric priority; the shaded Paper jar contains both Bukkit and Paper factories, so `PaperBootstrap` must select `CorePaperFactory`. `LRPluginFactory<B>` accepts `B` but returns `PureLRPlugin<?>`, because the created implementation may inherit a plugin base parameterized by a superclass bootstrap (e.g. `CorePaper` inherits `CoreBukkit<BukkitBootstrap>`).
- Platform lifecycle is expected to invoke `disable()` once; do not add a separate disabled flag or idempotence guard to `PureLRPlugin`. No universal `shutdown()` in a cross-platform contract without a concrete need.
- Core coordinates lifecycle and shutdown for the child plugins it manages; individual plugins must not own cross-plugin lifecycle responsibilities.
- Hub supports Bukkit, Paper, and Purpur backend artifacts. Bungee/Velocity Hub modules and `common.internal.proxy.plugin.AbsHub` are removed; `Hub/Common` keeps `PureHub` and backend `AbsHub`.

### Events and hooks

- Event handler methods use `on` + event class name without the `Event` suffix (e.g. `onPlayerJoin`, `onPostLogin`, `onDisconnect`). `ImplLRPlayerManager.putPlayer(LRPlayer)` indexes players by `getUUID()`; `ImplLRServerManager.putServer(LRServer)` indexes servers by `getId()`. Bukkit `BukkitListener` stores `CoreBukkit`; `PlayerJoinEvent` registers the player and posts `ImplLRPlayerJoinEvent`, while `PlayerQuitEvent` removes and posts `ImplLRPlayerQuitEvent` with the removed model. Bungee `BungeeListener` registers and posts join on `PostLoginEvent`, then removes and posts quit on `PlayerDisconnectEvent`. Velocity `VelocityListener` registers and posts join on `LoginEvent`, then removes and posts quit on `DisconnectEvent`. `CoreBukkit`, `CoreBungee`, and `CoreVelocity` register their listeners in `onPostEnable()` after `super.onPostEnable()`; Paper, Purpur, and Folia inherit Bukkit registration. Startup online players are seeded in `setupManagers()` before listeners register.
- `LRPlayerJoinEvent` and `LRPlayerQuitEvent` have API interfaces in `Core/API` and implementations in `Core/Common` `common.internal.global.event.player`, exposing `LRPlayer` through `getPlayer()`. `LRPlayerSwitchEvent` and its implementation are removed; server-switch event design is deferred until directed.
- `PureEventBus` implements `EventPublisher` and `AutoCloseable`, with plugin subscriptions, hierarchy/cache handling, and `shouldPost`.
- `Hook`/`HookManager` are Core runtime components in `common.internal.global.hook`; external INTER contracts hold no hook implementations. Check availability through `bootstrap.isPluginEnabled(...)`.
- `Core/API.LRProvider` is the single entry point shared by 3RD and INTER. `PureCore` registers itself during enable and unregisters itself during disable; there is no Common API provider, API adapter, or reflection registration utility.
- `LRCore.getAuthenticatePluginManager()` is public to 3RD; backend Core overrides it, while the default implementation throws on proxy platforms. INTER and 3RD may register/unregister authenticated plugins.
- `LuckPermsHook` should call `LuckPermsProvider.get()` when used, not cache the provider.

### Player, command, and message design

- `Core/API.LRAudience` is the delivery contract: `sendMessage(Component)` and `hasPermission(String)`. `LRPlayer` and `LRConsole` extend it. Platform player models implement delivery directly; platform console adapters implement `LRConsole`. There is no `Sender` wrapper or `getPlugin()` on an audience.
- `LRPluginBootstrap.getConsole()` returns `LRConsole`. `PureConsole<S>` in Common stores the native console session. `BukkitConsole`, `BungeeConsole`, and `VelocityConsole` extend it; `PaperConsole` extends `BukkitConsole` and sends Adventure components through Paper's native API. `PaperBootstrap` returns `PaperConsole`. Bukkit and Bungee console/player `sendMessage(Component)` implementations remain TODO (`For LLM: Don't touch`). Velocity sends Adventure components directly.
- `CommandDispatcher` and `CommandNode` operate on the invoking `LRAudience`; handlers receive that same audience. Permission checks use the caller's native platform session. No player lookup wrapper is needed.
- Plugin message configuration stays in plugin context. `PureLRPlugin` formats lifecycle messages from its own `YAMLConfigManager` and sends the resulting component to its `LRConsole`; the audience contract does not read plugin config or own MiniMessage path helpers. The command dispatcher uses `Component.translatable("audience.message.no_permission")`.
- Keep caller identity separate from scheduler context. `LRPlayer` is both a player model and an audience, not a plugin-bound wrapper.
- `LRPlayer` exposes `getAvatar()`, `getCurrentServer()`, `getPreviousServer()`. Bukkit derives avatar from player profile; Bungee `getAvatar()` is For LLM: Don't touch; Velocity reads `GameProfile` texture properties. Backend current-server lookup uses `config.yml:id`; proxies resolve the active server connection.
- `CommandNode` extends `MapManager<String, CommandNode>` and supports literal/argument children, permissions, and handlers that receive `String[]` arguments. `CommandDispatcher` extends `MapManager<String, CommandNode>` and stores multiple roots by `StringFormat.lower(root.name())`; `register(CommandNode)` registers a root and `execute(LRAudience, String, String[])` resolves it by root name before traversing its children. Root and child lookup is case-normalized with `StringFormat.lower()`; hierarchical wildcard permission checks remain in place. `BukkitCommandExecutor` passes `Command.getName()` and the original argument array directly. `BungeeCommandExecutor` extends Bungee's `Command`; `VelocityCommandExecutor` implements Velocity's `SimpleCommand`. Both accept the root name and shared dispatcher, adapt native players/command sources to `LRAudience`, and pass the original argument array. Executor registration is not wired yet.
- `%lr_player_name%` has a Bukkit Player limitation; sender/context and MiniMessage design must not assume Bukkit.

### Audience delivery

- Accepted: delivery belongs to `LRAudience`; both `LRPlayer` and `LRConsole` implement that contract. Plugin config/message formatting remains separate from audience delivery.
- The platform console implementations wrap their native console source only. Player models send directly through their native sessions.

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

- `.github/workflows/build.yml` runs on pushes to `main` and pull requests. It uses Ubuntu, Temurin JDK 25 from `actions/setup-java`, Gradle setup, and compiles `:CoreCommon:compileJava` with configuration-on-demand. Do not add a machine-specific JDK path or mutate `gradle.properties` in CI.
- `gradle.properties` contains only project-wide Gradle settings; do not commit a machine-specific `org.gradle.java.home`.
- The developer's local Python build script invokes `gradle build --warning-mode all --parallel --build-cache --configuration-cache` with `cwd=BASE`; append `-Dorg.gradle.java.home=C:/Program Files/Java/jdk-26.0.1` to the argument list to select the local Gradle build-process JDK without modifying Python's process environment. The Gradle client VM still launches from the machine's `JAVA_HOME` or `PATH`.
- The repository does not currently include a Gradle Wrapper.