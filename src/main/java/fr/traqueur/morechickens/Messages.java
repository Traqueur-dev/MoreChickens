package fr.traqueur.morechickens;

import fr.traqueur.morechickens.util.Text;
import fr.traqueur.structura.api.Loadable;
import org.bukkit.command.CommandSender;

/**
 * The texts of {@code messages.yml}, in MiniMessage.
 */
public enum Messages implements Loadable {

    /** First line of the help. */
    COMMAND_HELP_TITLE("<green>%plugin% %version% <gray>by <gold>%authors%<gray> - Commands List"),
    /** A command in the help. */
    COMMAND_SYNTAX("<white>%usage% <gray>► <gold>%description%"),

    RELOAD_COMMAND_DESC("<gray>Reloads the plugin configuration."),
    RELOAD_SUCCESS("<green>Configuration reloaded successfully!"),

    CHICKEN_COMMAND_DESC("<gray>Gives chickens to a player."),
    CHICKEN_COMMAND_SUCCESS("<green>Successfully given %amount% %chicken% to %player%!"),

    SPAWN_COMMAND_DESC("<gray>Spawns a chicken at your location."),
    SPAWN_COMMAND_SUCCESS("<green>Successfully spawned a %chicken% at your location!"),

    CATCHER_COMMAND_DESC("<gray>Gives a chicken catcher to a player."),
    CATCHER_COMMAND_SUCCESS("<green>Successfully given a chicken catcher to %player%!"),

    MACHINE_COMMAND_DESC("<gray>Gives a machine to a player."),
    MACHINE_COMMAND_SUCCESS("<green>Successfully given %machine% to %player%!"),

    INFO_COMMAND_DESC("<gray>Shows the chicken you look at, or the one in your hand."),
    INFO_COMMAND_RESULT("<gold>%chicken% <gray>(%type%, tier %tier%)<newline><gray>Growth <white>%growth%<gray>, gain <white>%gain%<gray>, strength <white>%strength%<newline><gray>Parents: <white>%parents%"),
    /** The parents of a type that has none. */
    INFO_COMMAND_NO_PARENTS("none"),
    /** When there is no chicken to show. */
    INFO_COMMAND_NO_CHICKEN("<red>Look at a chicken, or take one in your hand."),

    /** When a player uses the catcher on a baby. */
    CATCHER_BABY("<red>This chicken is too young to be caught.");

    private final String message;

    Messages(String message) {
        this.message = message;
    }

    public String raw() {
        return this.message;
    }

    /**
     * @param values pairs of a name and its value, see {@link Text#parse}
     */
    public void send(CommandSender receiver, Object... values) {
        receiver.sendMessage(Text.parse(this.message, values));
    }
}
