# 3D models with ModelEngine or BetterModel

[ModelEngine](https://mythiccraft.io/index.php?resources/) or [BetterModel](https://modrinth.com/plugin/bettermodel) can replace a chicken with your own model. MoreChickens is built with ModelEngine R4.2.0 and BetterModel 2.2.0. BetterModel 3 needs Java 25.

1. Import your model in the plugin, and give its resource pack to the players. BetterModel reads the `.bbmodel` files of `plugins/BetterModel/models/`.
2. In `chickens.yml`, add the id of the model to the chicken. With BetterModel, it is the name of the file without `.bbmodel`:

   ```yaml
   model: iron_chicken
   ```

3. Run `/morechickens reload`.

If the server has both plugins, a model is searched in ModelEngine first, then in BetterModel.

Babies use the same model at half its size. A chicken with a model does not show its `display-name`. The `normal` chicken cannot have a model.

If the model does not exist, you see the chicken of Minecraft and the console says which model is missing.

## The example models

The [example for BetterModel](../examples/bettermodel) has a model for each chicken of MoreChickens, except the normal one. They walk, move their wings, and look around.

![The 48 chickens](../examples/bettermodel/preview.png)

1. Install one of the [example packs](machines.md#give-them-their-own-look) first: the items of the chickens come from there.
2. Download `MoreChickens-BetterModel-pack` in the [last release](https://github.com/Traqueur-dev/MoreChickens/releases/latest), and copy its folder `plugins` over the one of your server. It replaces `chickens.yml`: if you changed yours, only copy the lines `model:`.
3. Restart the server. BetterModel makes its resource pack, `plugins/BetterModel/build.zip`, which the players need too. CraftEngine adds it to its own: run `/ce reload all`. Otherwise, look at how to merge two packs in the plugin that sends yours.

They are made from the chicken of [Roost](https://github.com/timrwood/roost), under the MIT license. Keep the file `LICENSE-roost.txt` if you share them.

## The item

For the item of a caught chicken, use a model of your resource pack:

```yaml
item-model: "my_pack:iron_chicken"
```

Without it, it is the `item-model` of `chicken-item` in `config.yml`.
