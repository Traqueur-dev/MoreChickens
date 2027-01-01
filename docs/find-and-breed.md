# Find, teach and breed

There are three ways to get a new type of chicken. Each one is a line of the chicken in `chickens.yml`, and a chicken can have several.

## In nature

```yaml
    spawn:
      biomes: ["#minecraft:is_forest"]
      chance: 15
```

Here 15% of the chickens of Minecraft that appear in a forest are of this type. Without `biomes`, it is in every biome. If several types can appear in the same biome, their chances add up.

Some biomes have no chickens, such as the Nether. There, use a flock, which appears with the terrain:

```yaml
    spawn:
      biomes: [nether_wastes]
      flock: { chance: 2, min: 3, max: 5 }
```

2% of the new chunks get a group of 3 to 5 chickens. The chunks already explored do not change.

`biomes` takes the ids of [biomes](https://minecraft.wiki/w/Biome#Biome_IDs), or of [tags](https://minecraft.wiki/w/Biome_tag_(Java_Edition)) with a `#`. To stop all of this, set `natural-spawn: false` in `config.yml`.

## Teach

```yaml
    taught-by: RED_DYE
```

Right-click a normal chicken with this item: it becomes a red chicken, and the item is used.

## Breed

```yaml
    parents: [flint, white]
```

Feed the two chickens with seeds. Their child is the type of one of its parents, or the new type. The higher the tier of a type, the rarer it is. `/morechickens info` shows the tier: 1 without parents, otherwise one more than its highest parent.

To choose the chance yourself, in percent:

```yaml
    parents: [flint, white]
    chance: 20
```

## Stats

Each chicken has three stats, from 1 to 10. You see them on its item.

| Stat | What it does |
|------|--------------|
| Growth | Lays and breeds faster in the [machines](machines.md) |
| Gain | Lays more items in a roost: 2 from 5, 3 from 10 |
| Strength | Counts more in the stats of its children |

A chicken from nature has 1 everywhere. The stats of a child depend on its type:

- the type of **both** its parents: the average of their stats, plus 1 or 2,
- the type of one of them: the stats of this parent,
- a new type: 1 everywhere.

So breed the same type again and again to reach 10.
