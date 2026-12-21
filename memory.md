# LangRong — persistent project memory

> This file is the complete hand-off for a fresh session. Assume no prior conversation is available. Read this file first, then verify the live repository state before acting. Do not treat undocumented assumptions, old suggestions, or the current source tree as immutable requirements.

## 1. Project identity and goals

- Active repository: **Ruasus/LangRong** — https://github.com/Ruasus/LangRong
- Legacy reference repository: **Ruasus/LangRong-old** — https://github.com/Ruasus/LangRong-old
- The legacy repository contains two relevant implementations: the main/root version and **root/another**.
- Main third-party references when needed: LuckPerms, TAB by NEZAMY, and ProAntiTab by Raysz_YT.
- This is a multi-module Minecraft plugin monorepo. It is incomplete and being designed/ported incrementally. Do not assume a module or abstraction is finished merely because a file exists.
- Intended platform range includes Bukkit, Paper, Purpur, BungeeCord, Velocity, Fabric, Forge, etc. Storage targets may include MySQL, MariaDB, Redis, PostgreSQL, H2, SQLite, and file formats.

### Highest-priority design principle

The project is **not in production**: there are no live users and migration cost is low.

The user does not require the assistant to preserve the user's proposed design, nor to preserve existing files or architecture. Independently evaluate designs and challenge assumptions. Replace or delete existing architecture whenever the ROI is higher and the replacement gives a cleaner, more coherent design. Prefer correcting the architecture now over accumulating technical debt for backward compatibility or attachment to existing code.

This permission is real: do not defend current code merely because it exists, and do not treat the legacy implementation as a template to copy. Use legacy code to learn requirements, behavior, and useful ideas; do not port its structure or code wholesale.

Keep these distinctions:
- Architecture/design work should be independently reasoned and may recommend a full redesign.
- Actual repository edits must still respect the scope authorized for the current task. Do not silently bundle unrelated changes.
- When the user supplies code for a narrowly scoped edit, do not opportunistically redesign unrelated parts. When the user asks for architecture/design, give an independent recommendation rather than simply echoing the user's idea.
- A recommendation in a discussion is not automatically an accepted decision. Clearly label decisions, recommendations, hypotheses, and open questions.

## 2. Repositories, sync, and transaction workflow

### Repositories

- **LangRong** is the active project.
- **LangRong-old** is a reference only; it has **root** and **root/another**.
- All repositories may change after every prompt. Prefer GitHub tools; web search is the last fallback.
- Do not re-clone a usable repository.

### Before each repository task

1. Fetch/sync the current repository state.
2. Check branch, HEAD, and differences since the last known state.
3. Distinguish committed changes from uncommitted/proposed changes. Never assume code mentioned in a conversation has been committed.
4. Re-read only changed or affected files and the directly relevant dependencies/call sites.
5. Define the requested scope, perform only that transaction, then inspect the resulting diff and verify it.

Each requested change is a separate transaction. Do not carry an earlier proposed change into a later transaction unless it was committed or explicitly requested again. Do not repeatedly dump entire files or repository trees; search by module, dependency, symbol, and call flow.

### Authorization and scope

- Do not modify files or content outside the approved scope.
- Do not add methods or helpers unless the user explicitly authorizes them. An explicit request for a helper is authorization for that helper, not for unrelated refactoring.
- Push only when the user's current authorization rule is satisfied. The latest explicit project workflow says both: the prompt begins with **push:** and the user explicitly authorizes the push. A prompt such as “push: update memory.md and push it” satisfies both.
- If a push was made without authorization, roll it back immediately.
- Do only what the available access permits. Be truthful about uncompleted verification or unavailable tooling.

### Investigation style

- Investigate iteratively. When the user asks for findings one at a time, report only the first finding and wait.
- Keep findings traceable as (repository, commit, path, symbol, conclusion).
- Do not repeat questions that have already been answered.
- Prioritize correctness and architecture over token savings, but keep user-facing updates concise.

## 3. Roles and terminology

### Plugin categories

