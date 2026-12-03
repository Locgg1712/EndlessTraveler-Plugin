package vn.endlesstraveler.config;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.title.Title;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class MessageManager {
    public static final Key CHAPTER_FONT = Key.key("endlesstraveler", "chapter_title");
    public static final Key REGION_FONT = Key.key("endlesstraveler", "region_title");

    private static final MiniMessage MM = MiniMessage.miniMessage();
    private final ConfigManager configManager;

    public MessageManager(ConfigManager configManager) {
        this.configManager = configManager;
    }

    public Component parse(String raw) {
        if (raw == null || raw.isEmpty()) return Component.empty();
        return MM.deserialize(raw).decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE);
    }

    public Component parseCompact(String raw, Key font) {
        if (raw == null || raw.isEmpty()) return Component.empty();
        String stripped = raw.replace("<bold>", "").replace("</bold>", "");
        return parse(stripped).font(font != null ? font : CHAPTER_FONT);
    }

    public void showCompactBanner(Player player, String miniMessageText, Key font,
                                  Duration fadeIn, Duration stay, Duration fadeOut) {
        if (player == null || !player.isOnline()) return;
        player.showTitle(Title.title(
                Component.empty(),
                parseCompact(miniMessageText, font),
                Title.Times.times(fadeIn, stay, fadeOut)
        ));
    }

    public List<Component> parseList(List<String> lines) {
        List<Component> out = new ArrayList<>(lines.size());
        for (String line : lines) {
            out.add(parse(line));
        }
        return out;
    }

    public String raw(String key) {
        return configManager.getMessages().getString(key, "<red>Missing message: " + key);
    }

    public String format(String key, Map<String, String> placeholders) {
        String msg = raw(key);
        for (Map.Entry<String, String> entry : placeholders.entrySet()) {
            msg = msg.replace("%" + entry.getKey() + "%", entry.getValue());
        }
        return msg;
    }

    public void send(CommandSender sender, String key) {
        sendRaw(sender, raw(key));
    }

    public void send(CommandSender sender, String key, Map<String, String> placeholders) {
        sendRaw(sender, format(key, placeholders));
    }

    public void sendRaw(CommandSender sender, String miniMessageText) {
        String prefix = configManager.getMessages().getString("prefix", "");
        sender.sendMessage(MM.deserialize(prefix + miniMessageText));
    }
}
