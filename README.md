# MoreChickens

A Paper plugin that adds your own chickens. Each type lays its resource, and you write it in a config file.

It is inspired by the mods [Roost](https://github.com/timrwood/roost) and [Chickens](https://github.com/setycz/chickensmod): chickens that lay resources, types to breed, and machines to keep them in. Here everything runs on the server, so players join with a normal Minecraft client.

The plugin is being written, and there is no release yet.

## Requirements

- Paper 1.21.4 or newer, or a server based on it, such as Purpur
- Java 21 or newer
- Internet access the first time the server starts, to download its libraries

## Build from source

The plugin uses [Ingenia](https://github.com/Traqueur-dev/Ingenia), which is not on Maven Central yet. Run this in a copy of its repository first, with Java 21 and Java 25 installed:

```
./gradlew publishToMavenLocal
```

Then, in this repository:

```
./gradlew build
```

The jar is in the `target/` folder.

## Credits

The idea and much of the gameplay come from [Roost](https://github.com/timrwood/roost) and [Chickens](https://github.com/setycz/chickensmod). MoreChickens is an independent project, not made or supported by their authors: please report problems [here](https://github.com/Traqueur-dev/MoreChickens/issues), not to them.

MoreChickens is under the [MIT license](LICENSE).
