# Graph Calculator

A standalone Minecraft server that renders graphs of two-variable functions (`f(x, z) = y`) as a scene built from display entities. This project is not a mod or a plugin. A Minecraft client connects directly to the Java application, which implements the required part of the Minecraft protocol, creates an empty world, and sends the generated graph to the player.

This is an implementation of the idea shown in [3D Meshes with Text Displays in Minecraft](https://www.youtube.com/watch?v=RnLWLQsh9mw): rendering 3D meshes and graphs in vanilla Minecraft with display entities, without requiring resource packs.

By default, the server renders:

```text
sin(x) * cos(z)
```

It looks like this:

![Graph Calculator in Minecraft](readme/game-view.png)

## Features

- Runs a lightweight Minecraft server powered by Netty.
- Generates a 3D surface for `y = f(x, z)`.
- Lets players update the equation and precision with `/graph` commands or an in-game dialog.
- Renders the graph surface and coordinate axes with display entities.
- Broadcasts graph changes to connected players.
- Persists the current graph state in `data/graph-state.json`.
- Validates configuration, equations, rendering limits, and network input.
- Includes unit tests for the parser, renderer, protocol layer, server state, and packets.
- connected players can see each other.

## Requirements

- Java 21.
- Minecraft `1.21.11`.
- TCP port `25565` available locally, unless changed in the configuration.

The server targets Minecraft `1.21.11` and protocol version `774`. These values are fixed in code and are not configurable.

## Quick Start

Clone the project and start the server:

```bash
./gradlew run
```

On Windows:

```powershell
.\gradlew.bat run
```

After the server starts, connect from Minecraft:

```text
localhost:25565
```

On first run, the application automatically creates default configuration files in `config/server.json` and `config/graph-settings.json` if they do not exist yet.

## Building a JAR

Standard build:

```bash
./gradlew build
```

Fat JAR with dependencies:

```bash
./gradlew fatJar
```

The output file is created at:

```text
build/libs/graph-calculator-1.0-SNAPSHOT-all.jar
```

Run with the default configuration path:

```bash
java -jar build/libs/graph-calculator-1.0-SNAPSHOT-all.jar
```

Run with a custom `server.json` file:

```bash
java -jar build/libs/graph-calculator-1.0-SNAPSHOT-all.jar config/server.json
```

## Configuration

The server creates both configuration files automatically on startup when they are missing:

- `config/server.json` - network and server-level settings, such as host, port, world name, default equation, view distance, render timeout, and debug mode.
- `config/graph-settings.json` - graph rendering settings, such as the `x`, `y`, and `z` ranges, scale, default precision, maximum precision, triangle limit, and display entity limit.

After the files are generated, edit them and restart the server for the new values to take effect.

## In-Game Commands

```text
/graph
```

Opens the dialog for editing the current equation, precision, and graph color.

```text
/graph set <precision> <equation>
```

Renders a new equation, for example:

```text
/graph set 48 sin(x) * cos(z)
```

Other commands:

```text
/graph info
/graph clear
/graph reset
/graph debug triangle
/graph debug axes
/graph debug packets
```

## Equation Syntax

The graph is evaluated as `y = f(x, z)`. The parser supports:

- Variables: `x`, `z`.
- Constants: `pi`, `e`.
- Operators: `+`, `-`, `*`, `/`, `^`.
- Parentheses.
- One-argument functions: `sin`, `cos`, `tan`, `sqrt`, `abs`, `log`, `ln`, `floor`, `ceil`.
- Two-argument functions: `min`, `max`, `pow`.
- Three-argument functions: `clamp`.

Examples:

```text
sin(x) * cos(z)
sqrt(abs(x * z))
clamp(sin(x) + cos(z), -2, 2)
pow(x, 2) - pow(z, 2)
```

Values outside the `yMin..yMax` range are clamped to that range. Non-numeric results, such as division by zero or `sqrt` of a negative value, are treated as invalid grid points.