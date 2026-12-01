package vn.endlesstraveler.hook;

import io.lumine.mythic.bukkit.MythicBukkit;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import vn.endlesstraveler.EndlessTravelerPlugin;

public class MythicMobsHook {
    private final EndlessTravelerPlugin plugin;
    private final boolean available;

    public MythicMobsHook(EndlessTravelerPlugin plugin) {
        this.plugin = plugin;
        this.available = plugin.getServer().getPluginManager().isPluginEnabled("MythicMobs");
        if (available) {
            plugin.getLogger().info("Đã kết nối MythicMobs Free! Boss & kỹ năng đã sẵn sàng.");
        } else {
            plugin.getLogger().warning("Không tìm thấy MythicMobs -> Tính năng triệu hồi Boss sẽ bị vô hiệu hóa.");
        }
    }

    public boolean isAvailable() {
        return available && plugin.getServer().getPluginManager().isPluginEnabled("MythicMobs");
    }

    public Entity spawnMob(String mythicId, Location location) {
        if (!isAvailable() || mythicId == null || location == null) return null;
        try {
            return MythicBukkit.inst().getAPIHelper().spawnMythicMob(mythicId, location);
        } catch (Throwable e) {
            plugin.getLogger().warning("Không thể triệu hồi MythicMob '" + mythicId + "': " + e.getMessage());
            return null;
        }
    }
}
