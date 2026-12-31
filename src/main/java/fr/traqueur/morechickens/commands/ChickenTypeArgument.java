package fr.traqueur.morechickens.commands;

import fr.traqueur.commands.argument.ArgumentType;
import fr.traqueur.commands.argument.ParseResult;
import fr.traqueur.commands.message.MessageKeys;
import fr.traqueur.commands.suggestion.Suggestion;
import fr.traqueur.morechickens.api.ChickenManager;
import fr.traqueur.morechickens.api.ChickenType;
import org.bukkit.command.CommandSender;

import java.util.List;

public record ChickenTypeArgument(ChickenManager chickens) implements ArgumentType<CommandSender, ChickenType> {

    @Override
    public Class<ChickenType> valueType() {
        return ChickenType.class;
    }

    @Override
    public ParseResult<ChickenType> parse(CommandSender sender, String input) {
        return this.chickens.type(input)
                .map(ParseResult::success)
                .orElseGet(() -> ParseResult.failure(MessageKeys.ARGUMENT_CHOICE_INVALID
                        .with("input", input)
                        .with("choices", String.join(", ", this.ids()))));
    }

    @Override
    public List<Suggestion> suggest(CommandSender sender, String input) {
        return this.ids().stream().map(Suggestion::of).toList();
    }

    // Read each time: the types change on reload
    private List<String> ids() {
        return this.chickens.types().stream().map(ChickenType::type).toList();
    }
}
