package vn.endlesstraveler.hook;

import net.milkbowl.vault.economy.Economy;
import org.bukkit.OfflinePlayer;
import org.bukkit.plugin.RegisteredServiceProvider;
import vn.endlesstraveler.EndlessTravelerPlugin;

public class VaultHook {
    private final EndlessTravelerPlugin plugin;
    private Economy economy;

    public VaultHook(EndlessTravelerPlugin plugin) {
        this.plugin = plugin;
        setup();
    }

    public void setup() {
        if (plugin.getServer().getPluginManager().getPlugin("Vault") == null
                && plugin.getServer().getPluginManager().getPlugin("VaultUnlocked") == null) {
            return;
        }
        RegisteredServiceProvider<Economy> rsp = plugin.getServer().getServicesManager().getRegistration(Economy.class);
        if (rsp != null) {
            economy = rsp.getProvider();
            plugin.getLogger().info("Đã kết nối Kinh Tế Vault: " + economy.getName());
        }
    }

    public boolean isAvailable() {
        return economy != null;
    }

    public double getBalance(OfflinePlayer player) {
        return economy != null ? economy.getBalance(player) : 0.0;
    }

    public boolean has(OfflinePlayer player, double amount) {
        return amount <= 0 || (economy != null && economy.has(player, amount));
    }

    public boolean withdraw(OfflinePlayer player, double amount) {
        if (amount <= 0) return true;
        if (economy == null) return false;
        return economy.withdrawPlayer(player, amount).transactionSuccess();
    }

    public void deposit(OfflinePlayer player, double amount) {
        if (amount > 0 && economy != null) {
            economy.depositPlayer(player, amount);
        }
    }

    public String format(double amount) {
        if (economy != null) {
            return economy.format(amount);
        }
        return String.format("%.0f$", amount);
    }
}