Use these terms consistently:
- **INTER**: the user's first-party/internal plugin family, such as Core, Auth, Vanish, Discord, Hub, Shield, Custom, etc.
- **CHILD**: internal plugins that operate without Core, as distinguished in the project instructions.
- **3RD / Bên 3**: third-party/external plugins.
- In conversation, **Con** may refer to a first-party plugin other than Core. Confirm from context if the distinction matters.

Core is the central plugin/runtime owner. INTER plugins should normally consume Core-provided shared services rather than privately creating duplicate infrastructure.

### Repository access boundaries

Use the latest naming:
- **Plugin/.../internal**: implementation private to that plugin, organized by supported platform.
- **Plugin/.../external**: code owned by the project and shared for use by internal plugins.
- **Plugin/API**: API exposed to both internal and third-party plugins.

Do not regress to older self/shared naming. The key distinction is who may depend on the code, not whether the code is technically reusable.

### Architecture pattern

The project follows Hexagonal Architecture.

Implementation hierarchy:
- **Pure**: platform-independent base.
- **Abs**: abstract base extending Pure; use only when genuinely shared by multiple platforms within a category.
- **Impl**: concrete implementation extending Abs or Pure; omit the extra Impl layer if only one platform implementation exists.

Avoid both duplicated platform code and low-value abstractions. Paper/Purpur should be treated as their own platform overrides where appropriate, not forced through Bukkit just to reuse a class. The user refers to the Bungee platform as “Bungee”; do not invent a special platform category name.

### Design principles

- Avoid send-later/delayed-tick patterns for cross-JVM synchronization.
- Minimize polling; prefer an appropriate push/event mechanism when supported, without overcomplicating the design.
- Design for extension across platforms and storage types, but do not add abstractions that do not earn their cost.
- YAML/JSON configuration files are customizable user templates, not immutable internal constants.
- Minimize cross-platform duplication.
- Prefer clear lifecycle ownership and explicit boundaries over static global state and hidden coupling.

## 4. User workflow and code conventions

### Communication

- User generally communicates in Vietnamese and prefers terse, direct, service-member-style answers.
- Put the path/class/verdict first when reviewing code.
- Do not repeat the repository tree or investigation trail unless requested.
- When iterating through a review, provide only the requested finding.
- Avoid unsolicited redesign in a narrow code transaction, but do not mistake that for a ban on architectural redesign when the user asks for design work.
- Do not address the user by account name.

### Java formatting

- Indent with 2 spaces.
- Continuation lines in multiline calls/constructors follow the user's aligned examples.
- Before every Java @Override, include a three-line Javadoc block containing {@inheritDoc}, unless that block is already present or the specific task explicitly requires otherwise.
- Import order: standard library, third-party libraries, then project packages. Alphabetical within each group, with a blank line between groups.
- Avoid unnecessary blank lines.
- Field declaration order: static final, then static, then instance fields.
- Constructor/factory order: static factory, primary constructor, overloaded constructors, then initialization methods.
- Method order: public/override methods, getters/setters, protected/package-private methods, private methods, then Object overrides.
- Nested type order: interface, enum, record, class, annotation, then other types.
- Within a group, prioritize visibility (public, protected, package-private, private), execution flow, method kind (abstract, default, concrete), then alphabetical order.
- Keep code minimal and consistent. Do not add speculative methods, escape hatches, or convenience abstractions without authorization.

## 5. Module and Core architecture context

### Module family and build context

Known first-party plugin modules include Core, Auth, Custom, Discord, Hub, Shield, and Vanish. Verify the current Gradle tree and versions before editing; this list is contextual, not a claim that every module is present or complete at every HEAD.

Known build conventions from prior project work:
- Gradle Kotlin DSL.
- Group: ruasus.langrong.
- Shadow plugin: com.gradleup.shadow version 9.6.1.
- API target was moving toward 26.4; verify the current build files before changing it.
- Plugin versions previously aligned at 1.0.0 for Auth/Core/Custom/Discord/Hub/Shield/Vanish.
- Core shaded jar naming was LRCore-Bukkit-ver.jar.
- Relocation prefixes for bundled dependencies were under me.ruasus.lrcore.relocate.* (including Jedis, HikariCP, SnakeYAML, MariaDB/MySQL/PostgreSQL drivers). Verify existing Gradle configuration before applying any relocation.

### Core and plugin lifecycle

