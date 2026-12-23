# LangRong — project memory

## 1. Design latitude
- Legacy code is evidence of behavior and requirements, not a blueprint.
- Keep recommendations distinct from accepted decisions. Storage decisions in section 4 are accepted unless marked a design target or deferred.
- Avoid unnecessary blank lines; keep closely related fields together.

## 2. Core architecture
- `LRCore` exposes managers such as `LRPlayerManager` and `LRServerManager`. `PureCore` holds the managers, `HookManager`, `PureAPIProvider<?>`, and `PureEventBus<?>`.
- `LRPluginBootstrap`: `getType`, `getVersion`, `isPluginEnabled(String)`, `getDataDirectory`, `getPluginLogger`, `getResourceStream`.
- Disable must be idempotent. No universal `shutdown()` in a cross-platform contract without a concrete need.
- Hub `Common` is justified by shared behavior such as `getPluginName()`. Do not force Paper/Purpur through Bukkit when they need distinct overrides.

### Events and hooks
- Event design: `PureEventBus` implements `EventPublisher` and `AutoCloseable`, with plugin subscriptions, hierarchy/cache handling, and `shouldPost`.
- Chosen hook package: `common.internal.global.hook`. Check availability through `bootstrap.isPluginEnabled(...)`.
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
- `PureFileManager<T>`: `MapManager<String,T>`, parsing, template sync, save/load/reload.
- Sync restores missing static keys in template order and preserves/reports extra keys. Dynamic missing keys are not inserted; dynamic extras are not warned.
- `SyncResult` added keys mark dirty. Reject YAML aliases/anchors where required.
- Save via `.tmp` and atomic move where supported. Directory load uses relative paths without extension, ignores temp/backup files, backs up/restores corrupt or empty results.
- Failure type: `FileAccessException`.
- These are config managers, not data repositories. `ConfigSource` (`external.plugin.config`) is the existing typed-access interface Core reads its own storage method/credentials through — no separate storage-config entry point is needed; see section 4.

## 4. Storage

### Accepted decisions (do not reopen without new evidence or request)
- `Storage` lives in `Core/Common/external/storage` for INTER/CHILD; runtime and lifecycle live in `Core/Common/internal`. Never expose it through `LRCore`/`Core/API` to 3RD.
- Core owns the shared runtime, backend lifecycle, connection pool, and schema management, one runtime per process (default, non-split; split is deferred, see below). Operations borrow and return their own connection.
- Each INTER owns its schemas/tables and never modifies or queries another INTER's. Cross-INTER access goes through the owner's API/service. No cross-INTER transactions.
- Repository needs atomic insert-if-absent, upsert, and conditional update on every backend.
- Schema evolution uses explicit, ordered, versioned migrations. Never infer destructive changes, conversions, renames, or transformations.
- Backend switching replaces the runtime only; data transfer needs an explicit migration/import.
- MessageBus is independent: it may use Core storage resources but owns reconnect, subscriptions, dedicated connections, reload, and shutdown, coordinated by Core.
- 3RD may register custom backends through an extensible provider registry.
- Backend/method id is `Method.Type` (existing enum), not a dedicated identifier type: adding a category (e.g. a future `DOCUMENT`) or a method (e.g. `MONGODB`) is a cheap enum addition, so reuse it instead of inventing a separate open-id type.
- Per-plugin physical isolation, not a shared file: FILE backend gives each registering plugin its own storage file (placed via that plugin's own `LRPluginBootstrap.getDataDirectory()`, passed through `register`'s `LRPlugin` argument), mirroring one-table-per-plugin on SQL. A single shared `storage.<suffix>` would re-introduce the shared-file config-manager pattern the config/storage separation already rejects, and would need in-file namespacing/access-checks that physical separation gives for free.
- Backend method + credentials are process-wide and read once from Core's own config (existing `FileDispatcher`/`YAMLConfigManager` → `ConfigSource`), feeding one `StorageFactory.create(Method.Type, ConfigSource)` call at startup. INTER plugins never supply their own storage method/credentials; they only call `storage.register(this, schema)`.
- Split storage (per-domain/per-plugin backend choice, LuckPerms-style `SplitStorageType`) is explicitly deferred — not implemented now, revisit only on a concrete need. If/when implemented: dedup the backing runtime by distinct `Method.Type` in use, not per-INTER — two INTER plugins choosing the same method must share one runtime/connection pool, never open duplicate pools to the same backend. (Verified against LuckPerms `common/storage/StorageFactory.java`: it maps `SplitStorageType → StorageType`, then `.distinct()`s the `StorageType` values before building one `StorageImplementation` per unique type.)

