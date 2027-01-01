# Create a chicken

In this guide you add a netherite chicken, which comes from a diamond chicken and an obsidian chicken.

## 1. Add it to the file

Open `plugins/MoreChickens/chickens.yml` and add this at the end:

```yaml
  - type: netherite
    display-name: "<dark_gray>Netherite Chicken"
    lays: { material: NETHERITE_SCRAP }
    parents: [diamond, obsidian]
```

| Line | What it does |
|------|--------------|
| `type` | The id of the chicken, used in commands and in the other files. Do not change it later: the chickens already in your world would not follow |
| `display-name` | The name above the chicken, with [MiniMessage](https://docs.papermc.io/adventure/minimessage/format/) colors |
| `lays` | The item it lays |
| `parents` | The two types to breed to get it |

Items use the [names of Bukkit](https://jd.papermc.io/paper/1.21.4/org/bukkit/Material.html). Items of Nexo, Oraxen, ItemsAdder and CraftEngine [work too](custom-items.md).

## 2. Load it

Run `/morechickens reload`. If you made a mistake, the message says what to fix, and nothing changes until you do.

## 3. Try it

```
/morechickens spawn netherite
```

## Next

- Let players [find it in nature, or teach it](find-and-breed.md)
- Give it a [3D model](3d-models.md)
- See [every option of a chicken](config-files.md#chickensyml)
