# LangRong — project memory

## 1. Design latitude specific to this project

- Legacy code is evidence of behavior and requirements, not a blueprint. Extract useful ideas; do not port its architecture or code wholesale.
- Keep a distinction between architecture recommendations and accepted decisions. Storage ownership and the seven storage decisions below are now accepted.

## 2. LangRong-specific architecture context

### Core lifecycle and services

- `LRCore` exposes managers such as `LRPlayerManager` and `LRServerManager`. The intended implementation used `ImplLRPlayerManager` and `ImplLRServerManager`, with `PureAPIProvider<?> apiProvider` and `PureEventBus<?, B> eventBus`. Keep manager fields together with the API/event infrastructure.
- `LRPluginBootstrap` is the platform-facing bootstrap contract. Known members include `getType`, `getVersion`, `getDataDirectory`, `getPluginLogger`, `getResourceStream`, and the required `isPluginEnabled(String)`.
- Plugin disable should be idempotent. Avoid introducing a universal `shutdown()` method into a cross-platform contract without a concrete need; platform lifecycle differences (notably Bungee/Velocity) made that questionable.
- Hub's `Common` layer was justified by genuinely shared behavior, including `getPluginName()` returning `LRHub`. Do not force Paper/Purpur through Bukkit when they need distinct overrides.

### Events, hooks, and integrations

- The common event bus design was `PureEventBus<P, B extends LRPluginBootstrap>`, implementing `EventPublisher` and `AutoCloseable`, with plugin subscriptions, hierarchy/cache handling, and `shouldPost` support.
- `EventPublisher.shouldPost(...)` is part of that design.
- A previously chosen hook package was `common.internal.global.hook`.
- Hook availability checks should go through `bootstrap.isPluginEnabled(...)`.
- `LuckPermsHook` should obtain `LuckPermsProvider.get()` when used rather than retaining a cached provider field.

### Player and command API ideas

These are design directions, not proof that each type exists in the current source:
- Current command-system direction: use a common `Sender` wrapper, following the useful part of LuckPerms' design, rather than introducing `LRAudience` for command execution. `CommandDispatcher` and `CommandNode` operate on the caller that invoked the command.
- Keep the exact `Sender` contract open while the command design is being worked out. Permission checks and message delivery are likely sender responsibilities, but the final method set is not yet approved.
- For now, expose `LRPlayer getLRPlayer()` on `Sender`, returning `null` when the caller is not a player. Do not use `Optional<LRPlayer>` yet. Reconsider nullable versus Optional only after the overall command/sender design is complete.
- Each platform adapter should wrap and retain its native command source. Keep native platform types out of the common sender contract.
- Keep command caller identity separate from scheduler execution context. If scheduling needs native entity/region/global context, the platform adapter can use the retained native source; this does not require `LRConsole` or `LRAudience`.
- The old `CommandDispatcher<S>` and `CommandNode<S>` used a generic sender type; Paper supplied Bukkit `CommandSender`, while Velocity supplied `CommandSource`. LuckPerms instead wraps platform sources behind a common `Sender`. Use this as a design comparison, not as code to copy.
- `LRPlayer` remains the player model; it is not currently a command sender abstraction.
- The intentionally narrow first command API was `CommandNode.literal(String)` and `CommandNode.permission(String)`.
- PlaceholderAPI's `%lr_player_name%` has a Bukkit Player limitation; platform-neutral sender/player/context design must account for this rather than assume Bukkit. MiniMessage contexts also need to fit the eventual message-sending design.

## 3. Configuration resources and file managers

### Resource declaration

- `provideResources()` belongs on the plugin contract.
- Resource declarations may be exact names (for example, `config.yml`, `message.yml`, `a.json`, `a.yaml`) or directory names.
- `PureLRPlugin` provides `message.yml`; `PureCore` adds `config.yml`.
- `FileDispatcher` should create a manager only when at least one corresponding resource exists.
- The user asked for a concise helper in the existing `Strings` utility to combine resource declarations rather than repeating verbose `Arrays.copyOf(...)` in subclasses. Check current source to see whether this was completed.

### Known file-manager behavior

Known area: `Core/Common/src/main/java/me/ruasus/lrcore/common/external/storage/file/`

