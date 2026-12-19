# Changelog

## 1.6.0 — 2026-12-19

### Added

- Storage wand mode cycling: right-click air with the wand to cycle between **Add chest**, **Add sender chest**, **Add terminal**, and **Remove**. The active mode is shown in the action bar and on the wand's lore. Left-click a container to apply the current mode (creating your network on first use), or right-click a container to remove it regardless of mode.
- Unlimited wireless terminal durability: set `wireless-terminal-durability: -1` in `config.yml` for unlimited uses. This also applies to existing terminals and ignores `wireless-terminal-break-on-zero`.
- Configurable scan completion logging via `logging.scan-completions` (defaults to `false` to reduce log noise on busy networks; incomplete-scan warnings are always logged).
- Updated English, German, French, and Spanish translations for wand modes and unlimited wireless terminal durability.

### Changed

- Updated Paper API to `26.3.build.189-stable` and bundled `org.xerial:sqlite-jdbc` to `3.55.0.0` (SQLite 3.55.0).
- Removed the unused `enable-hopper-integration` setting and listener.
- Improved terminal sorting performance by computing sort keys once per item rather than repeatedly during comparisons.
- Standardized local and CI plugin verification via `scripts/verify.sh`.

### Fixed

- Trimmed leading and trailing whitespace from terminal search queries.
- Fixed update checking to select compatible stable Modrinth releases and retire queued or pending update checks cleanly on reload or shutdown.
- Fixed the shaded JAR SQLite smoke check to fail on driver or native library loading errors.

### Upgrade notes

- Stop the server and back up the `plugins/NetworkStorage` folder before upgrading. Replace the old plugin JAR with `NetworkStorage-1.6.0.jar`, then start the server.
- Existing SQLite databases from `1.5.0` are fully compatible and require no schema migration.
- If `enable-hopper-integration` is still present in your `config.yml`, it is now unused and can be safely removed.
- This release targets Paper 26.3.

### Validation

- All 163 automated tests pass on Java 25.
- The packaged shaded JAR SQLite driver smoke check passes (`sqlite 3.55.0`).

Previous published release notes: [1.5.0](https://github.com/DerMoha/NetworkStorage/releases/tag/1.5.0).
