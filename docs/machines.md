# Roost, breeder and collector

| Machine | What it does | Recipe |
|---------|--------------|--------|
| `roost` | Its chickens lay without end | 5 planks around the top, 3 hay blocks at the bottom |
| `breeder` | Two chickens and seeds give a new chicken | The same, with wheat seeds in the middle |
| `collector` | Empties the roosts around it | 6 planks on the sides, then a chicken, a hopper and a chest in the middle, from top to bottom |

Or use the command:

```
/morechickens machine <player> roost
```

Place the machine and click it to open its menu. Hoppers fill it and take its results. When the results are full, it waits. If you break it, everything drops.

## Roost

Put up to 16 chickens of the same type and the same stats in it. They stay there.

One chicken of tier 1 with a growth of 1 lays every 5 to 10 minutes. This time is:

- multiplied by its tier: a diamond chicken, of tier 4, takes 4 times longer,
- divided by its growth,
- divided by the number of chickens.

If you take some of them before the end, this laying gives nothing.

## Breeder

Put one type of chicken in each of the two parent slots, and seeds in the first slot. Each birth takes 2 seeds and gives a chicken as an item. The parents stay there. The [types and the stats](find-and-breed.md#breed) are the same as in the world.

It takes the same time as a roost, for the slowest parent.

## Collector

It takes 1 item from each roost every 27 ticks, up to 4 blocks away on each side, on its own level and the 2 above. Put a hopper below to empty it.

It takes from every roost, whoever placed it. Keep this in mind if players live close to each other.

## Change a machine, or add one

Each file of `plugins/MoreChickens/machines/` is a machine, and its name is the name of the file. Run `/morechickens reload` after a change. The machines already placed follow, and keep what is inside.

| `processor` | `options` | What it does |
|-------------|-----------|--------------|
| `roost`, `breeder` | `speed` | `2.0` is twice as fast |
| `breeder` | `curtain-model` | The model of the [curtains closed while it works](#close-the-curtains-of-the-breeder). Without it, nothing is shown |
| `roost` | `chicken-model` | The model of the [chickens shown inside](#show-the-chickens-in-the-roost). Without it, nothing is shown |
| `breeder` | `seeds` | The [items](custom-items.md) it eats |
| `breeder` | `seeds-per-birth` | From 1 to 64 |
| `collector` | `from` | The names of the machines to empty, such as `[roost, breeder]` |
| `collector` | `radius` | How far on each side, from 0 to 8 |
| `collector` | `height` | How many levels, from its own to the top, from 1 to 16 |
| `collector` | `ticks` | The time between two passes. 20 ticks are 1 second |
| `collector` | `amount` | The most items from each machine at each pass |

For example, copy `roost.yml` to `fast-roost.yml`, change its name and set `speed: 2.0`. Then [add its recipe](recipes.md), and add `fast-roost` to the `from` of the collector.

The [Ingenia documentation](https://github.com/Traqueur-dev/Ingenia/blob/main/docs/files.md) explains the other keys: the block, the menu and the title that shows the progress.

If you remove the file of a machine, those already placed stop and keep what is inside until you put it back. Also delete its file in the `recipes/` folder.

## Give them their own look

Without any other plugin, use the [resource pack](resource-pack.md).

With another plugin, the [example packs](../examples/item-plugins) have the three machines, with the chickens inside the roost, the catcher and the caught chickens. There is one for Nexo, one for Oraxen, one for ItemsAdder and one for CraftEngine. The one for Oraxen needs Oraxen 1.221.0 or newer.

![The roost, the breeder, the collector, the catcher and the chickens](../examples/item-plugins/preview.png)

1. Start the server once with MoreChickens and the other plugin, so that they create their files, then stop it.
2. Download the zip of the pack in the [last release](https://github.com/Traqueur-dev/MoreChickens/releases/latest), and copy its folder `plugins` over the one of your server. It replaces `config.yml`, `chickens.yml` and the three files of `machines/` in `MoreChickens`: if you changed them, only copy the lines `item-model:`, `block:`, `chicken-model:` and `curtain-model:`, and the part `menu:`.
3. Start the server. With CraftEngine, then run `/ce reload all`: it does not update its resource pack on its own. If the players do not see the textures, look at how the other plugin sends its resource pack. With Oraxen, the blocks use the variations 360 to 362 of the note block: if one of yours has the same number, change it in `Oraxen/items/morechickens.yml`.

The machines already placed on the old blocks stop: take them back before.

The textures and the models come from [Roost](https://github.com/timrwood/roost), by Tim Wood and David Vierra, under the MIT license. Keep the file `LICENSE-roost.txt` if you share a pack.

## Show the chickens in the roost

With `chicken-model` in the `options` of a roost, a chicken of the right type stands inside while there are some. All the packs above have it:

```yaml
options:
  speed: 1.0
  chicken-model: "morechickens:roost_chicken"
```

It is an [item model](https://minecraft.wiki/w/Items_model_definition), `assets/morechickens/items/roost_chicken.json` here. It gets the type of the chicken as the first text of its custom model data, so that one file gives a model to each type. A type that is not in this file looks like a normal chicken: add yours to `cases`.

It looks at the front of the block. The blocks of Nexo, Oraxen, ItemsAdder and CraftEngine have none: there, it looks at the player who placed the roost. The block has to be hollow in the resource pack, otherwise it hides the chicken. Players without the resource pack see a pink and black cube.

## Close the curtains of the breeder

With `curtain-model` in the `options` of a breeder, its curtains are closed while it works: two chickens, seeds, and room for the child. They open again as soon as it stops. All the packs above have it:

```yaml
options:
  curtain-model: "morechickens:breeder_curtains"
```

It is an item model too, and the block has to be hollow for it as well.

## Give them a menu like Minecraft

With a resource pack, the glass panes disappear and the arrow fills up while the machine works:

![The menus of the roost and the breeder](../examples/resource-pack/menus.png)

All the packs above have these menus. The collector has no panes and no arrow: it already looks like a chest. To use them in a machine that you changed, copy the part `menu:` of its file in the pack.

Players need the resource pack: without it, they see strange characters in the title and a pink and black square instead of the arrow.

To draw your own menu:

- **The slots** are an image of 162 pixels by 18 for each row, in `textures/gui/`. In the title, `(1)` shows the one of `roost` and `(2)` the one of `breeder`. When you move a letter of `layout`, move its slot in the image too.
- **The arrow** is an image in `textures/item/`, with the empty arrow and the full one. `custom-model-data: 0` counts from 0 to 100 with the progress, and the file in `items/` chooses the model to show.