- `FileManager` provides the extension and default resources.
- `PureFileManager<T>` was designed around `MapManager<String,T>`, an associated `LRPlugin`, reader/writer parsing, template synchronization, and save/load/reload.
- YAML and JSON managers are format-specific config managers (SnakeYAML mapping nodes and JSON object representation respectively).
- Template sync restores missing static keys in template order, preserves extra user keys and reports them; dynamic missing keys are not inserted and dynamic extra keys are not warned.
- `SyncResult` tracks added/extra keys; added keys determine dirty state.
- YAML aliases/anchors should be rejected where required.
- Save writes a temporary `.tmp` file and uses atomic move where supported.
- Directory loading uses paths relative to the plugin data directory, removes the extension from map keys, ignores temp/backup files, and backs up/restores corrupt or empty parse results.
- Reload copies missing defaults and then loads the data directory.
- The failure type was renamed from `CorruptedFileException` to `FileAccessException`.
- `MapManager`/`SetManager` concurrency/bulk mutation designs were discussed; verify current code before relying on exact methods or implementation details.

## 4. Storage — design discussion and legacy-derived requirements

### Goal and ownership boundary

The design discussion aimed for one Core-owned storage service shared by all first-party plugins in a platform process:
- One runtime per platform JVM/process. Paper and Velocity processes each have their own Core runtime.
- One shared SQL pool/DataSource is intended, not one JDBC Connection shared across operations. Each operation borrows and returns its own connection.
- Core owns backend lifecycle. Individual plugins should not independently create/reload/close duplicate pools.
- Connection-pool sharing does not imply shared table ownership. They are independent decisions.

### Candidate concepts previously discussed

Potential responsibilities included:
- First-party `Storage` contract in `common.external.storage`, consumed by INTER/CHILD; runtime implementation and lifecycle management remain in `common.internal`. Do not expose this contract through public `LRCore`/`Core/API` to 3RD.
- `StorageManager` for provider selection, active runtime, reload, and lifecycle.
- Typed `Repository<K,V>` and `Schema<K,V>`.
- Internal storage-neutral backend, with SQL/file families only if they genuinely reduce duplication.
- Leaf-specific SQL `Dialect` and file `Format`.
- Provider registry using open method identifiers rather than a central closed enum/switch.

Do not create all these types by default. They are vocabulary for the design discussion, not a final accepted class layout.

Specific design points:
- Avoid storage-specific branching throughout common orchestration (`switch`, `instanceof`, capability flags, or unwrap escape hatches). Put real differences behind provider/backend/dialect/format contracts.
- An open method ID plus provider registry was preferred over a closed enum plus a central switch for extensibility.
- `Map<String,Object>` as neutral rows plus `Codec` for typed conversion was discussed but not decided.
- Repository semantics must be consistent across backends. Legacy use cases imply atomic conditional writes and upsert, not only basic CRUD.
- Repository calls can remain synchronous if callers own scheduling; do not accidentally run blocking storage work on a platform main thread.

### Schema lifecycle and hot-swap

Previously discussed target behavior:
- Core registers/owns backend lifecycle; plugins may contribute schemas but do not own the shared pool.
- Prepare all active schemas against a candidate backend before publishing it.
- Do not automatically delete tables/columns/data when a plugin unregisters. Destructive cleanup must be explicit.
- Replace the active backend as one complete runtime generation (settings, backend, dialect/format, pool/resources and lifecycle state), not as independently mutable static fields.
- Build and validate a candidate, prepare schemas, atomically publish it, stop new work on the old generation, drain in-flight operations/transactions, then close old resources.
- A failed candidate must leave the old runtime active.
- Repositories/facades should survive swaps; each operation should execute entirely against the generation it acquired.
- A lock around only selected query methods is insufficient if acquisition, schema prep, transactions or close bypass it. A generation-scoped lease/reference-count mechanism or equivalent was the direction discussed.
- Backend switching is not data migration. SQL-to-file or SQL-vendor transfer requires an explicit migration/import-export workflow.
- These are target behaviors to evaluate; do not preserve a flawed locking or generation design for compatibility.

### Accepted ownership and access decisions

- The `Storage` contract belongs in `Core/Common/external/storage` for INTER/CHILD. Runtime implementation and lifecycle management belong in `Core/Common/internal`; do not expose Storage through `LRCore` or `Core/API` to 3RD.
- Core owns the shared Storage runtime, backend lifecycle, connection pool, and schema-management mechanism.
- Each INTER owns and defines its own domain schemas/tables. Core must not own Auth, Vanish, Discord, or other INTER business tables.
- INTER plugins must not modify another INTER's schema or tables.
- Cross-INTER data access must go through the owning INTER's API/service. Do not directly query or join another INTER's tables.
- Each INTER manages transactions only within its own domain. No cross-INTER transaction support.
- The common Repository API must provide atomic insert-if-absent, upsert, and conditional update. These operations are required by legacy Auth and Vanish use cases; backends must preserve their atomic semantics.
- Schema evolution uses versioned migrations. Initial migrations may create tables; later schema changes require explicit versions and ordered execution. Do not infer destructive changes, type conversions, renames, or data transformations.
- Switching Storage backend replaces the runtime only. Do not automatically migrate data between backends; data transfer requires an explicit migration/import workflow.
- MessageBus is an independent service with a lifecycle separate from Storage. It may use Core-managed Storage connections/resources, but reconnect, subscriptions, dedicated connections, reload, and shutdown remain MessageBus responsibilities coordinated by Core.
- Third-party plugins may register custom Storage methods/backends through an extensible provider registry. Keep Storage method/backend distinct from SQL dialect; do not use a closed enum/switch as the complete provider list.

