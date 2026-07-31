<div align="center">

<img src=".github/assets/logo.png" width="128" alt="Random Teleport logo">

# Random Teleport

**`/rtp` to a safe random spot — configurable radius, cooldown, and messages. Server-side only.**

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)
[![Minecraft](https://img.shields.io/badge/Minecraft-26.1%20%7C%2026.2-brightgreen.svg)](#)
[![Fabric](https://img.shields.io/badge/Loader-Fabric-blue.svg)](https://fabricmc.net/)

</div>

Adds a `/rtp` command that drops a player at a random, **safe** location within a radius you
choose. It checks for solid ground, breathable space, and avoids hazards (lava, fire, cactus,
magma, dripstone, and more), with optional water landings. Entirely **server-side** — players
connecting with an unmodified client need nothing installed.

---

## Features

- **`/rtp`** — teleport to a safe random location, with an enderman-teleport sound at both ends.
- **Safe-spot finder** — rejects lava/fire/cactus/magma/campfire/sweet-berry/wither-rose/dripstone/powder-snow,
  requires solid footing and headroom, and understands roofed dimensions (scans downward instead of
  trusting the surface).
- **Configurable search area** — a center point and a min/max radius.
- **Per-player cooldown.**
- **Overworld-only** toggle (on by default).
- **Optional water landings.**
- **Fully customizable messages** with `&` color codes and `{placeholder}` tokens.
- **`/rtp reload`** (op-only) to reload the config live.

---

## Installing (server owners)

1. Download the jar from [Releases](../../releases).
2. Put it in your server's `mods/` folder alongside **[Fabric API](https://modrinth.com/mod/fabric-api)**.
3. Start the server. Connecting players need nothing.

Works on **Minecraft 26.1–26.2** (Fabric).

---

## Usage

```
/rtp            # teleport yourself to a safe random spot
/rtp reload     # reload the config (op only)
```

---

## Configuration

`config/randomteleport.properties` (created on first run):

```properties
center-x=0
center-z=0
min-radius=500
max-radius=5000
cooldown-seconds=60.0
max-attempts=40
allow-water-landing=false
overworld-only=true
msg-searching=&7Searching for a safe location...
msg-success=&aTeleported to &f{x}, {y}, {z}
msg-cooldown=&ePlease wait {seconds}s before using /rtp again.
msg-no-location=&cCouldn't find a safe spot. Please try again.
msg-wrong-dimension=&c/rtp can only be used in the Overworld.
msg-player-only=&cOnly a player can use /rtp.
msg-reloaded=&aRandom Teleport config reloaded.
```

| Key                   | Meaning                                                         |
|-----------------------|-----------------------------------------------------------------|
| `center-x` / `center-z` | The point `/rtp` measures its radius from.                    |
| `min-radius` / `max-radius` | Distance range from the center.                          |
| `cooldown-seconds`    | Per-player wait between uses. `0` disables.                      |
| `max-attempts`        | How many spots to test before giving up.                        |
| `allow-water-landing` | If `true`, landing in water is acceptable.                      |
| `overworld-only`      | If `true`, `/rtp` only works in the Overworld.                  |
| `msg-*`               | Message text. `&` = color codes, `&&` = literal `&`, blank = off. |

Placeholders: `{x} {y} {z}` in `msg-success`, `{seconds}` in `msg-cooldown`.
Run `/rtp reload` after editing.

---

## Building from source

Requires **JDK 25** (Minecraft 26.1+).

```bash
git clone https://github.com/VIci0us1/RandomTeleport.git
cd RandomTeleport
./gradlew build
```

The jar lands in `build/libs/`. If the Gradle wrapper jar is missing, run `gradle wrapper` once first.

> Minecraft 26.1 was the first **unobfuscated** release, so this uses the `net.fabricmc.fabric-loom`
> toolchain with no mappings. The one jar runs on both 26.1 and 26.2.

---

## License

[MIT](LICENSE)
