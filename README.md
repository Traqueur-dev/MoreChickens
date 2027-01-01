# MoreChickens

![MoreChickens](docs/banner.png)

A Paper plugin that adds your own chickens. Each type lays its resource, and you write it in a config file.

It is inspired by the mods [Roost](https://github.com/timrwood/roost) and [Chickens](https://github.com/setycz/chickensmod): chickens that lay resources, types to breed, and machines to keep them in. Here everything runs on the server, so players join with a normal Minecraft client.

- Chickens appear in nature, learn from an item, or come from two parents. Their stats grow with each birth.
- A catcher turns them into items.
- A roost makes them lay without end, a breeder gives new ones, and a collector empties the roosts.
- Items and blocks of Nexo, Oraxen, ItemsAdder and CraftEngine work, and ModelEngine or BetterModel gives chickens a 3D model.
- An API with events is there for other plugins.

## Requirements

- Paper 1.21.4 or newer, or a server based on it, such as Purpur
- Java 21 or newer
- Internet access the first time the server starts, to download its libraries

There is no other plugin to install.

## Install

1. Download the jar of the [last release](https://github.com/Traqueur-dev/MoreChickens/releases/latest) and put it in the `plugins/` folder.
2. Restart the server.

Then follow the [quick start](docs/quick-start.md): first chicken and first resources.

## Documentation

[All the guides](docs/README.md), for server owners and for developers.

## Build from source

With Java 21 installed:

```
./gradlew build
```

The jar is in the `target/` folder.

## Credits

The idea and much of the gameplay come from [Roost](https://github.com/timrwood/roost) and [Chickens](https://github.com/setycz/chickensmod). MoreChickens is an independent project, not made or supported by their authors: please report problems [here](https://github.com/Traqueur-dev/MoreChickens/issues), not to them.

The [example packs](docs/machines.md#give-them-their-own-look) use the textures and the models of Roost, under its [MIT license](examples/resource-pack/LICENSE-roost.txt).

## Help

Look at [troubleshooting](docs/troubleshooting.md), then open an [issue](https://github.com/Traqueur-dev/MoreChickens/issues).

MoreChickens is under the [MIT license](LICENSE).
