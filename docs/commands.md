# Commands and permissions

`/morechickens` lists the commands you can use. `/chickens` and `/mch` are the same command.

`<...>` is required, `[...]` is optional.

| Command | What it does | Permission |
|---------|--------------|------------|
| `/morechickens chicken <player> <type> [amount] [growth] [gain] [strength]` | Gives chickens. The stats go from 1 to 10 | `morechickens.command.chicken` |
| `/morechickens spawn <type> [baby] [growth] [gain] [strength]` | Spawns a chicken where you are. `baby` is `true` or `false` | `morechickens.command.spawn` |
| `/morechickens catcher <player>` | Gives a chicken catcher | `morechickens.command.catcher` |
| `/morechickens machine <player> <machine>` | Gives a [machine](machines.md) | `morechickens.command.machine` |
| `/morechickens info` | Shows the type, the stats and the parents of the chicken you look at, or of the one in your hand | `morechickens.command.info` |
| `/morechickens reload` | Reads the config files again | `morechickens.command.reload` |

Operators have all the permissions. Players do not need any to use chickens and machines.

`morechickens.command.help` shows `/morechickens`. It comes with each of the other permissions. If your permission plugin does not follow `plugin.yml`, give it too.
