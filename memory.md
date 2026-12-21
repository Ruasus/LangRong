# LangRong — project memory

> This file supplements the fixed session instructions. The session sequence is: read the servicemember skill, read `.md`, then read this file. Do not repeat the generic workflow, role instructions, architecture principles, terminology, or formatting rules already defined by those fixed sources. If something here appears to conflict with `.md`, follow `.md` unless a newer explicit user instruction says otherwise.

## 1. Design latitude specific to this project

- The project is not in production and has no live users; migration cost is low.
- The user is not asking the assistant to blindly follow the user's proposed architecture. Treat user proposals as ideas to evaluate, not binding design constraints, unless the user explicitly makes a particular constraint mandatory.
- Existing files, APIs, and architecture may be replaced or deleted when a cleaner design has higher ROI. Do not preserve a weak abstraction merely because it already exists or because it was previously discussed.
- Legacy code is evidence of behavior and requirements, not a blueprint. Extract useful ideas; do not port its architecture or code wholesale.
- Keep a distinction between an architecture recommendation and an accepted decision. The table-ownership and cross-plugin query questions below are still open.

## 2. Current repository reference

- Active repository: [Ruasus/LangRong](https://github.com/Ruasus/LangRong), branch `main`.
- Legacy reference: [Ruasus/LangRong-old](https://github.com/Ruasus/LangRong-old), with the main/root implementation and `root/another`.
- Last verified active HEAD: `ad105d48522a03ad4c0455596b965721df6adf41` — `Rewrite memory as a complete project handoff`.
- The two commits immediately preceding it, `6cadb21` and `ad105d4`, changed only `memory.md`. The most recent source snapshot referenced below was inspected at `45e7da9191b801c69cb9f33584359a4ba8c2fc5f`.
- This is a snapshot of the areas previously inspected, not a claim about the live tree. Verify current HEAD and affected files before making code claims or changes.

## 3. LangRong-specific architecture context

### Core lifecycle and services

- Core is the runtime owner for services shared by first-party plugins.
- `LRCore` exposes managers such as `LRPlayerManager` and `LRServerManager`. The intended implementation used `ImplLRPlayerManager` and `ImplLRServerManager`, with `PureAPIProvider<?> apiProvider` and `PureEventBus<?, B> eventBus`. Keep manager fields together with the API/event infrastructure.
- `LRPluginBootstrap` is the platform-facing bootstrap contract. Known members include `getType`, `getVersion`, `getDataDirectory`, `getPluginLogger`, `getResourceStream`, and the required `isPluginEnabled(String)`.
- Plugin disable should be idempotent. Avoid introducing a universal `shutdown()` method into a cross-platform contract without a concrete need; platform lifecycle differences (notably Bungee/Velocity) made that questionable.
- Core should coordinate shutdown of its child plugins. Do not assign that responsibility to a plugin-specific manager such as an Auth manager.
- Hub's `Common` layer was justified by genuinely shared behavior, including `getPluginName()` returning `LRHub`. Do not force Paper/Purpur through Bukkit when they need distinct overrides.

### Events, hooks, and integrations

- The common event bus design was `PureEventBus<P, B extends LRPluginBootstrap>`, implementing `EventPublisher` and `AutoCloseable`, with plugin subscriptions, hierarchy/cache handling, and `shouldPost` support.
- `EventPublisher.shouldPost(...)` is part of that design.
- A previously chosen hook package was `common.internal.global.hook`.
- Hook availability checks should go through `bootstrap.isPluginEnabled(...)`.
- `LuckPermsHook` should obtain `LuckPermsProvider.get()` when used rather than retaining a cached provider field.
- Keep interfaces and abstractions to actual consumer needs.

### Player and command API ideas

These are design directions, not proof that each type exists in the current source:
- Candidate audience model: `LRAudience`, `LROnlinePlayer`, `LROfflinePlayer`, and `LRConsole`.
- Commands should accept `LRAudience` where both players and console are valid senders.
- `LRPlayer` manager should not retain console/offline objects without an active player session.
- The intentionally narrow first command API was `CommandNode.literal(String)` and `CommandNode.permission(String)`.
- PlaceholderAPI's `%lr_player_name%` has a Bukkit Player limitation; platform-neutral audience/context design must account for this rather than assume Bukkit. MiniMessage contexts also need to fit the audience model.

## 4. Configuration resources and file managers

Configuration/template management and persistent application data are separate domains. Do not reuse config managers as the data-storage backend.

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

These are project-specific requirements and design notes. Re-evaluate the actual implementation if a cleaner approach has better ROI.

## 5. Storage — design discussion and legacy-derived requirements

### Goal and ownership boundary

The design discussion aimed for one Core-owned storage service shared by all first-party plugins in a platform process:
- One runtime per platform JVM/process. Paper and Velocity processes each have their own Core runtime.
- One shared SQL pool/DataSource is intended, not one JDBC Connection shared across operations. Each operation borrows and returns its own connection.
- Core owns backend lifecycle. Individual plugins should not independently create/reload/close duplicate pools.
- Connection-pool sharing does not imply shared table ownership. They are independent decisions.
- These are design goals, not an instruction to preserve an existing Storage API. Reassess the entire architecture if a simpler and cleaner model has better ROI.

### Candidate concepts previously discussed

Potential responsibilities included:
- Stable Core-exposed `Storage` facade.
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

### Table ownership: current recommendation, not final decision

Two models were under discussion:
1. INTER plugins contribute fields to shared tables.
2. Each INTER owns its own tables.

**Current assistant recommendation:** default to per-INTER tables while sharing the Core-owned backend/pool and stable storage service. Use common entity keys such as player UUID or server ID where relationships are needed. This recommendation has not been accepted as a final user decision.

Illustrative split:
- `auth_players`: UUID and authentication data.
- `discord_players`: UUID and Discord identity.
- `vanish_players`: UUID and vanish state.
- `core_servers`: server ID and persistent fields genuinely owned by Core.
- `discord_servers`: server ID and Discord webhook data.

Do not create a Core table just to hold an identity key another domain already uses. A hybrid model remains possible: Core-owned base data where Core truly owns it, plus INTER-owned domain tables.

If shared-table contributions are ultimately chosen, require explicit field ownership, collision handling, migration, updates limited to each plugin's fields, and no automatic deletion on plugin removal. SQL and file backends would need equivalent semantics.

### Open storage questions

- Can one INTER directly query/join data owned by another INTER through the shared Storage API, or must it use the owning plugin's service/API?
- Is a cross-domain read model/query service needed?
- Who owns transaction boundaries when an operation changes records from multiple plugin domains?
- What atomic operations are needed by actual consumers across SQL and file backends?
- What is the cleanest schema/migration model?
- How should dedicated messaging resources interact with storage reload?

Do not silently resolve these as if a decision already exists. Derive the answer from actual use cases and coupling costs.

### Messaging is not ordinary repository CRUD

- Polling message bus is a separate consumer with its own lifecycle.
- PostgreSQL `LISTEN` uses a dedicated long-lived connection; do not treat it as an ordinary short-lived pool checkout.
- A message component may share the Core SQL pool if configuration/runtime matches, but subscriptions, dedicated connections, reconnect, reload, and shutdown still need explicit lifecycle ownership.

## 6. What legacy LangRong taught us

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

## 7. Last inspected storage source state

At source snapshot `45e7da9191b801c69cb9f33584359a4ba8c2fc5f`:
- Present storage-related files included `Method.java`, `StorageException.java`, `sql/Dialect.java`, H2/SQLite/MariaDB/MySQL/PostgreSQL dialect classes, and file config managers/dispatcher.
- `Method.Type` was a closed enum with EMBEDDED, FILE, RELATIONAL and H2, SQLITE, JSON, HOCON, YAML, TOML, MARIADB, MYSQL, POSTGRESQL values.
- `Dialect` declared driver provisioning and identifier quoting; the SQL dialect classes were not complete storage backends.
- The tree did not contain `Schema`, `Settings`, `Repository`, `Storage`, `StorageManager`, `SQLStorage`, `FileStorage`, or `CoreServerRecord`.
- `Dialect.java` imported Schema/Settings types absent from the inspected tree. The storage implementation was incomplete/inconsistent at that snapshot.
- `FileDispatcher`, `PureFileManager`, `JSONManager`, and `YAMLManager` were config/template managers, not data repositories.

Re-inspect live source before using this snapshot; later commits may have changed it.

## 8. Java preferences not already in `.md`

- Use 2-space indentation.
- Align continuation lines in multiline calls/constructors to the user's examples.
- Put a three-line Javadoc containing `{@inheritDoc}` before every Java `@Override`, unless it already exists or the user explicitly directs otherwise.
- Avoid unnecessary blank lines; keep closely related fields together.
