package fr.traqueur.morechickens.commands;

import fr.traqueur.commands.command.CommandContext;
import fr.traqueur.commands.command.CommandDefinition;
import fr.traqueur.commands.command.Parameter;
import fr.traqueur.ingenia.api.MachineType;
import fr.traqueur.morechickens.Messages;
import fr.traqueur.morechickens.MoreChickens;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class MachineCommand extends CommandDefinition<CommandSender> {

    private final MoreChickens plugin;
    private final Parameter<Player> player = this.required("player", Player.class);
    private final Parameter<MachineType> machine = this.required("machine", MachineType.class);

    public MachineCommand(MoreChickens plugin) {
        super("machine");
        this.plugin = plugin;

        this.permission("morechickens.command.machine");
        this.description(Messages.MACHINE_COMMAND_DESC.raw());
    }

    @Override
    protected void execute(CommandContext<CommandSender> context) {
        Player target = context.get(this.player);
        MachineType machine = context.get(this.machine);
        this.plugin.give(target, machine.item());
        Messages.MACHINE_COMMAND_SUCCESS.send(context.sender(), "player", target.getName(), "machine", machine.key().getKey());
    }
}