### Design targets (not an approved class layout)
- Candidates: `StorageManager`-style orchestration above `Storage` if INTER plugins need more than register/unregister. Create only what is needed.
- No storage-specific `switch`, `instanceof`, or unwrap escapes in common orchestration.
- Calls may be synchronous if callers schedule them off the main thread.
- Hot-swap: build and validate candidate, prepare all schemas, publish atomically, drain the old generation, close it. Failure keeps the old runtime. Repositories survive swaps.
- Unregister never deletes persisted data.
- `Schema.Column` type mapping uses plain `Class<?>`; dialect-specific SQL type mapping and file/document encoding from that `Class<?>` remain to be designed in `internal`.

### Current contract (drafted, uncommitted — see Source state)
- `Schema<K,V>`: `name()`, `columns()` (`List<Column>`, `Column(String name, Class<?> type)`), `keyColumns()` (`List<String>`), `encodeKey(K)`, `encode(V)` (`Map<String,Object>`), `decode(Map<String,Object>)`. Backend-neutral: no SQL-only members, so it holds for FILE, EMBEDDED, RELATIONAL, and a future DOCUMENT category alike.
- `Repository<K,V>`: `find(K)` (`Optional<V>`), `findAll()` (`List<V>`), `insertIfAbsent(V)` (boolean), `upsert(V)`, `update(K, Predicate<V> condition, UnaryOperator<V> updater)` (boolean, atomic), `delete(K)`.
- `Storage`: `<K,V> Repository<K,V> register(LRPlugin, Schema<K,V>)`; `unregister(LRPlugin)` (removes registrations, never deletes persisted data).
- `StorageFactory`: `register(Method.Type, Function<ConfigSource, Storage>)` (provider registry, open per method); `create(Method.Type, ConfigSource)` (builds the one shared runtime from Core's own config).
- `Schema`/`Repository` contracts have no version or migration members yet; the `Migration` design remains open.

### Comparison with LuckPerms `StorageFactory` (reference, `common/src/main/java/me/lucko/luckperms/common/storage/StorageFactory.java`)
- LuckPerms: concrete class bound to one `LuckPermsPlugin`, fixed single data model (users/groups/tracks), switches on a closed `StorageType` enum, one `CUSTOM` escape hatch via a static `CustomStorageProviders` singleton, builds/inits the implementation inline, supports per-domain split via `SplitStorageType`.
- Ours: `external/storage` interface, multi-tenant (every INTER registers its own `Schema`/gets its own `Repository`), every `Method.Type` is an open registration slot (not one custom case), construction/wiring supplied externally through `register` rather than inlined in the factory, concrete runtime stays in `internal`, no split (deferred).

### Source state (HEAD `47de57e`)
- Committed: `Method` (`Type` enum with `Category` EMBEDDED/FILE/RELATIONAL), `StorageException`. That is all that exists in `external/storage` at HEAD.
- Previous memory entry citing `Storage`, `Schema`, `Repository`, `sql/Dialect`, and backend dialect classes as "committed" at `ddbd354`/`b498e8b` was stale/incorrect — none of those exist anywhere in the repo at current HEAD. Corrected here; do not cite the old commit hashes again.
- `Schema`, `Repository`, `Storage`, `StorageFactory` above are drafted in this conversation, not yet written to the repo or committed.

## 5. Legacy evidence (`d7282fb`)
- Root: static Hikari pool in `CoreRDBMS`, one per process. Auth, Discord, Vanish added columns to shared `lr_players`/`lr_servers`; ownership and migration were ambiguous.
- Reload swapped pools but query/update paths were not fully locked. No migrations or data transfer.
- Uses: Auth conditional update then insert-ignore; Vanish upsert; Discord player/server metadata; Core server data and message polling. Auth ran SQL asynchronously.
- `another`: `Database`, static `SQL`, read/write locks, closed enum/switch, `PollingMessageBus`, `PostgresMessageBus` (dedicated `LISTEN` connection). Its `ServerRepository` was not shown wired into runtime. Reuse build-then-publish only.
- Key paths: `Core/Common/.../common/managers/{CoreRDBMS,CoreMessenger}.java`; `another/Core/Common/.../external/{storage,messaging}/`.

## 6. Scheduling
- Current source: `SchedulerAdapter` (`async`, `executeAsync`), `SchedulerTask` (`cancel`).
- Reference: LuckPerms `6505d454` `SchedulerAdapter` and Bukkit/Folia/Bungee implementations. It dispatches sync work by context, falling back to async; Folia uses entity/region/global schedulers.
- Direction: one common abstraction from bootstrap, platform implementations, context-aware dispatch rather than a universal main thread.
- No `LRLocation` solely for scheduling. Do not assume Storage and platform executors are the same.