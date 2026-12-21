# LangRong — working context

## Repository and workflow
- Repository: `Ruasus/LangRong`; active branch: `main`.
- Each requested change is a separate transaction. Fetch current HEAD before work and inspect only affected files.
- Do not add methods or modify files outside explicitly approved scope.
- Push requires explicit authorization; a prompt beginning with `push:` authorizes.
- User prefers terse Vietnamese responses and exact-scope changes. Java style: 2-space indentation, continuation lines aligned to the user's examples, and three-line `{@inheritDoc}` Javadoc before every `@Override`.

## Source snapshot at inspected HEAD `45e7da9`
This section records observed source, not a claim that the storage implementation is complete.
- Storage-related files present: `Method.java`, `StorageException.java`, `sql/Dialect.java`, dialects H2, SQLite, MariaDB, MySQL, PostgreSQL, and the file config managers/dispatcher.
- `Method.Type` is currently a closed enum with EMBEDDED, FILE, RELATIONAL categories and values H2, SQLITE, JSON, HOCON, YAML, TOML, MARIADB, MYSQL, POSTGRESQL.
- `Dialect` currently declares driver provision and identifier quoting (and implements Method). The five SQL dialect classes are not complete storage backends.
- The observed tree has no `Schema`, `Settings`, `Repository`, `Storage`, `StorageManager`, `SQLStorage`, `FileStorage`, or `CoreServerRecord`. `Dialect.java` imports Schema/Settings despite their absence in the tree; treat the current storage work as incomplete/inconsistent.
- `FileDispatcher`, `PureFileManager`, `JSONManager`, and `YAMLManager` serve plugin configuration resources (templates, key sync, dynamic keys, backups). Do not repurpose them as the data-storage backend. JSON data storage is a separate backend concern.
- The existing file managers use atomic temporary-file writes and backup/restore handling for corrupt files; these are useful implementation ideas, not a reason to couple config management to data storage.

## Storage architecture — design direction, not implemented
- Each platform process has exactly one Core-owned `StorageManager` and one stable `Storage` facade shared by all INTER plugins. Paper and Velocity are separate processes and therefore have separate runtime instances.
- INTER plugins obtain repositories from Core; they do not open, own, reload, or close the shared backend/connection pool.
- One active backend runtime is shared by the platform's INTER plugins. For SQL this means one shared HikariDataSource/pool, not one JDBC Connection shared by all queries. Each operation borrows and returns its own Connection from that pool.
- `Storage` is a stable facade. A repository must not retain a concrete backend, DataSource, Connection, Dialect, or generation. Calls resolve through the current active generation.
- Proposed layering: public `Storage` / typed `Repository<K,V>` / `Schema<K,V>`; internal common `Backend`; reusable group implementations such as `AbsSQLBackend` and `AbsFileBackend`; leaf-specific `Dialect` and `Format`; `StorageProvider` registry to create backends.
- The common API/backend orchestration must not branch on storage identity: no storage-specific `if`, `switch`, `instanceof`, capability checks, or unwrap escape hatch. Differences belong in the provider, group base, leaf Dialect/Format, or data passed through their contracts.
- Prefer an open Method ID (e.g. stable string ID) and registry lookup over a closed enum plus switch. Adding/removing a method should require its implementation and a registration change, not edits throughout common code.
- A backend should operate on a neutral row representation (currently discussed as `Map<String,Object>`); Codec converts typed records to/from rows. A new model type can often be encoded by Codec/converter without teaching every backend about it. A genuinely new physical storage type may require leaf format/dialect support.
- `Repository` operations should have identical semantics across backends. Generic CRUD is not necessarily sufficient for every domain use case: old callers include conditional password registration and upsert. Identify required atomic operations/transaction semantics before finalizing Repository's method set; do not solve them with storage-specific branches in INTER.
- Repository calls can remain synchronous; callers choose their scheduling model. Old Auth tasks explicitly used asynchronous scheduling around database work. Do not silently move blocking database/file operations onto platform main threads.

