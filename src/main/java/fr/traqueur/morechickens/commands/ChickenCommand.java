package fr.traqueur.morechickens.commands;

import fr.traqueur.commands.argument.ArgumentTypes;
import fr.traqueur.commands.command.CommandContext;
import fr.traqueur.commands.command.CommandDefinition;
import fr.traqueur.commands.command.Parameter;
import fr.traqueur.commands.suggestion.SuggestionProvider;
import fr.traqueur.morechickens.Messages;
import fr.traqueur.morechickens.MoreChickens;
import fr.traqueur.morechickens.api.ChickenData;
import fr.traqueur.morechickens.api.ChickenType;
import fr.traqueur.morechickens.api.Stats;
import fr.traqueur.morechickens.util.Text;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class ChickenCommand extends CommandDefinition<CommandSender> {

    private final MoreChickens plugin;
    private final Parameter<Player> player = this.required("player", Player.class);
    private final Parameter<ChickenType> type = this.required("type", ChickenType.class);
    private final Parameter<Integer> amount = this.optional("amount", ArgumentTypes.integer(1, 16), 1);
    private final Parameter<Integer> growth = this.optional("growth", ArgumentTypes.integer(Stats.MIN, Stats.MAX), Stats.MIN);
    private final Parameter<Integer> gain = this.optional("gain", ArgumentTypes.integer(Stats.MIN, Stats.MAX), Stats.MIN);
    private final Parameter<Integer> strength = this.optional("strength", ArgumentTypes.integer(Stats.MIN, Stats.MAX), Stats.MIN);

    public ChickenCommand(MoreChickens plugin) {
        super("chicken");
        this.plugin = plugin;

        this.permission("morechickens.command.chicken");
        this.description(Messages.CHICKEN_COMMAND_DESC.raw());
        this.suggests(this.amount, SuggestionProvider.of("1", "8", "16"));
        this.suggests(this.growth, SuggestionProvider.of("1", "5", "10"));
        this.suggests(this.gain, SuggestionProvider.of("1", "5", "10"));
        this.suggests(this.strength, SuggestionProvider.of("1", "5", "10"));
    }

    @Override
    protected void execute(CommandContext<CommandSender> context) {
        Player target = context.get(this.player);
        ChickenType type = context.get(this.type);
        Stats stats = new Stats(context.get(this.growth), context.get(this.gain), context.get(this.strength));

        ItemStack item = this.plugin.chickens().item(new ChickenData(type, stats)).asQuantity(context.get(this.amount));
        this.plugin.give(target, item);
        Messages.CHICKEN_COMMAND_SUCCESS.send(context.sender(),
                "amount", context.get(this.amount),
                "chicken", Text.parse(type.displayName()),
                "player", target.getName());
    }
}
