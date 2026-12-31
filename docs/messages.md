# Messages

The texts of the plugin are in `plugins/MoreChickens/messages.yml`. Change them, then run `/morechickens reload`. They can have [MiniMessage](https://docs.papermc.io/adventure/minimessage/format/) colors.

If you remove a line, its default text is used and the console says which one is missing.

| Key | Where you see it | It can use |
|-----|------------------|------------|
| `command-help-title` | First line of `/morechickens` | `%plugin%`, `%version%`, `%authors%` |
| `command-syntax` | Each command in `/morechickens` | `%usage%`, `%description%` |
| `reload-command-desc` | Description of `reload` | |
| `reload-success` | After a reload | |
| `chicken-command-desc` | Description of `chicken` | |
| `chicken-command-success` | After `chicken` | `%amount%`, `%chicken%`, `%player%` |
| `spawn-command-desc` | Description of `spawn` | |
| `spawn-command-success` | After `spawn` | `%chicken%` |
| `catcher-command-desc` | Description of `catcher` | |
| `catcher-command-success` | After `catcher` | `%player%` |
| `machine-command-desc` | Description of `machine` | |
| `machine-command-success` | After `machine` | `%machine%`, `%player%` |
| `info-command-desc` | Description of `info` | |
| `info-command-result` | After `info` | `%chicken%`, `%type%`, `%tier%`, `%growth%`, `%gain%`, `%strength%`, `%parents%` |
| `info-command-no-parents` | `%parents%` of a chicken without parents | |
| `info-command-no-chicken` | `info` without a chicken | |
| `catcher-baby` | A player tries to catch a baby | |

The new descriptions of the commands appear after a restart.
