## Core/Common/external/plugin
- \`PureLRPlugin<B>\` no longer owns file managers; \`load()\` only runs the pre/post-load hooks. Lifecycle enable/disable hooks remain unchanged.
- \`LRPlugin.provideResources()\` returns \`List<String>\` of bundled resource names. \`PureLRPlugin\` returns \`List.of("message.yml")\`; \`PureCore\` appends \`config.yml\` with \`Strings.concat(List<String>, String...)\`. \`FileDispatcher\` consumes the list directly.

## Core/Common/external/model/manager
- \`MapManager<K, V>\` stores its objects in a \`final\` map backed by \`ConcurrentHashMap\`; \`removeIf(Predicate<? super K>)\` removes mappings whose keys match the predicate.
- \`SetManager<I>\` stores its objects in a \`final\` concurrent key set. Neither manager has a \`replaceAll\` method.

## Core/Common/external/storage/file
- \`FileManager\` declares only \`getExtension()\`. \`provideDefaultResources()\` is removed from the interface and from \`YAMLManager\`.
- \`PureFileManager<T>\` extends \`MapManager<String, T>\` and implements \`FileManager\`. Constructor \`(LRPlugin, List<Path> files)\` loads the supplied files directly. \`JSONManager\` and \`YAMLManager\` have the same constructor and delegate to \`super\`. \`load(List<Path>)\` caches the extension per call and looks up dynamic exclusions by the normalized data-directory-relative file path including its extension.
- Public methods: \`load(Path)\` (walks the path, then loads the result), \`load(List<Path>)\` (final), \`reload()\`, \`get(file, path, type, fallback)\`; nested \`public record SyncResult(added, extra)\`, where \`dirty()\` checks \`added\` only.
- Abstract methods: \`parse(Reader)\`, \`sync(T, T, Set<String>)\`, \`write(Writer, T)\`, \`extract(T, path)\`; protected static helper: \`isDynamic(Set<String> dynamic, String path)\`, shared by \`JSONManager\` and \`YAMLManager\` \`sync\`; private methods: \`read(Path)\`, \`save(Path, T)\`.
- \`YAMLManager\` uses \`MappingNode\`; \`JSONManager\` uses \`JsonObject\`. Both implement \`parse\`, \`sync\`, \`write\`, and \`extract\`.
- \`YAMLManager.extract\` resolves scalar leaves only through a private nested \`ScalarConstructor extends SafeConstructor\`, which exposes protected \`constructObject\`; sequences and nested mappings return \`null\`. \`JSONManager.extract\` resolves primitive leaves only; arrays, objects, and JSON null return \`null\`.
- \`get\` returns fallback for absent files/keys or type mismatches; type mismatches log severe.
- \`FileAccessException extends IOException\` represents file I/O failures.
- \`FileDispatcher(LRPlugin)\` holds the JSON and YAML managers in non-final volatile fields. A field is \`null\` whenever its manager holds no entries. A manager is created when its format goes from zero files to one or more, and the field is set back to \`null\` when its last entry disappears. Callers must read the getter each time; a reference held across a reload can be stale.
- \`FileDispatcher.reload(List<String> names)\` is synchronized. \`null\` reloads all declared resource files; an empty list reloads nothing. Names are unique data-directory-relative file paths with extensions (for example, \`config.yml\`), not directories, so a \`List\` is used without conversion to a \`Set\`. It copies missing bundled resources through \`LRPluginBootstrap.getResourceStream(String)\` (only named resources for selective reload), loads the selected files into both managers, removes entries whose corresponding files no longer exist, then nulls any manager left empty.
- \`LRPlugin.provideResources()\` declares individual bundled resource file names only; directory entries are not supported because the bootstrap exposes stream access but no resource-directory listing API. \`FileDispatcher.prepare(List<String>)\` copies missing declared files through the bootstrap stream and includes existing user files selected for reload. It does not inspect JAR paths or enumerate bundled directories.

## Decisions
- Design comments are the spec. Source: commit \`41a7610\` ("Update"), the most recent trailing-comment design block on \`PureFileManager.java\`'s history.
- Loading: a file loads directly; a directory loads recursively. Map keys are data-directory-relative paths without extension (\`a/b.yml\` → \`a/b\`); empty directories are not stored; a file and a same-named directory don't collide (\`a.yml\` → \`a\`, \`a/b.yml\` → \`a/b\`).
- Hot-swap per key: \`load(List<Path>)\` never replaces the whole map. Each loaded file is \`put\` under its own key. Keys are applied in file order; if a later file fails with an I/O error, earlier keys stay updated.
- \`PureFileManager.reload()\` calls \`load(directory)\` only when the data directory exists, then removes entries whose corresponding data files no longer exist using \`removeIf\`. It does not copy resources. Existing in-memory entries remain available during loading so corrupted files can be restored from memory.
- Bundled template names are data-dir-relative and include their extension. Files without bundled templates are read without sync. Valid files with templates are synced; added keys log at info, extra keys at warn, and dirty results are saved.
- \`sync()\` keeps user key order, inserts missing keys after the preceding template key, warns on extra keys (never auto-deleted), and skips dynamic paths for both. It does not reorder existing keys or validate/repair other data. Lists are leaf values, never merged by index; an empty list is valid. YAML comments are preserved if the library supports it; JSON comment preservation is not required.
- Type mismatch: log severe, use the template default for that key; do not disable the plugin, a later reload must pick up the fix.
- Corrupted files (including empty) are parse corruption: \`read\` returns \`null\` and \`load\` backs up the file as \`broken\`. If the key already has an in-memory value, that value is written back to disk and retained; otherwise the bundled template is used, or the file is skipped when no template exists. Parse corruption does not disable the plugin.
- I/O failures (permission, disk-full, file-lock) must raise \`FileAccessException\` and disable the plugin; the loader wraps \`IOException\` once as \`Failed to load files\`.
- \`read\` and \`save\` throw raw \`IOException\`. \`save\` writes sibling \`<file>.tmp\`, then uses \`ATOMIC_MOVE\`; it does not create parent directories. On failure, it deletes the temp file and rethrows the original exception; cleanup failures are suppressed. The existing timestamp-based \`Backup\` is reused; no separate key-rename migration (renames surface naturally as one extra + one missing key).
- Dynamic-key exclusions: \`Map<String, Set<String>>\`; each map key is the unique data-dir-relative file path including its extension (for example, \`config.yml\`), while each set contains dot-separated key paths. \`PureFileManager.isDynamic(Set<String>, String)\` is the single check used by both \`sync\` implementations: it returns \`false\` at once for an empty set, \`true\` for a set containing \`""\`, and otherwise tests the exact path and its ancestors with direct Set lookups rather than scanning the Set for every key.
- No special handling for encoding variants, symlinks, non-regular files, recursion limits, missing save directories, null values, or bundled-template defects — user's responsibility.

## Open
- Nothing uses \`FileDispatcher\` yet; no plugin class owns it and no reload command exists.
- Disabling the plugin on a real \`FileAccessException\` (permission, disk-full, file-lock) is unimplemented.
- \`extract()\` only resolves scalar/primitive leaves; YAML sequences/nested mappings and JSON arrays/objects are unsupported in typed \`get()\`.
