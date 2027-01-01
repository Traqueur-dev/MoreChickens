package fr.traqueur.morechickens.commands;

import fr.traqueur.commands.argument.ArgumentTypes;
import fr.traqueur.commands.command.CommandContext;
import fr.traqueur.commands.command.CommandDefinition;
import fr.traqueur.commands.command.Parameter;
import fr.traqueur.commands.suggestion.SuggestionProvider;
import fr.traqueur.morechickens.Messages;
import fr.traqueur.morechickens.api.ChickenData;
import fr.traqueur.morechickens.api.ChickenManager;
import fr.traqueur.morechickens.api.ChickenType;
import fr.traqueur.morechickens.api.Stats;
import fr.traqueur.morechickens.util.Text;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Chicken;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.CreatureSpawnEvent;

public class SpawnCommand extends CommandDefinition<CommandSender> {

    private final ChickenManager chickens;
    private final Parameter<ChickenType> type = this.required("type", ChickenType.class);
    private final Parameter<Boolean> baby = this.optional("baby", Boolean.class, false);
    private final Parameter<Integer> growth = this.optional("growth", ArgumentTypes.integer(Stats.MIN, Stats.MAX), Stats.MIN);
    private final Parameter<Integer> gain = this.optional("gain", ArgumentTypes.integer(Stats.MIN, Stats.MAX), Stats.MIN);
    private final Parameter<Integer> strength = this.optional("strength", ArgumentTypes.integer(Stats.MIN, Stats.MAX), Stats.MIN);

    public SpawnCommand(ChickenManager chickens) {
        super("spawn");
        this.chickens = chickens;

        this.permission("morechickens.command.spawn");
        this.description(Messages.SPAWN_COMMAND_DESC.raw());
        this.senderType(Player.class);
        this.suggests(this.growth, SuggestionProvider.of("1", "5", "10"));
        this.suggests(this.gain, SuggestionProvider.of("1", "5", "10"));
        this.suggests(this.strength, SuggestionProvider.of("1", "5", "10"));
    }

    @Override
    protected void execute(CommandContext<CommandSender> context) {
        Player player = (Player) context.sender();
        ChickenType type = context.get(this.type);
        Stats stats = new Stats(context.get(this.growth), context.get(this.gain), context.get(this.strength));

        Chicken chicken = this.chickens.create(player.getLocation(), new ChickenData(type, stats));
        if (context.get(this.baby)) {
            chicken.setBaby();
        }
        if (!chicken.spawnAt(player.getLocation(), CreatureSpawnEvent.SpawnReason.COMMAND)) {
            // Same text as the vanilla /summon command, translated by the client
            player.sendMessage(Component.translatable("commands.summon.failed", NamedTextColor.RED));
            return;
        }
        Messages.SPAWN_COMMAND_SUCCESS.send(player, "chicken", Text.parse(type.displayName()));
    }
}
