# Use Nexo, Oraxen, ItemsAdder or CraftEngine items

Write the name of the plugin, then the id of the item, where you would write the name of a Minecraft item. It is the same in all the files.

| Plugin | Write |
|--------|-------|
| Nexo | `"nexo:mythril"` |
| Oraxen | `"oraxen:mythril"` |
| ItemsAdder | `"itemsadder:my_pack:mythril"` |
| CraftEngine | `"craftengine:my_pack:mythril"` |

## A complete chicken

```yaml
  - type: mythril
    display-name: "<aqua>Mythril Chicken"
    lays: { material: "nexo:mythril" }
    taught-by: "nexo:mythril_seed"
```

If you leave out `name` and `lore`, the item keeps the ones of its plugin.

## Where they work

- What a chicken `lays`, and what it is `taught-by`
- The catcher and the item of the chickens, in `config.yml`
- The seeds of the breeder
- The recipes
- The block of a machine. It has to be a block, not furniture. [Example packs](machines.md#give-them-their-own-look) are ready for Nexo, Oraxen, ItemsAdder and CraftEngine

## If an item is missing

The console names it. Until the item is back, its chickens lay eggs, and the catcher and the chickens use a stick and a paper. A machine or a recipe that needs it is not loaded.

These plugins load their items a moment after the start, and MoreChickens waits for them. When you reload one of them, the machines and the recipes are read again on their own.
