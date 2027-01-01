# Recipes

The recipes of the catcher and of the machines are in `plugins/MoreChickens/recipes/`, one file each. Change them or add your own. For example, this gives an iron chicken for a flint chicken and 8 iron blocks:

```yaml
type: shaped
pattern:
  - "III"
  - "ICI"
  - "III"
ingredients:
  I: iron_block
  C: "morechickens:flint"
result:
  item: "morechickens:iron"
  amount: 1
```

Run `/morechickens reload` to read the files again. A file with a mistake is skipped, and the console says what to fix.

## How to write an item

| Item | Write |
|------|-------|
| Of Minecraft | `iron_block` |
| Any item of a tag, as an ingredient | `"#planks"` |
| The catcher | `"morechickens:catcher"` |
| A machine | `"morechickens:roost"`, with the name of its file |
| A chicken | `"morechickens:iron"`, with its type. As a result, its stats are 1 |
| Any chicken, as an ingredient | `"morechickens:chicken"` |
| Of Nexo, Oraxen, ItemsAdder or CraftEngine | `"nexo:my_item"`, [as in the other files](custom-items.md) |

The [RecipesAPI documentation](https://github.com/Traqueur-Dev/RecipesAPI/blob/main/docs/files.md) has the other types of recipes, such as furnaces and stonecutters, and the optional keys, such as `group` and `category`, which sort the recipe book.