### Current contract implementation

- `common.external.storage.Storage` declares `<K, V> Repository<K, V> register(LRPlugin plugin, Schema<K, V> schema)` and `void unregister(LRPlugin plugin)`.
- `register` associates a plugin-owned schema with its repository. `unregister` removes that plugin's registrations, never its persisted data; repeated unregister must be safe.
- `Schema` and `Repository` are not yet implemented. Their contracts and the `Migration` design remain open.

### Legacy evidence behind the decisions

- Both legacy versions show no cross-INTER transaction use case.
- Auth registration uses conditional update followed by insert-ignore; Vanish uses upsert. These establish the need for atomic conditional writes and upsert in the shared Repository contract.
- Both legacy SQL implementations create tables and add missing columns, but neither provides versioned migrations. Versioned migrations are selected to make future schema changes explicit and ordered.
- Both legacy implementations replace the DataSource/runtime on backend reload and provide no automatic data transfer. Keep backend switching separate from data migration.
- The root implementation ties CoreMessenger closely to CoreRDBMS. The another experiment separates MessageBus and includes polling plus PostgreSQL LISTEN with a dedicated connection. The independent service lifecycle is the cleaner ownership boundary.
- The another version's Database selection uses enum/switch and has no third-party provider registration. Replace that closed selection model with an extensible registry; distinguish backend methods from SQL dialects.

### Remaining design work

- The decisions above are closed. Continue consolidating legacy-derived ideas and checking their implications against current LangRong architecture before changing implementation files.
- Do not reopen these decisions without new concrete evidence or an explicit user request.
- Candidate class names and layering elsewhere in this section remain vocabulary, not an approved class layout.
 
### Messaging is not ordinary repository CRUD

- Polling message bus is a separate consumer with its own lifecycle.
- PostgreSQL `LISTEN` uses a dedicated long-lived connection; do not treat it as an ordinary short-lived pool checkout.
- A message component may share the Core SQL pool if configuration/runtime matches, but subscriptions, dedicated connections, reconnect, reload, and shutdown still need explicit lifecycle ownership.

## 5. What legacy LangRong taught us

Inspected legacy main branch at `d7282fb1ca7f63ed554e25f7c2148c961793a8c7`.

### Main implementation

