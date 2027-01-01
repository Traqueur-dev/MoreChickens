package fr.traqueur.morechickens.util;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;

/**
 * Turns the texts of the files into components.
 */
public final class Text {

    private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();

    private Text() {
    }

    /**
     * Parses a text in MiniMessage and fills its {@code %values%}.
     *
     * @param values pairs of a name and its value. A component keeps its own colors, anything else is plain text
     */
    public static Component parse(String text, Object... values) {
        TagResolver.Builder resolver = TagResolver.builder();
        for (int i = 0; i < values.length; i += 2) {
            String name = (String) values[i];
            text = text.replace("%" + name + "%", "<" + name + ">");
            resolver.resolver(values[i + 1] instanceof Component component
                    ? Placeholder.component(name, component)
                    : Placeholder.unparsed(name, String.valueOf(values[i + 1])));
        }
        return MINI_MESSAGE.deserialize(text, resolver.build());
    }

    /**
     * Same as {@link #parse}, without the italic that Minecraft gives to the lore.
     */
    public static Component parseLore(String text, Object... values) {
        return parse(text, values).decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE);
    }

    public static String serialize(Component component) {
        return MINI_MESSAGE.serialize(component);
    }
}
