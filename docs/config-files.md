# Configuration files

Everything is in `plugins/MoreChickens/`:

| File | What is inside |
|------|----------------|
| [config.yml](#configyml) | The catcher, the item of the chickens, the speed and the stats |
| [chickens.yml](#chickensyml) | The chickens |
| [messages.yml](messages.md) | The texts of the plugin |
| [machines/](machines.md#change-a-machine-or-add-one) | The roost, the breeder and the collector, one file each |
| [recipes/](recipes.md) | The recipes, one file each |

`/morechickens reload` reads all of them again. If `config.yml` or `chickens.yml` has a mistake, nothing changes and the message says what to fix. At startup, the same mistake stops the plugin.

An update never changes your files.

Names and lore use [MiniMessage](https://docs.papermc.io/adventure/minimessage/format/) for the colors: `<red>`, `<#FFAA00>`, `<bold>`.

## config.yml

Every key is required.

| Key | What it does |
|-----|--------------|
| `debug` | `true` writes more details in `logs/latest.log`, not in the console |
| `catcher.item` | The [item](#items) of the catcher |
| `catcher.durability` | How many chickens it catches |
| `chicken-item` | The [item](#items) of a caught chicken. It can use `%chicken%`, `%tier%`, `%growth%`, `%gain%` and `%strength%` |
| `lay-in-world` | `true`: the chickens of the world lay their resource, as often as eggs. `false`: they lay eggs |
| `natural-spawn` | `false`: the types with `spawn` do not appear in nature |
| `lay-time` | The ticks between two layings in a [roost](machines.md#roost), or two births in a breeder, drawn between `min` and `max` |
| `gain` | How many items a [gain](find-and-breed.md#stats) gives in a roost. Below the first line, 1 |
| `stats-per-birth` | What a child gets when it has the type of both its parents, drawn between `min` and `max` |

## chickens.yml

[Create a chicken](create-a-chicken.md) shows how to add one.

| Key | Required | What it does |
|-----|----------|--------------|
| `type` | yes | The id: letters, digits and `_ - . +`. `normal` is the chicken of Minecraft |
| `display-name` | yes | The name above the chicken. A name given with a name tag replaces it |
| `lays` | yes | The [item](#items) it lays |
| `spawn` | no | How it appears [in nature](find-and-breed.md#in-nature): `biomes`, and either `chance` or `flock` |
| `taught-by` | no | The item that turns a normal chicken into this type |
| `parents` | no | The two types to breed. They can be the same |
| `chance` | no | How often its parents give it, in percent. Without it, it depends on the tiers |
| `time` | no | `2.0` takes twice as long in the machines. Without it, `1.0` |
| `model` | no | The id of its [3D model](3d-models.md) |
| `item-model` | no | The [model of its item](3d-models.md#the-item) |

### Rename or remove a chicken

Chickens and their items remember the `type`. If you remove it from the file, nothing is lost: its chickens lay eggs, and the console tells you which type is missing. Put it back and everything works again.

A new `type` is a new chicken. The old ones do not follow it.

## Items

```yaml
material: IRON_INGOT
name: "<gold>Golden iron"
lore:
  - "<gray>Laid by a chicken"
item-model: "my_pack:golden_iron"
```

| Key | Required | What it does |
|-----|----------|--------------|
| `material` | yes | A [Minecraft item](https://jd.papermc.io/paper/1.21.4/org/bukkit/Material.html), or a [custom item](custom-items.md) |
| `name` | no | The name of the item |
| `lore` | no | The lines under the name |
| `item-model` | no | The model of the item, from a resource pack |
