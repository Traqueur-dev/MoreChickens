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

The [example packs](../examples/item-plugins) have a texture for the three machines. There is one for Nexo, one for ItemsAdder and one for CraftEngine.

![The roost, the breeder and the collector](../examples/item-plugins/preview.png)

1. Start the server once with MoreChickens and the other plugin, so that they create their files, then stop it.
2. Copy the folder `plugins` of the pack over the one of your server. It replaces the three files of `MoreChickens/machines/`: if you changed them, only copy the line `block:`.
3. Start the server. If the players do not see the textures, look at how the other plugin sends its resource pack.

The machines already placed on the old blocks stop: take them back before.