- LRCore exposes managers through getters, including LRPlayerManager and LRServerManager.
- The intended implementation arrangement previously used ImplLRPlayerManager and ImplLRServerManager, alongside PureAPIProvider<?> apiProvider and PureEventBus<?, B> eventBus. Keep related manager fields together; do not insert arbitrary blank separation between the manager fields and API/event infrastructure.
- LRPluginBootstrap is the platform-facing bootstrap contract. Known members include getType, getVersion, getDataDirectory, getPluginLogger, and getResourceStream; isPluginEnabled(String) was also required by the user's design.
- Plugin shutdown/disable should be idempotent.
- Do not add one generic shutdown() hook to a cross-platform contract without a clear lifecycle reason; Bungee/Velocity lifecycle differences made that abstraction questionable.
- Core should own lifecycle coordination for its child plugins. Do not make an Auth-specific manager responsible for shutting down all child plugins.
- PureLRPlugin is the shared plugin layer; platform bootstraps/implementations own platform-specific lifecycle details.

### Hub/platform pattern

- Hub uses a Common layer when common behavior is real (for example, getPluginName() returns LRHub).
- Paper/Purpur should be supported as deliberate platform overrides.
- Use Pure and the necessary Abs layers according to actual shared implementation, not by rote.
- Bungee and Velocity variants belong in their own platform modules where needed.

### API, events, and hooks

- Core's API-provider and event-bus infrastructure is shared centrally.
- PureEventBus<P, B extends LRPluginBootstrap> is intended to implement EventPublisher and AutoCloseable, and manage plugin subscriptions, hierarchy/cache behavior, and whether an event should be posted.
- EventPublisher.shouldPost(...) is part of the event-publication design.
- Keep event and hook packages aligned with the platform-independent/common boundary. A previously specified hook package was common.internal.global.hook.
- Hook enable checks should use the bootstrap's isPluginEnabled(...) rather than assuming an optional plugin is always present.
- LuckPermsHook should resolve LuckPermsProvider.get() when used instead of retaining a cached provider field.
- Keep the number of interfaces and layers small unless a real consumer requires them.

### Player and command direction

This is design context, not proof that all types already exist:
- The user considered LRAudience, LROnlinePlayer, LROfflinePlayer, and LRConsole.
- Commands should accept LRAudience where the command can target players and console.
- LRPlayer manager should not retain no-session console/offline objects.
- Initial command port was deliberately small: CommandNode.literal(String) and CommandNode.permission(String).
- PlaceholderAPI %lr_player_name% has a Bukkit Player limitation; MiniMessage/context design needs to account for platform-neutral audiences rather than assuming Bukkit everywhere.

## 6. Configuration resource and file-manager design

Configuration files and persistent application data are separate concerns. Do not repurpose config resource managers as the data-storage backend.

### Plugin resource declaration

- Resource provisioning belongs in the plugin contract (provideResources() was explicitly requested back in the interface).
- Resource names may be exact file names such as config.yml, message.yml, a.json, a.yaml, or directory names such as a.
- PureLRPlugin's default resources were intended to include message.yml; PureCore adds config.yml to the superclass resources.
- A FileDispatcher should instantiate a manager only if at least one matching resource is actually provided by the plugin.
- The user rejected repeated verbose Arrays.copyOf(...) concatenation in subclasses and requested a concise helper in the existing Strings utility to combine resource declarations. Check current source before assuming whether that helper has been implemented.

### File manager concepts and behavior

Known file-manager area:
Core/Common/src/main/java/me/ruasus/lrcore/common/external/storage/file/

The file/config manager design included:
- FileManager with getExtension() and default-resource provisioning.
- PureFileManager<T> extending MapManager<String,T> and implementing FileManager.
- It is associated with an LRPlugin, parses/writes through reader/writer abstractions, synchronizes defaults against user files, and supports save/load/reload.
- YAML and JSON managers are format-specific config managers. YAML uses SnakeYAML mapping nodes; JSON uses a JSON object representation.
- Configuration manager synchronization uses a template and dynamic-key set. Missing static keys are restored at the template's position; extra user keys are preserved and reported; dynamic missing keys are not inserted and dynamic extra keys are not warned.
- SyncResult records added and extra keys; the dirty state is based on added keys.
- Parse should reject YAML aliases/anchors where required.
- Save uses a temporary .tmp file and atomic move where supported.
- Directory loading uses paths relative to the plugin data directory, removes extensions from map keys, ignores temporary/backup files, and handles corrupt or empty parse results through backup/restore behavior.
- Reload copies missing defaults, then loads the data directory.
- A file access failure type was named FileAccessException; an earlier CorruptedFileException naming was superseded.
- MapManager/SetManager were intended to use concurrent backing collections and provide controlled bulk mutation operations. Verify current implementations before editing.

