package fr.traqueur.morechickens.commands;

import fr.traqueur.commands.command.CommandContext;
import fr.traqueur.commands.command.CommandDefinition;
import fr.traqueur.morechickens.MoreChickens;
import fr.traqueur.morechickens.Messages;
import fr.traqueur.structura.exceptions.StructuraException;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.CommandSender;
import org.yaml.snakeyaml.error.YAMLException;

public class ReloadCommand extends CommandDefinition<CommandSender> {

    private final MoreChickens plugin;

    public ReloadCommand(MoreChickens plugin) {
        super("reload");
        this.plugin = plugin;

        this.permission("morechickens.command.reload");
        this.description(Messages.RELOAD_COMMAND_DESC.raw());
    }

    @Override
    protected void execute(CommandContext<CommandSender> context) {
        try {
            this.plugin.reloadConfig();
        } catch (IllegalStateException e) {
            this.report(context.sender(), e);
            return;
        }

        this.plugin.reloadRecipes();
        this.plugin.chickens().refreshAll();
        Messages.RELOAD_SUCCESS.send(context.sender());
    }

    private void report(CommandSender sender, IllegalStateException error) {
        Throwable reason = error;
        while (reason.getCause() != null) {
            reason = reason.getCause();
        }
        // A mistake in a file is explained by its message, anything else needs the stack trace
        if (reason instanceof YAMLException || reason instanceof StructuraException || reason instanceof IllegalArgumentException) {
            this.plugin.getSLF4JLogger().error("Nothing was reloaded. {}", error.getMessage());
        } else {
            this.plugin.getSLF4JLogger().error("Nothing was reloaded. {}", error.getMessage(), error);
        }
        // Not MiniMessage: the reason can quote tags from the file
        sender.sendMessage(Component.text(error.getMessage(), NamedTextColor.RED));
    }
}
