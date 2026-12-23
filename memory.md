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
- These are config managers, not data repositories. Core reads storage method/credentials through `ConfigSource` (`external.plugin.config`), with no separate storage-config entry point.

## 4. Storage

### Accepted decisions (do not reopen without new evidence or request)
- `Storage` lives in `Core/Common/external/storage` for INTER/CHILD; runtime and lifecycle live in `Core/Common/internal`. Never expose it through `LRCore`/`Core/API` to 3RD.
- Core owns the shared runtime, backend lifecycle, connection pool, and schema management, one runtime per process. Operations borrow and return their own connection.
- Each INTER owns its schemas/tables and never queries/modifies another INTER's. Cross-INTER access goes through the owner's API/service. No cross-INTER transactions.
- Repository needs atomic insert-if-absent, upsert, and conditional update on every backend.
- Schema evolution uses explicit, ordered, versioned migrations. Never infer destructive changes, conversions, renames, or transformations.
- Backend switching replaces the runtime only; data transfer needs an explicit migration/import.
- MessageBus is independent: it may use Core storage resources but owns reconnect, subscriptions, dedicated connections, reload, and shutdown, coordinated by Core.
- 3RD may register custom backends through an extensible provider registry.
- Backend id is the existing `Method.Type` enum; add enum values instead of a separate open-id type.
- FILE backend gives each registering plugin its own single file named `storage.<suffix>` directly under its user data directory; do not create extra storage files or move the path.
- Backend method and credentials are process-wide, read once from Core's config, and passed to one `StorageFactory.create(Method.Type, ConfigSource)` call at startup. INTER only call `storage.register(this, schema)`.
- Split storage is deferred. If implemented, create one runtime per distinct `Method.Type` in use, never per INTER (verified against LuckPerms `StorageFactory`).

### Design targets (not an approved class layout)
- `StorageManager`-style orchestration above `Storage` only if INTER need more than register/unregister.
- No storage-specific `switch`, `instanceof`, or unwrap escapes in common orchestration.
- Calls may be synchronous if callers schedule them off the main thread.
- Hot-swap: build and validate candidate, prepare all schemas, publish atomically, drain the old generation, close it. Failure keeps the old runtime. Repositories survive swaps.
- Unregister never deletes persisted data.
- `Schema.Column` uses `Class<?>`; SQL and file/document type mapping remain in `internal`.
- MariaDB currently supports exactly one key column; `Schema.encodeKey` returns one `String`, so composite keys are unsupported. The database must exist before connecting.
- `Storage` has no close member; `MariaDBStorage` implements `AutoCloseable`. Core shutdown is not wired.
- `Migration` design is open; `Schema`/`Repository` have no version or migration members.

### Comparison with LuckPerms `StorageFactory`
- LuckPerms (`common/src/main/java/me/lucko/luckperms/common/storage/StorageFactory.java`): concrete, plugin-bound, fixed data model, closed `StorageType` switch with one `CUSTOM` escape hatch, per-domain split.
- Ours: interface, multi-tenant schemas, open registration per `Method.Type`, concrete runtime in `internal`, no split.

### Source state (HEAD ec39917 before this transaction)
- Committed: `external/storage` contracts (`Method`, `StorageException`, `Schema`, `Repository`, `Storage`, `StorageFactory`) and `internal/global/storage/ImplStorageFactory`.
- Added by this transaction: `internal/global/storage/mariadb/{MariaDBStorage,MariaDBRepository}`.
- Missing: MariaDB provider registration, `ConfigSource` adapter, provider registration and `create` in `PureCore`, shutdown wiring.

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