These are config/template-management ideas. The application data backend (JSON/file repository storage) must have its own abstraction and lifecycle.

## 7. Storage architecture — design space and current recommendation

### Purpose and ownership

The goal is one coherent storage service for all INTER plugins on a platform process, supporting interchangeable SQL and file backends, explicit schemas/repositories, and safe backend replacement.

- One platform process has one Core-owned StorageManager and one stable Storage facade shared by the process's INTER plugins.
- Paper and Velocity are separate JVM/process instances; each has its own Core runtime and its own active storage generation.
- INTER plugins obtain repository/service access from Core. They do not independently own, open, reload, or close the shared backend or connection pool.
- One shared SQL pool is not one shared JDBC Connection. Use one Hikari DataSource/pool; each operation borrows and returns its own connection.
- Pool sharing and table sharing are independent decisions. Never argue for shared tables merely because plugins share a pool.

### Intended conceptual layers (not yet accepted as a final class layout)

Possible responsibility split:
- Storage: stable facade exposed by Core.
- StorageManager: owns provider selection, active generation, reload/swap, and lifecycle.
- Repository<K,V>: typed operations for a domain/schema.
- Schema<K,V>: describes table/collection identity, key and value mapping, columns/fields, codecs, and schema preparation needs.
- Internal Backend: storage-neutral execution boundary.
- Reusable backend families such as AbsSQLBackend and AbsFileBackend where meaningful.
- Leaf SQL Dialect and file Format/serializer implementations.
- StorageProvider registry: maps an open method identifier to a backend factory.

These names are design vocabulary, not a mandate to create every class. Choose the smallest coherent architecture. The user allows replacing the current storage architecture entirely if the ROI and cleanliness are better.

### Extensibility and backend neutrality

- Prefer an open method identifier (for example, a stable string ID) plus provider registry over a closed enum and central switch, so new storage providers do not require edits throughout common orchestration.
- Do not write common code that branches on a storage identity using if, switch, instanceof, capability flags, or an unwrap escape hatch. Put format/dialect differences behind the provider, family implementation, leaf implementation, or contract data.
- A neutral row representation was discussed as Map<String,Object> with a Codec mapping typed values to/from rows. This is a candidate design, not a final API decision.
- A new value type should normally be supported by a codec/converter, without changing every backend. A new physical storage type may require a provider and leaf implementation.
- SQL/file implementations should honor the same repository semantics. Do not make INTER code branch by backend.
- Generic CRUD may not satisfy all real call sites. Legacy behavior includes conditional password registration and upsert. Define required atomic operations/transaction semantics before finalizing the repository API.
- Repository operations may remain synchronous; callers own scheduling. Do not run blocking storage work on a platform main thread by accident.

### Table and schema ownership debate

Do not confuse:
1. Runtime ownership: Core owns a shared pool/backend per process.
2. Table ownership: one table may be owned by Core or contributed to by multiple INTER plugins, or each INTER can own its own tables.

Legacy LangRong used shared tables, but that is evidence of past behavior, not proof that it is the best design now.

**Current recommendation to evaluate, not a user-approved final decision:** default to tables owned by each INTER plugin, while using shared entity keys (player UUID, server ID) where relations are needed. This gives clear ownership, migration boundaries, and plugin removal behavior. Continue sharing the same Core-owned pool and Storage facade.

Illustrative separation:
- auth_players: UUID + authentication/password data.
- discord_players: UUID + Discord identity.
- vanish_players: UUID + vanish state.
- core_servers: server ID + Core-owned display/max-player data, only if Core genuinely owns this persistent data.
- discord_servers: server ID + Discord webhook data.

