package fr.traqueur.morechickens.commands;

import fr.traqueur.commands.command.CommandContext;
import fr.traqueur.commands.command.CommandDefinition;
import fr.traqueur.morechickens.Messages;
import fr.traqueur.morechickens.api.ChickenData;
import fr.traqueur.morechickens.api.ChickenManager;
import fr.traqueur.morechickens.api.ChickenType;
import fr.traqueur.morechickens.util.Text;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.JoinConfiguration;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Chicken;
import org.bukkit.entity.Player;

import java.util.Optional;

public class InfoCommand extends CommandDefinition<CommandSender> {

    private static final int REACH = 10;

    private final ChickenManager chickens;

    public InfoCommand(ChickenManager chickens) {
        super("info");
        this.chickens = chickens;

        this.permission("morechickens.command.info");
        this.description(Messages.INFO_COMMAND_DESC.raw());
        this.senderType(Player.class);
    }

    @Override
    protected void execute(CommandContext<CommandSender> context) {
        Player player = (Player) context.sender();
        Optional<ChickenData> found = player.getTargetEntity(REACH) instanceof Chicken chicken
                ? Optional.of(this.chickens.get(chicken))
                : this.chickens.get(player.getInventory().getItemInMainHand());

        found.ifPresentOrElse(data -> Messages.INFO_COMMAND_RESULT.send(player,
                "chicken", Text.parse(data.type().displayName()),
                "type", data.type().type(),
                "tier", data.type().tier(),
                "growth", data.stats().growth(),
                "gain", data.stats().gain(),
                "strength", data.stats().strength(),
                "parents", this.parents(data.type())
        ), () -> Messages.INFO_COMMAND_NO_CHICKEN.send(player));
    }

    private Component parents(ChickenType type) {
        if (type.parents().isEmpty()) {
            return Text.parse(Messages.INFO_COMMAND_NO_PARENTS.raw());
        }
        return Component.join(JoinConfiguration.separator(Component.text(" + ")), type.parents().stream()
                .map(parent -> Text.parse(this.chickens.type(parent).orElseThrow().displayName()))
                .toList());
    }
}
