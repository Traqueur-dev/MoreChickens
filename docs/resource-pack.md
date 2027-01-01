# Resource pack without any other plugin

The [example resource pack](../examples/resource-pack) gives their own look to the three machines, the catcher and the caught chickens, and [shows the chickens](machines.md#show-the-chickens-in-the-roost) inside the roost. The breeder [closes its curtains](machines.md#close-the-curtains-of-the-breeder) while it works, and both have a [menu like Minecraft](machines.md#give-them-a-menu-like-minecraft). It needs neither Nexo, Oraxen, ItemsAdder nor CraftEngine.

![The roost, the breeder, the collector, the catcher and the chickens](../examples/resource-pack/preview.png)

## Install

1. Start the server once with MoreChickens, so that it creates its files, then stop it.
2. Download `MoreChickens-Resource-pack` in the [last release](https://github.com/Traqueur-dev/MoreChickens/releases/latest), and copy its folder `plugins` over the one of your server. It replaces `config.yml`, `chickens.yml` and the three files of `machines/`: if you changed them, only copy the lines `item-model:`, `block:`, `chicken-model:` and `curtain-model:`, and the part `menu:`.
3. Put `assets` and `pack.mcmeta` in a zip file. `pack.mcmeta` has to be at its root, not in a folder.
4. Give this zip to the players: put it online and write its address in `resource-pack` of `server.properties`, or let them add it to their own resource packs.
5. Start the server.

The machines already placed on the old blocks stop: take them back before.

## The blocks it uses

A resource pack alone cannot add a block. This one changes three blocks of Minecraft that no structure uses:

| Machine | Block |
|---------|-------|
| `roost` | `brown_glazed_terracotta` |
| `breeder` | `waxed_weathered_copper_grate` |
| `collector` | `gray_glazed_terracotta` |

Everywhere in the world, these blocks look like machines, but they are still ordinary blocks. If your players build with them, use the [pack of another plugin](machines.md#give-them-their-own-look) instead. The machines break faster with a pickaxe.

## What it does not change

- The chickens of the world keep the look of Minecraft. Give them [3D models](3d-models.md#the-example-models).
- A chicken that you add looks like the normal chicken once caught, until you give it an `item-model`. In a roost too, until you add it to `roost_chicken.json`.

## Credits

The textures and the models come from [Roost](https://github.com/timrwood/roost), by Tim Wood and David Vierra, under the MIT license. Keep the file `LICENSE-roost.txt` if you share the pack.