## Shared storage ownership and schema lifecycle
- Core owns the shared runtime lifecycle: initialize, reload, swap, and close. INTER plugins may register their schema/domain repositories, but must not control shared connection ownership.
- Keep schema registration separate from opening the backend. A new backend generation must be prepared against the schemas contributed by all active plugins before it becomes active.
- Unregistering a plugin/schema must not automatically delete tables or columns. Data/schema deletion needs an explicit migration/cleanup policy.
- A question remains open: should INTER plugins contribute columns/records to shared tables (as legacy LangRong did) or own separate tables? Do not treat connection-pool sharing as an argument for shared tables; connection sharing and table ownership are independent decisions.
- If shared tables are chosen, schema contributions need explicit ownership and aggregation before table creation/migration. Updates must avoid overwriting fields owned by another plugin.
- If separate tables are chosen, use domain ownership and a common/shared entity key where relationships are needed; avoid plugin-to-plugin schema coupling.

## Hot-swap design direction
- Replace the whole active runtime as a generation, not individual static fields. A generation groups Method/settings snapshot, backend, Dialect/Format, pool/client resources, and lifecycle state.
- Reload flow: build candidate generation -> validate configuration/connectivity -> ensure/migrate all registered schemas -> atomically publish candidate -> stop admitting new operations to old generation -> wait for in-flight operations to drain -> close old resources.
- If candidate creation, connection validation, or schema preparation fails, retain the old active generation. Never publish a half-initialized runtime.
- Use operation leases/reference counts or an equivalent generation-scoped drain mechanism. A lock only around selected query methods is insufficient if connection acquisition, schema work, transactions, or close can bypass it.
- Repositories/facades survive swaps. Operations started before a swap finish against their acquired old generation; operations begun after publication use the new one.
- Changing backend/configuration is not the same as moving data. SQL-to-file or MariaDB-to-PostgreSQL data transfer is an explicit migration/import-export workflow with consistency controls, not an implicit side effect of reload.
- Keep messaging lifecycle separate from Repository CRUD. SQL-backed messaging may share the Core SQL pool when configuration/runtime is the same, but a persistent PostgreSQL LISTEN connection or a separate messaging configuration is its own managed resource and must participate in reload/close safely.

## Lessons from legacy `Ruasus/LangRong-old`
- Main legacy branch inspected: `d7282fb`. CoreRDBMS held static HikariDataSource/config state. Core Paper and Core Velocity each initialized/reloaded/closed it in their own process; INTER plugins called CoreRDBMS query/update directly. This demonstrates one shared pool per platform process, not one JDBC Connection.
- Legacy INTER call sites included Auth password data, Discord player/server metadata, and Vanish state. They used the Core pool directly; INTER plugins did not create their own pool.
- Legacy schema ownership was coupled: Core created `lr_players`/`lr_servers`, while Auth, Discord, and Vanish independently added columns to those same tables through `CoreRDBMS.table(...)`. The helper added missing columns and retained extras. This works for additive extensions but makes module ownership, migrations, and removal ambiguous.
- Legacy lifecycle called connection reload from Core's `onReloaded`; Auth and other INTER modules separately ensured their tables/columns from their reload hooks. A redesigned manager should coordinate all active schema contributions before publishing a swapped backend.
- The `another/` experiment had `Database` selecting a Dialect and `SQL` replacing its Hikari pool on config/dialect changes, using a read/write lock. The reusable idea is build-new-then-swap; do not copy its static-global design, enum switch, split dialect/pool publication, or incomplete lock coverage.
- Legacy SQL uses beyond CRUD included a polling message bus and (in the experiment) a persistent PostgreSQL LISTEN connection. These should not be forced into ordinary repositories; manage them as separate consumers/resources that can share a pool where appropriate.
- Legacy Auth included conditional registration (update only when password is NULL, otherwise insert) and Vanish used upsert. The future common data API must explicitly account for atomic conditional writes/upsert semantics across backends.

## Table ownership decision still under discussion
- Two alternatives remain to be evaluated: shared tables extended by INTER modules versus tables owned by each INTER module.
- The decision must consider data/domain boundaries, cross-plugin queries/relations, collision risk, migration and module removal, not connection reuse.