Do not create a Core table just to hold a UUID that is already the identity key of another domain. A common identifier does not imply common table ownership.

If genuine domain aggregation justifies a shared table, design explicit schema contributions:
- Every field/column has an explicit owner.
- Contributions are combined before table creation/migration.
- Column collisions are rejected or explicitly resolved.
- An INTER update changes only fields it owns and cannot overwrite another plugin's fields.
- Unregistering a plugin never silently drops its columns/data.
- SQL and file backends must preserve equivalent ownership semantics.
- Migration and deletion/cleanup are explicit operations.

A hybrid is possible: Core-owned base tables only for real Core data; INTER-specific extension tables for plugin-owned data. Choose based on domain boundaries, consistency, migration, removal, and query patterns — not on table count alone.

### Cross-plugin relations and queries — open question

Still undecided:
- May an INTER repository directly query/join data owned by another INTER through the shared Storage API?
- Or must cross-plugin interactions go through the owning plugin's service/API?
- If reporting or read composition needs multiple domains, should there be a read model/query service?
- If one operation modifies multiple plugin-owned records, what transaction boundary owns the atomicity?

Do not invent an answer. Evaluate coupling, API boundaries, ownership, transaction semantics, and actual use cases before choosing.

### Backend generation and hot-swap

The active runtime should be replaced as one complete generation, not by changing a few static fields independently.

A generation may group:
- Method/provider ID and immutable settings snapshot.
- Backend implementation.
- Dialect/format.
- DataSource/pool or file resources.
- Generation lifecycle and operation accounting.

Desired reload sequence:
1. Build a candidate generation without mutating the active one.
2. Validate configuration and connectivity.
3. Prepare/validate every schema registered by currently active plugins.
4. Atomically publish the complete candidate.
5. Stop admitting new operations to the old generation.
6. Let in-flight operations/transactions drain.
7. Close old resources.

If candidate creation, connectivity, or schema preparation fails, keep the old generation active. Never publish a half-initialized state.

Use operation leases/reference counts or an equivalent generation-scoped drain protocol. A read/write lock only around selected query/update methods is not enough if connection acquisition, schema preparation, transactions, or close can bypass it.

Repositories and the public Storage facade should survive a backend swap. An operation already holding an old-generation lease completes against that generation; a new operation after publication uses the new one.

Switching storage backend/configuration does not automatically migrate data. SQL-to-file or MariaDB-to-PostgreSQL transfer is an explicit migration/import-export workflow with consistency and failure handling.

### Schema lifecycle

- Core owns initialization, reload, swap, and close of the backend.
- INTER plugins may register domain schemas/repositories; they do not own the shared pool.
- Schema registration must be separate from opening the backend.
- A candidate generation must prepare schemas for all currently active plugin contributions before publication.
- Unregistering a plugin/schema must not automatically drop its table, column, or data.
- Destructive schema cleanup requires an explicit migration/cleanup policy.

### Messaging is a separate concern

Do not force message buses into normal repository CRUD:
- Polling message bus is a separate consumer and lifecycle.
- PostgreSQL LISTEN generally needs a dedicated long-lived connection; it is not an ordinary short-lived pool checkout.
- A SQL messaging component may share Core's pool when runtime/configuration are genuinely the same, but its subscriptions, dedicated connections, reconnect, and shutdown need explicit lifecycle management.
- If messaging configuration/runtime differs, manage it separately.

## 8. Lessons from legacy LangRong-old

### Main legacy implementation

Inspected main branch commit:
d7282fb1ca7f63ed554e25f7c2148c961793a8c7

