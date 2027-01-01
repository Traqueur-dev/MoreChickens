# Troubleshooting

Look at the console first. MoreChickens writes there the names, files and recipes that are wrong.

## The plugin does not start

| The console says | What to do |
|------------------|------------|
| `Could not load config.yml` or `chickens.yml` | Fix what it says. Often a required key is missing, or the spaces before a key are wrong |
| An error about a library it cannot download | The server needs internet access the first time. Check it, then restart |
| The plugin needs a newer version of the server | MoreChickens needs Paper 1.21.4 or newer |

## I do not find any chicken

- `natural-spawn` is `true` in `config.yml`.
- They replace some of the chickens of Minecraft when these appear, mostly in new chunks. The animals that are already there do not change.
- The flocks, such as the quartz chickens of the Nether, are only in new chunks.

## I cannot catch a chicken

It is a baby: wait until it grows. Otherwise, another plugin may protect this place.

## My roost gives nothing

- The first laying takes 5 to 10 minutes, and longer for a high tier.
- Its results are not full.
- You did not take a part of the chickens: this laying is lost, and the next one works.
- Its chunk is loaded.
- The console does not say `Machine not loaded`.

## My breeder gives nothing

- It has at least 2 seeds, a chicken in **both** parent slots, and room for the result.

## My collector takes nothing

- The roost is less than 5 blocks away on each side, on the same level or up to 2 above. Not below.
- The roost has results. The collector does not take from a breeder, unless you [add it](machines.md#change-a-machine-or-add-one).

## The breeding never gives the new type

A high tier is rare. Look at its `parents` with `/morechickens info`, or set its [chance](find-and-breed.md#breed) yourself.

## A custom item is not found

See [how to write the names](custom-items.md). If you just added the item, reload its plugin, then run `/morechickens reload`.

## Still stuck

Set `debug: true` in `config.yml`, run `/morechickens reload` and do it again. Then open an [issue](https://github.com/Traqueur-dev/MoreChickens/issues) with `logs/latest.log`, your config files, and what you did.