Useful references:
- [CoreRDBMS](https://github.com/Ruasus/LangRong-old/blob/d7282fb1ca7f63ed554e25f7c2148c961793a8c7/Core/Common/src/main/java/me/ruasus/lrcore/common/managers/CoreRDBMS.java)
- [Paper BaseRDBMS](https://github.com/Ruasus/LangRong-old/blob/d7282fb1ca7f63ed554e25f7c2148c961793a8c7/Core/Paper/src/main/java/me/ruasus/lrcore/paper/managers/BaseRDBMS.java)
- [Velocity BaseRDBMS](https://github.com/Ruasus/LangRong-old/blob/d7282fb1ca7f63ed554e25f7c2148c961793a8c7/Core/Velocity/src/main/java/me/ruasus/lrcore/velocity/managers/BaseRDBMS.java)
- [Auth RDBMS manager](https://github.com/Ruasus/LangRong-old/blob/d7282fb1ca7f63ed554e25f7c2148c961793a8c7/Auth/Paper/src/main/java/me/ruasus/lrauth/paper/managers/RDBMSManager.java)
- [Discord RDBMS manager](https://github.com/Ruasus/LangRong-old/blob/d7282fb1ca7f63ed554e25f7c2148c961793a8c7/Discord/Paper/src/main/java/me/ruasus/lrdiscord/paper/managers/ManagerRDBMS.java)
- [Vanish RDBMS manager](https://github.com/Ruasus/LangRong-old/blob/d7282fb1ca7f63ed554e25f7c2148c961793a8c7/Vanish/Velocity/src/main/java/me/ruasus/lrvanish/velocity/managers/ManagerRDBMS.java)

Findings:
- Legacy `CoreRDBMS` held a static Hikari pool/config. Core Paper and Core Velocity each managed one pool in their own process; INTER plugins called Core's pool instead of creating their own.
- Legacy Core created `lr_players` and `lr_servers`; Auth, Discord and Vanish independently added columns to those shared tables through `CoreRDBMS.table(...)`.
- `lr_players` included Auth UUID/password fields, Discord `discord_id`, and Vanish `vanish`. `lr_servers` included Core ID/display/max-player fields and Discord webhook fields.
- The helper added missing columns but retained extras. This was additive, but ownership, migration, collisions, and plugin removal were ambiguous.
- Core reloaded the pool in its lifecycle hook; INTER plugins independently ensured their tables/columns in their own reload hooks. A redesigned manager should coordinate schema preparation.
- Main legacy reload built a new pool then swapped/closed the old one, but query/update paths did not comprehensively lock. The basic build-before-swap idea is useful; the implementation was not safe to copy.

### root/another experiment

Useful references:
- [SQL](https://github.com/Ruasus/LangRong-old/blob/d7282fb1ca7f63ed554e25f7c2148c961793a8c7/another/Core/Common/src/main/java/me/ruasus/lrcore/common/external/storage/sql/SQL.java)
- [Database](https://github.com/Ruasus/LangRong-old/blob/d7282fb1ca7f63ed554e25f7c2148c961793a8c7/another/Core/Common/src/main/java/me/ruasus/lrcore/common/external/storage/Database.java)
- [ServerRepository](https://github.com/Ruasus/LangRong-old/blob/d7282fb1ca7f63ed554e25f7c2148c961793a8c7/another/Core/Common/src/main/java/me/ruasus/lrcore/common/internal/global/storage/ServerRepository.java)
- [SqlServerRepository](https://github.com/Ruasus/LangRong-old/blob/d7282fb1ca7f63ed554e25f7c2148c961793a8c7/another/Core/Common/src/main/java/me/ruasus/lrcore/common/internal/global/storage/sql/SqlServerRepository.java)

Findings:
- The experiment used a Database abstraction and static SQL helper. Reload built a new DataSource before swapping and used read/write locks for query/update paths.
- Reusable concept: construct/validate the candidate then publish it.
- Do not copy static-global state, closed enum/switch, separate dialect/pool publication, or incomplete lock coverage (such as paths through connection/table).
- The Repository experiment was not shown to be wired into runtime; do not treat it as a proven design.

### Real legacy use cases

- Auth: conditional registration (update password only when NULL, otherwise insert), retrieve/change/unregister.
- Discord: player/server metadata.
- Vanish: upsert state.
- Core: server/player data and message polling.
- Auth scheduled synchronous SQL calls asynchronously. Scheduling can remain a caller decision unless a new execution model is deliberately designed.

Messaging references:
- [CoreMessenger](https://github.com/Ruasus/LangRong-old/blob/d7282fb1ca7f63ed554e25f7c2148c961793a8c7/Core/Common/src/main/java/me/ruasus/lrcore/common/managers/CoreMessenger.java)
- [PollingMessageBus](https://github.com/Ruasus/LangRong-old/blob/d7282fb1ca7f63ed554e25f7c2148c961793a8c7/another/Core/Common/src/main/java/me/ruasus/lrcore/common/external/messaging/sql/PollingMessageBus.java)
- [PostgresMessageBus](https://github.com/Ruasus/LangRong-old/blob/d7282fb1ca7f63ed554e25f7c2148c961793a8c7/another/Core/Common/src/main/java/me/ruasus/lrcore/common/external/messaging/sql/PostgresMessageBus.java)

## 6. Last inspected storage source state

Historical source snapshot `45e7da9191b801c69cb9f33584359a4ba8c2fc5f`:
- Present storage-related files included `Method.java`, `StorageException.java`, `sql/Dialect.java`, H2/SQLite/MariaDB/MySQL/PostgreSQL dialect classes, and file config managers/dispatcher.
- `Method.Type` was a closed enum with EMBEDDED, FILE, RELATIONAL and H2, SQLITE, JSON, HOCON, YAML, TOML, MARIADB, MYSQL, POSTGRESQL values.
- `Dialect` declared driver provisioning and identifier quoting; the SQL dialect classes were not complete storage backends.
- The tree did not contain `Schema`, `Settings`, `Repository`, `Storage`, `StorageManager`, `SQLStorage`, `FileStorage`, or `CoreServerRecord`.
- `Dialect.java` imported Schema/Settings types absent from the inspected tree. The storage implementation was incomplete/inconsistent at that snapshot.
- `FileDispatcher`, `PureFileManager`, `JSONManager`, and `YAMLManager` were config/template managers, not data repositories.


## 7. Small code-style details

- Avoid unnecessary blank lines; keep closely related fields together.

## 8. Platform scheduling reference — LuckPerms

Inspected LuckPerms at commit `6505d454bc5fa2c5114a075c5be283bb5f2d183e`.

Useful references:
- [SchedulerAdapter](https://github.com/LuckPerms/LuckPerms/blob/6505d454bc5fa2c5114a075c5be283bb5f2d183e/common/src/main/java/me/lucko/luckperms/common/plugin/scheduler/SchedulerAdapter.java)
- [JavaSchedulerAdapter](https://github.com/LuckPerms/LuckPerms/blob/6505d454bc5fa2c5114a075c5be283bb5f2d183e/common/src/main/java/me/lucko/luckperms/common/plugin/scheduler/JavaSchedulerAdapter.java)
- [LuckPermsBootstrap](https://github.com/LuckPerms/LuckPerms/blob/6505d454bc5fa2c5114a075c5be283bb5f2d183e/common/src/main/java/me/lucko/luckperms/common/plugin/bootstrap/LuckPermsBootstrap.java)
- [BukkitSchedulerAdapter](https://github.com/LuckPerms/LuckPerms/blob/6505d454bc5fa2c5114a075c5be283bb5f2d183e/bukkit/src/main/java/me/lucko/luckperms/bukkit/BukkitSchedulerAdapter.java)
- [FoliaSchedulerAdapter](https://github.com/LuckPerms/LuckPerms/blob/6505d454bc5fa2c5114a075c5be283bb5f2d183e/bukkit/src/main/java/me/lucko/luckperms/bukkit/FoliaSchedulerAdapter.java)
- [BungeeSchedulerAdapter](https://github.com/LuckPerms/LuckPerms/blob/6505d454bc5fa2c5114a075c5be283bb5f2d183e/bungee/src/main/java/me/lucko/luckperms/bungee/BungeeSchedulerAdapter.java)

Findings:
- LuckPerms defines one common `SchedulerAdapter` contract in its common module and exposes it through the platform bootstrap's `getScheduler()`. This is an internal cross-platform contract, not the public LuckPerms third-party API.
- The common contract provides an async `Executor`, async delayed/repeating tasks, lifecycle shutdown methods, and `executeSync(Sender context, Runnable)`.
- `executeSync` has a common default that falls back to async. Platform adapters override it where a synchronous/context-aware scheduler exists.
- Bukkit's adapter maps sync execution to Bukkit's synchronous scheduler.
- Folia's adapter overrides context dispatch: entity senders use the entity scheduler; block command senders use the block's region scheduler; console senders use the global region scheduler; proxied senders unwrap to their callee. Unknown sender types are rejected instead of guessed.
- Bungee's adapter supplies async execution and delayed/repeating tasks; it does not pretend to provide a Minecraft main-thread scheduler.
- LuckPerms detects Folia in its Bukkit bootstrap and selects the Folia adapter, keeping common code independent of Folia APIs.
- Its Java adapter owns a scheduled executor for delayed/repeating work and a worker pool for async execution. Scheduler tasks and worker executor have separate shutdown responsibilities.

Design lessons for LangRong:
- Prefer a single common scheduler abstraction exposed through the platform bootstrap/Core platform services, with platform-specific implementations selected by bootstrap. Keep platform APIs out of Common/API.
- The common contract should model execution context rather than promise one universal main thread. A context-aware dispatch method is more general than separate hard-coded global/player/region methods when the context can identify the target.
- Do not introduce `LRLocation` solely for scheduling. Add location/region context only when a real API needs it.
- Keep async execution, delayed/repeating scheduling, context-aware platform dispatch, and their lifecycle ownership explicit. Do not assume Storage's database executor and the platform scheduler are the same executor.
- This is a reference pattern and design input, not approval to copy LuckPerms' exact class names, Sender model, method signatures, executor sizing, or lifecycle wholesale. Evaluate against LangRong's own audience/player/context abstractions before fixing the API.


## 9. Current storage source update

At commit `6e8a28e2ef0810a9451b603e89c29ea1be1edf51`, `Core/Common/src/main/java/me/ruasus/lrcore/common/external/storage/Storage.java` was added with the `register` and `unregister` contract described above. `Schema` and `Repository` remain absent at this point.
