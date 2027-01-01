package fr.traqueur.morechickens.commands;

import fr.traqueur.commands.command.CommandContext;
import fr.traqueur.commands.command.CommandDefinition;
import fr.traqueur.commands.description.CommandDescription;
import fr.traqueur.morechickens.Messages;
import fr.traqueur.morechickens.MoreChickens;
import fr.traqueur.morechickens.util.Text;
import io.papermc.paper.plugin.configuration.PluginMeta;
import org.bukkit.command.CommandSender;

public class MoreChickensRootCommand extends CommandDefinition<CommandSender> {

    private final MoreChickens plugin;

    public MoreChickensRootCommand(MoreChickens plugin) {
        super("morechickens");
        this.plugin = plugin;

        this.aliases("chickens", "mch");
        // Also checked for the subcommands: plugin.yml gives it with each of their permissions
        this.permission("morechickens.command.help");
        this.subcommand(new CatcherCommand(plugin));
        this.subcommand(new ChickenCommand(plugin));
        this.subcommand(new InfoCommand(plugin.chickens()));
        this.subcommand(new MachineCommand(plugin));
        this.subcommand(new ReloadCommand(plugin));
        this.subcommand(new SpawnCommand(plugin.chickens()));
    }

    @Override
    protected void execute(CommandContext<CommandSender> context) {
        CommandSender sender = context.sender();
        PluginMeta plugin = this.plugin.getPluginMeta();
        Messages.COMMAND_HELP_TITLE.send(sender,
                "plugin", plugin.getName(),
                "authors", String.join(", ", plugin.getAuthors()),
                "version", plugin.getVersion());
        for (CommandDescription subcommand : CommandDescription.of(context.command()).children()) {
            if (subcommand.permission().map(sender::hasPermission).orElse(true)) {
                Messages.COMMAND_SYNTAX.send(sender,
                        "usage", subcommand.usage(),
                        "description", Text.parse(subcommand.description()));
            }
        }
    }
}
