package fr.traqueur.morechickens.commands;

import fr.traqueur.commands.command.CommandContext;
import fr.traqueur.commands.command.CommandDefinition;
import fr.traqueur.commands.command.Parameter;
import fr.traqueur.morechickens.Messages;
import fr.traqueur.morechickens.MoreChickens;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class CatcherCommand extends CommandDefinition<CommandSender> {

    private final MoreChickens plugin;
    private final Parameter<Player> player = this.required("player", Player.class);

    public CatcherCommand(MoreChickens plugin) {
        super("catcher");
        this.plugin = plugin;

        this.permission("morechickens.command.catcher");
        this.description(Messages.CATCHER_COMMAND_DESC.raw());
    }

    @Override
    protected void execute(CommandContext<CommandSender> context) {
        Player target = context.get(this.player);
        this.plugin.give(target, this.plugin.chickens().catcher());
        Messages.CATCHER_COMMAND_SUCCESS.send(context.sender(), "player", target.getName());
    }
}
