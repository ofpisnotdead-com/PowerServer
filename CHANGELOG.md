# Changelog

## [1.4.1] - 2026-12-27

### Fixed
- The UDP flood filter forgot each sender as soon as it was added, so it never banned a flood.
- Answers to the master's own status queries no longer count towards the flood limit, so a game server that sends a burst of heartbeats is not banned.

## [1.4.0] - 2026-12-26

### Added
- Prometheus metrics on `/metrics` when `metricsPort` is set: UDP messages by type, list requests by enctype and result, bans by reason, added and removed servers, and each listed server with its player count.
- Docker image published to `ghcr.io/ofpisnotdead-com/powerserver`.
- Unit tests (`mvn test`) and black-box protocol tests in `test/blackbox`, run in CI.

### Changed
- Every log line also goes to stdout, not only `server.log`.
- The default `settings.cfg` allows 20 servers per host instead of 10.

### Fixed
- The list challenge could contain a backslash, which broke about 6% of server list requests.

## [1.3.0] - 2021-01-04

### Added
- `servers.txt` with all listed servers, written every `serversDumpInterval` seconds.

## [1.2.1] - 2015-04-19

### Added
- `maximumServersPerHost` setting: a host over the limit loses all its servers and gets a temporary ban.

### Changed
- Servers on local addresses are not accepted.
- The UDP packet filter drops outdated entries and lowers violations faster after a long pause.

### Fixed
- The ban command is called `banip`.

## [1.2] - 2015-02-17

### Added
- `banip` command for manual bans, saved to `banlist.cfg`. UDP and TCP share one ban list.

### Changed
- Manually added servers behave like servers that sent a heartbeat, until a real heartbeat replaces them.
- Failed list query logs include the client address and enctype.

## [1.1.1] - 2014-08-03

### Added
- `addserver` command to add servers by hand.
- Smart scrolling in the GUI log.

### Fixed
- Multi-part query answers were ignored after the first part.

## [1.1] - 2014-06-10

### Added
- Enctype 2 list encoder, used by the game.
- Optional SecurityManager with `PowerServer.policy` to filter UDP and TCP traffic.
- `connectionLimitPerClient`, `queryServersOnHeartbeat` and `maximumServerTimeout` settings.
- Rate based UDP flood filter.
- `[Offline]` section in master server lists.
- Copy menu in the GUI log.

## [1.0.2] - 2014-05-31

### Fixed
- Heartbeat broadcasts went to only one master server.
- Java 6 compatibility.

## [1.0] - 2014-05-27

### Added
- First release: GameSpy protocol 1 heartbeats and queries, server list queries with the secure challenge and the OFPMonitor encoding, heartbeat relays between master servers, master server list download, and an optional GUI.
