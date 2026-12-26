PowerServer
===========

A substitute for GameSpy's master server. 


The goal of this project is to create a master server, which picks up the pieces that GameSpy leaves behind on May 31.2014. It won't be a fully qualified replacement of GameSpy's master server, with all the different services and features, though. Actually it will be a very limited version, with the main focus on serving game server IPs.


This project currently evolves around and is driven by a single game: `Arma:Cold War Assault`, but I'll try to design it as game-independent as possible, with the intention to have it expanded for other games as well. 

For the beginning, only the [GameSpy protocol 1](http://int64.org/docs/gamestat-protocols/gamespy.html) will be supported and therefore only games which use that one. I tried to allow a game to define what protocol it is using, but this makes the whole code completly complicated, which made me fail so far.
Once everything is up and running as planned, I might get back to adding support for the other protocols.

Docker
------

Every push to `master` builds `ghcr.io/ofpisnotdead-com/powerserver` (tags `latest` and `sha-<commit>`).

```
docker run -d -p 27900:27900/udp -p 28900:28900/tcp ghcr.io/ofpisnotdead-com/powerserver
```

The working directory is `/data`: `settings.cfg` is read from there, and `banlist.cfg`, `server.log` and `servers.txt` are written there. Mount a volume on `/data` to keep them; the log also goes to stdout. The image runs without `PowerServer.policy`, so no SecurityManager is set up and a current JRE works. Game servers must reach the master with their real public address; heartbeats from private addresses are ignored. Set `metricsPort` in `settings.cfg` to serve Prometheus metrics on `/metrics` (off by default).

Tests
-----

`mvn test` runs the unit tests. The protocol tests in `test/blackbox` start five masters (private, two federated peers, and one each for the host and connection limit bans) in a container network on `192.0.2.0/24` and talk to them from fake game servers and list clients:

```
docker compose -f test/blackbox/compose.yaml run --build --rm tests
docker compose -f test/blackbox/compose.yaml down -v
```

Set `IMAGE` and drop `--build` to test a published image. The GameSpy validate and enctype2 code in `test/blackbox/lib` is ported from Luigi Auriemma's reference implementation, so it checks the server independently of its own encoder.
