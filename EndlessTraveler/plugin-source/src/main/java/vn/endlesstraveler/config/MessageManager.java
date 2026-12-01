package vn.endlesstraveler.config;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.command.CommandSender;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class MessageManager {
    private static final MiniMessage MM = MiniMessage.miniMessage();
    private final ConfigManager configManager;

    public MessageManager(ConfigManager configManager) {
        this.configManager = configManager;
    }

    public Component parse(String raw) {
        if (raw == null || raw.isEmpty()) return Component.empty();
        return MM.deserialize(raw).decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE);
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
