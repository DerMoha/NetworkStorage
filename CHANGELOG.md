# Changelog

## 1.6.0 (2026-12-19)

### Added

- Wand modes: right-click air to cycle **Add chest**, **Add sender chest**, **Add terminal** and **Remove**. Left-click a container to apply the mode; right-click a container to remove it.
- Unlimited wireless terminals with `wireless-terminal-durability: -1`.
- `logging.scan-completions` setting, off by default to reduce console spam.

### Changed

- Updated to Paper API 26.3 build 189 and SQLite 3.55.0.
- Faster terminal sorting.
- Removed the unused `enable-hopper-integration` setting.

### Fixed

- Terminal searches ignore leading and trailing spaces.
- The update checker only picks compatible stable releases and stops cleanly on reload or shutdown.

### Upgrading

- Requires Paper 26.3.
- Stop the server, back up `plugins/NetworkStorage`, replace the JAR and start again. No database migration is needed from 1.5.0.

Previous release notes: [1.5.0](https://github.com/DerMoha/NetworkStorage/releases/tag/1.5.0).
