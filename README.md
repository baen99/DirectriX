# Release Notes

## DirectriX Version 2.0

Changes in functionality since version 1.0.

### Added

- Added `-ra` and `--resolve-ambiguity` options to choose a matching directory by its numbered position when a name is ambiguous:
  ```powershell
  dirx Projects --resolve-ambiguity 2
  ```
- Added JSON cache loading and saving for the directory-name-to-path index.
- Added command-line argument validation and option parsing for the `dirx` CLI.

### Changed

- Directory scanning now recursively searches the entire `C:\` drive instead of a fixed allowlist of top-level folders. Hidden directories are still excluded.
- Ambiguous matches are now numbered in the error output so they can be selected with `--resolve-ambiguity` or its `-ra` alias.
- The PowerShell `dirx` function now forwards optional arguments to the Java CLI, in addition to the directory name.

### Known limitations

- The scan root is fixed to `C:\`, and the JSON cache file path is hard-coded to this project's checkout path. Other drives and configurable locations are not supported.
- The CLI loads a cache when available, but does not save a newly scanned index or automatically refresh a stale one. Without a usable cache, it scans `C:\` on each invocation.
- Cache updates are not implemented. Directories that cannot be scanned are skipped with a warning.
- The `-nn` and `--nearest-neighbour` options are recognized but not implemented.