Useful source references:
- Core static pool: https://github.com/Ruasus/LangRong-old/blob/d7282fb1ca7f63ed554e25f7c2148c961793a8c7/Core/Common/src/main/java/me/ruasus/lrcore/common/managers/CoreRDBMS.java
- Paper lifecycle: https://github.com/Ruasus/LangRong-old/blob/d7282fb1ca7f63ed554e25f7c2148c961793a8c7/Core/Paper/src/main/java/me/ruasus/lrcore/paper/managers/BaseRDBMS.java
- Velocity lifecycle: https://github.com/Ruasus/LangRong-old/blob/d7282fb1ca7f63ed554e25f7c2148c961793a8c7/Core/Velocity/src/main/java/me/ruasus/lrcore/velocity/managers/BaseRDBMS.java
- Auth storage calls: https://github.com/Ruasus/LangRong-old/blob/d7282fb1ca7f63ed554e25f7c2148c961793a8c7/Auth/Paper/src/main/java/me/ruasus/lrauth/paper/managers/RDBMSManager.java
- Discord storage calls: https://github.com/Ruasus/LangRong-old/blob/d7282fb1ca7f63ed554e25f7c2148c961793a8c7/Discord/Paper/src/main/java/me/ruasus/lrdiscord/paper/managers/ManagerRDBMS.java
- Vanish storage calls: https://github.com/Ruasus/LangRong-old/blob/d7282fb1ca7f63ed554e25f7c2148c961793a8c7/Vanish/Velocity/src/main/java/me/ruasus/lrvanish/velocity/managers/ManagerRDBMS.java

Findings:
- CoreRDBMS held static Hikari pool/config state.
- Core Paper and Core Velocity each created/reloaded/closed a pool in their own process. INTER plugins used the Core pool directly; they did not each create a pool.
- The main legacy reload built a new pool then swapped/closed the old one, but normal query/update paths did not comprehensively take the lock. Do not copy this as a safe hot-swap implementation.
- Legacy Core created lr_players and lr_servers. INTER modules added their own columns to those same tables through CoreRDBMS.table(...).
- lr_players had Auth UUID/password fields, Discord discord_id, and Vanish vanish data.
- lr_servers had Core ID/display/max-player fields and Discord webhook fields.
- The helper added missing columns but retained extras. This provided additive extension but blurred schema ownership, migration, collision handling, and module removal.
- Core reloaded the connection pool from its lifecycle hook; INTER plugins separately ensured their columns/tables from their reload hooks. A redesigned manager should collect/prepare all active schemas before swapping the backend.

### root/another experiment

Useful source references:
- SQL pool/dialect code: https://github.com/Ruasus/LangRong-old/blob/d7282fb1ca7f63ed554e25f7c2148c961793a8c7/another/Core/Common/src/main/java/me/ruasus/lrcore/common/external/storage/sql/SQL.java
- Database selection: https://github.com/Ruasus/LangRong-old/blob/d7282fb1ca7f63ed554e25f7c2148c961793a8c7/another/Core/Common/src/main/java/me/ruasus/lrcore/common/external/storage/Database.java
- Repository interface: https://github.com/Ruasus/LangRong-old/blob/d7282fb1ca7f63ed554e25f7c2148c961793a8c7/another/Core/Common/src/main/java/me/ruasus/lrcore/common/internal/global/storage/ServerRepository.java
- SQL repository: https://github.com/Ruasus/LangRong-old/blob/d7282fb1ca7f63ed554e25f7c2148c961793a8c7/another/Core/Common/src/main/java/me/ruasus/lrcore/common/internal/global/storage/sql/SqlServerRepository.java

Findings:
- It had a Database abstraction and static SQL helper.
- Reload compared configuration/dialect and built a new DataSource before swapping. It used read/write locking around query/update paths.
- Reusable idea: construct and validate the candidate before publication, then drain/close the old runtime.
- Do not copy its static-global design, closed enum/switch, dialect and pool state published separately, or incomplete lock coverage (connection()/table() and other paths could bypass it).
- The ServerRepository/SqlServerRepository experiment was not shown to be wired into runtime; do not assume it was a proven production design.

### Legacy use cases that determine API requirements

- Auth: conditional registration (update password only if the field is NULL, otherwise insert), retrieve/change/unregister.
- Discord: player/server metadata.
- Vanish: upsert state.
- Core: server/player data and message polling.
- Auth often wrapped synchronous SQL calls in asynchronous scheduler tasks. Keep scheduling choice with callers unless a new execution model is explicitly designed.
- These use cases show why atomic conditional writes/upsert and lifecycle-safe messaging matter.

### Legacy messaging references

