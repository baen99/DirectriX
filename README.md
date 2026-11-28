# Release Notes

## DirectriX Version 2.1

Overview of changes since version 2.0.

### Added

- Added the `-nn` and `--nearest-neighbour` options to select the closest matching directory when a name is ambiguous. The PowerShell `dirx` function supplies the current directory automatically:
  ```powershell
  dirx Projects --nearest-neighbour
  ```
- Added path-distance ranking for ambiguous matches. Equidistant paths are ranked in favor of a deeper directory, then one at the same level, then a higher-level directory.
- Expanded tests for nearest-neighbour selection, path-distance ranking, and argument parsing.

### Changed

- Upgraded the Java compiler target from 17 to Java 25 across the CLI, core, and util modules.

### Fixed

- Unsupported runtime exceptions raised while validating or parsing command-line arguments are now reported to standard error before the CLI exits with an error status.