- Core polling messenger: https://github.com/Ruasus/LangRong-old/blob/d7282fb1ca7f63ed554e25f7c2148c961793a8c7/Core/Common/src/main/java/me/ruasus/lrcore/common/managers/CoreMessenger.java
- Polling experiment: https://github.com/Ruasus/LangRong-old/blob/d7282fb1ca7f63ed554e25f7c2148c961793a8c7/another/Core/Common/src/main/java/me/ruasus/lrcore/common/external/messaging/sql/PollingMessageBus.java
- PostgreSQL LISTEN experiment: https://github.com/Ruasus/LangRong-old/blob/d7282fb1ca7f63ed554e25f7c2148c961793a8c7/another/Core/Common/src/main/java/me/ruasus/lrcore/common/external/messaging/sql/PostgresMessageBus.java

## 9. Current active repository snapshot

The last verified active branch state before this memory rewrite:
- Branch: main
- HEAD: 6cadb21164f72fe89f5481bb2e86c78b6a790e45
- HEAD message: Document shared storage and hot-swap design
- The code snapshot below was inspected at parent 45e7da9191b801c69cb9f33584359a4ba8c2fc5f; the intervening 6cadb21 commit changed only memory.md, so source files were unchanged by that commit.

### Current storage-source status at that snapshot

Known files included:
- Method.java
- StorageException.java
- sql/Dialect.java
- H2, SQLite, MariaDB, MySQL, PostgreSQL dialect classes
- File config managers and FileDispatcher

Observed state:
- Method.Type was a closed enum with EMBEDDED, FILE, RELATIONAL categories and H2, SQLITE, JSON, HOCON, YAML, TOML, MARIADB, MYSQL, POSTGRESQL values.
- Dialect declared driver provision and identifier quoting and implemented Method.
- The five SQL dialect classes were not complete storage backends.
- At that inspected snapshot the tree did not contain Schema, Settings, Repository, Storage, StorageManager, SQLStorage, FileStorage, or CoreServerRecord.
- Dialect.java imported Schema/Settings types absent from that source tree. Treat the storage work as incomplete/inconsistent, not as a finished design.
- FileDispatcher, PureFileManager, JSONManager, and YAMLManager serve plugin configuration resources. Do not equate them with application data repositories.

**Always re-check live HEAD and affected source files before relying on this snapshot.** The snapshot is historical context, not a substitute for Git fetch/read.

## 10. Open decisions and next design questions

These are not settled merely because they are recorded here:

1. **Table ownership:** per-INTER tables versus shared tables with explicit contributions. The current default recommendation is per-INTER ownership, but evaluate actual domain/query requirements and let the user decide.
2. **Cross-plugin reads:** direct cross-repository joins through Storage versus service/API-owned access, or explicit read models.
3. **Atomicity:** required transaction boundaries and conditional write/upsert operations across backends.
4. **Schema evolution:** provider-neutral migrations, non-destructive additions, explicit destructive cleanup, and how all registered schemas are prepared for a candidate generation.
5. **File backend semantics:** define how atomic updates, concurrent access, transactions, and query patterns map to file storage without weakening Repository guarantees.
6. **Open method/provider registration:** choose identifier format, extension mechanism, duplicate-ID handling, and provider lifecycle without central storage-specific branches.
7. **Generation drain:** exact lease/reference-count protocol for in-flight operations, transactions, and long-lived resources.
8. **Data migration:** explicit data transfer between backends, independent of runtime hot-swap.
9. **Messaging:** when to share the storage pool and when a separate dedicated resource/configuration is necessary.

For each question, derive requirements from actual consumers and expected lifecycle. Do not introduce a large framework to solve hypothetical needs, but do not preserve an inadequate design merely to avoid migration.

## 11. Operating rule for a fresh session

A new session should begin with this mental model:

- This file is the inherited project memory; assume no hidden conversation context.
- Read the current source/HEAD before claiming something exists or is committed.
- The legacy code is a source of behavioral evidence and design lessons, not a blueprint.
- The current implementation is replaceable. Clean design and higher ROI beat preserving low-value architecture.
- Distinguish user-approved decisions from assistant recommendations and open questions.
- Respect transaction scope, Java conventions, and push authorization.
- When uncertain, inspect the relevant source or ask one focused question only if the work genuinely cannot proceed. Prefer a reasoned best effort when enough information is already available.
