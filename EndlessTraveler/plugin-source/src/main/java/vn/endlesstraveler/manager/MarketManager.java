package vn.endlesstraveler.manager;

import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import vn.endlesstraveler.EndlessTravelerPlugin;
import vn.endlesstraveler.util.InventoryUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;

public class MarketManager {
    public static final int MAX_LISTINGS_PER_PLAYER = 8;
    public static final double MIN_PRICE = 10.0;
    public static final double MAX_PRICE = 10_000_000.0;

    private static final Set<String> RETIRED_WEAPONS = Set.of(
            "et_blade_echo", "et_staff_frost", "et_staff_snake", "et_staff_anubis", "et_gauntlet_titan"
    );

    public record MarketListing(
            int id,
            UUID sellerUuid,
            String sellerName,
            String itemId,
            String displayName,
            int amount,
            double priceVault,
            String itemData,
            long createdAt
    ) {}

    private final EndlessTravelerPlugin plugin;

    public MarketManager(EndlessTravelerPlugin plugin) {
        this.plugin = plugin;
    }

    public static boolean isBlockedItemId(String itemId) {
        if (itemId == null || itemId.isBlank()) return false;
        String lower = itemId.toLowerCase(Locale.ROOT);
        if (lower.equals("et_handbook") || lower.equals("et_guide_book")) return true;
        if (lower.startsWith("et_summon_")) return true;
        return RETIRED_WEAPONS.contains(lower);
    }

    public String validateItemForMarket(ItemStack stack) {
        if (stack == null || stack.getType() == Material.AIR || stack.getAmount() <= 0) {
            return "<red>Không có vật phẩm hợp lệ để đăng bán!</red>";
        }
        String itemId = plugin.getOraxenHook().getItemId(stack);
        List<String> soulbound = plugin.getConfigManager().getConfig().getStringList("plugin.soulbound-items");
        if (itemId != null && soulbound.stream().anyMatch(s -> s.equalsIgnoreCase(itemId))) {
            return "<red>Vật phẩm gắn linh hồn (Soulbound) không thể bán lên Chợ!</red>";
        }
        if (isBlockedItemId(itemId)) {
            return "<red>Vật phẩm này bị khóa giao dịch trên Chợ Người Chơi!</red>";
        }
        return null;
    }

    public synchronized boolean listItemFromSlot(Player seller, int invSlot, double priceVault) {
        if (seller == null || !seller.isOnline()) return false;
        if (!plugin.getVaultHook().isAvailable()) {
            seller.sendMessage(plugin.getMessages().parse("<red>Vault Economy chưa sẵn sàng trên server!</red>"));
            seller.playSound(seller.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.8f, 1.0f);
            return false;
        }
        if (!Double.isFinite(priceVault) || priceVault < MIN_PRICE || priceVault > MAX_PRICE) {
            plugin.getMessages().send(seller, "market-invalid-price", Map.of(
                    "min", plugin.getVaultHook().format(MIN_PRICE),
                    "max", plugin.getVaultHook().format(MAX_PRICE)
            ));
            seller.playSound(seller.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.8f, 1.0f);
            return false;
        }
        if (invSlot < 0 || invSlot >= seller.getInventory().getSize()) {
            return false;
        }
        ItemStack raw = seller.getInventory().getItem(invSlot);
        String blockReason = validateItemForMarket(raw);
        if (blockReason != null) {
            seller.sendMessage(plugin.getMessages().parse(blockReason));
            seller.playSound(seller.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.8f, 1.0f);
            return false;
        }

        Connection conn = plugin.getDatabaseManager().getConnection();
        if (conn == null) return false;

        int existingCount = countListingsBySeller(seller.getUniqueId());
        if (existingCount >= MAX_LISTINGS_PER_PLAYER) {
            plugin.getMessages().send(seller, "market-limit-reached", Map.of(
                    "max", String.valueOf(MAX_LISTINGS_PER_PLAYER)
            ));
            seller.playSound(seller.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.8f, 1.0f);
            return false;
        }

        ItemStack stackToSell = raw.clone();
        String itemId = plugin.getOraxenHook().getItemId(stackToSell);
        if (itemId == null) itemId = stackToSell.getType().name();
        String displayName = resolvePlainDisplayName(stackToSell, itemId);
        String encoded = serializeItem(stackToSell);
        if (encoded == null) {
            seller.sendMessage(plugin.getMessages().parse("<red>Không thể mã hóa vật phẩm này để đăng bán!</red>"));
            return false;
        }

        // Remove from player inventory BEFORE committing listing so any failure safely rolls back.
        seller.getInventory().setItem(invSlot, null);

        String sql = """
            INSERT INTO et_market_listings
            (seller_uuid, seller_name, item_id, display_name, amount, price_vault, item_data, created_at)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, seller.getUniqueId().toString());
            ps.setString(2, seller.getName());
            ps.setString(3, itemId);
            ps.setString(4, displayName);
            ps.setInt(5, stackToSell.getAmount());
            ps.setDouble(6, priceVault);
            ps.setString(7, encoded);
            ps.setLong(8, System.currentTimeMillis());
            ps.executeUpdate();
        } catch (SQLException e) {
            InventoryUtil.giveOrDrop(plugin, seller, stackToSell);
            plugin.getLogger().warning("Lỗi đăng bán vật phẩm lên Shop 2: " + e.getMessage());
            seller.sendMessage(plugin.getMessages().parse("<red>Lỗi cơ sở dữ liệu khi đăng bán, vật phẩm đã được hoàn trả!</red>"));
            return false;
        }

        seller.playSound(seller.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.85f, 1.2f);
        plugin.getMessages().send(seller, "market-listed", Map.of(
                "item", stackToSell.getAmount() + "x " + displayName,
                "price", plugin.getVaultHook().format(priceVault)
        ));
        return true;
    }

    public synchronized boolean buyListing(Player buyer, int listingId) {
        if (buyer == null || !buyer.isOnline()) return false;
        if (!plugin.getVaultHook().isAvailable()) {
            buyer.sendMessage(plugin.getMessages().parse("<red>Vault Economy chưa sẵn sàng trên server!</red>"));
            return false;
        }

        MarketListing listing = getListing(listingId);
        if (listing == null) {
            plugin.getMessages().send(buyer, "market-listing-gone");
            buyer.playSound(buyer.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.8f, 1.0f);
            return false;
        }
        if (listing.sellerUuid().equals(buyer.getUniqueId())) {
            buyer.sendMessage(plugin.getMessages().parse("<yellow>Đây là vật phẩm bạn tự đăng! Hãy mở mục <white>Tin Đăng Của Tôi</white> để gỡ xuống.</yellow>"));
            buyer.playSound(buyer.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.8f, 1.0f);
            return false;
        }

        ItemStack item = deserializeItem(listing.itemData());
        if (item == null) {
            buyer.sendMessage(plugin.getMessages().parse("<red>Dữ liệu vật phẩm bị lỗi, không thể mua!</red>"));
            return false;
        }
        if (!InventoryUtil.canFit(buyer, List.of(item))) {
            plugin.getMessages().send(buyer, "inventory-full-need-slots", Map.of(
                    "needed", String.valueOf(InventoryUtil.missingSlots(buyer, List.of(item)))
            ));
            buyer.playSound(buyer.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.8f, 1.0f);
            return false;
        }
        if (!plugin.getVaultHook().has(buyer, listing.priceVault())) {
            plugin.getMessages().send(buyer, "shop-not-enough-money", Map.of(
                    "price", plugin.getVaultHook().format(listing.priceVault())
            ));
            buyer.playSound(buyer.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.8f, 1.0f);
            return false;
        }

        if (!deleteListingById(listingId)) {
            plugin.getMessages().send(buyer, "market-listing-gone");
            buyer.playSound(buyer.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.8f, 1.0f);
            return false;
        }

        plugin.getVaultHook().withdraw(buyer, listing.priceVault());
        InventoryUtil.giveOrDrop(plugin, buyer, item);

        Player sellerOnline = Bukkit.getPlayer(listing.sellerUuid());
        if (sellerOnline != null && sellerOnline.isOnline()) {
            plugin.getVaultHook().deposit(sellerOnline, listing.priceVault());
            plugin.getMessages().send(sellerOnline, "market-sold-notify", Map.of(
                    "buyer", buyer.getName(),
                    "item", listing.amount() + "x " + listing.displayName(),
                    "price", plugin.getVaultHook().format(listing.priceVault())
            ));
            sellerOnline.playSound(sellerOnline.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.8f, 1.35f);
        } else {
            recordPendingEarning(listing.sellerUuid(), listing.priceVault(),
                    buyer.getName() + " đã mua " + listing.amount() + "x " + listing.displayName());
        }

        buyer.playSound(buyer.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.85f, 1.15f);
        plugin.getMessages().send(buyer, "market-bought", Map.of(
                "item", listing.amount() + "x " + listing.displayName(),
                "seller", listing.sellerName(),
                "price", plugin.getVaultHook().format(listing.priceVault())
        ));
        return true;
    }

    public synchronized boolean cancelListing(Player actor, int listingId, boolean bypassOwner) {
        if (actor == null || !actor.isOnline()) return false;
        MarketListing listing = getListing(listingId);
        if (listing == null) {
            plugin.getMessages().send(actor, "market-listing-gone");
            actor.playSound(actor.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.8f, 1.0f);
            return false;
        }
        if (!bypassOwner && !listing.sellerUuid().equals(actor.getUniqueId())) {
            actor.sendMessage(plugin.getMessages().parse("<red>Bạn không phải chủ nhân của tin đăng này!</red>"));
            return false;
        }
        ItemStack item = deserializeItem(listing.itemData());
        if (item == null) {
            deleteListingById(listingId);
            return false;
        }
        if (!InventoryUtil.canFit(actor, List.of(item))) {
            plugin.getMessages().send(actor, "inventory-full-need-slots", Map.of(
                    "needed", String.valueOf(InventoryUtil.missingSlots(actor, List.of(item)))
            ));
            actor.playSound(actor.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.8f, 1.0f);
            return false;
        }
        if (!deleteListingById(listingId)) {
            plugin.getMessages().send(actor, "market-listing-gone");
            return false;
        }
        InventoryUtil.giveOrDrop(plugin, actor, item);
        actor.playSound(actor.getLocation(), Sound.UI_BUTTON_CLICK, 0.8f, 1.25f);
        plugin.getMessages().send(actor, "market-cancelled", Map.of(
                "item", listing.amount() + "x " + listing.displayName()
        ));
        return true;
    }

    public synchronized void payoutPendingEarnings(Player player) {
        if (player == null || !player.isOnline() || !plugin.getVaultHook().isAvailable()) return;
        Connection conn = plugin.getDatabaseManager().getConnection();
        if (conn == null) return;

        List<Integer> paidIds = new ArrayList<>();
        double total = 0.0;
        String selectSql = "SELECT id, amount FROM et_market_earnings WHERE seller_uuid = ? ORDER BY id ASC";
        try (PreparedStatement ps = conn.prepareStatement(selectSql)) {
            ps.setString(1, player.getUniqueId().toString());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    paidIds.add(rs.getInt("id"));
                    total += rs.getDouble("amount");
                }
            }
        } catch (SQLException e) {
            plugin.getLogger().warning("Lỗi đọc tiền chờ Shop 2 cho " + player.getName() + ": " + e.getMessage());
            return;
        }

        if (paidIds.isEmpty() || total <= 0.0) return;

        String delSql = "DELETE FROM et_market_earnings WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(delSql)) {
            for (int id : paidIds) {
                ps.setInt(1, id);
                ps.addBatch();
            }
            ps.executeBatch();
        } catch (SQLException e) {
            plugin.getLogger().warning("Lỗi xóa tiền chờ Shop 2 cho " + player.getName() + ": " + e.getMessage());
            return;
        }

        plugin.getVaultHook().deposit(player, total);
        plugin.getMessages().send(player, "market-offline-earnings", Map.of(
                "count", String.valueOf(paidIds.size()),
                "total", plugin.getVaultHook().format(total)
        ));
        player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.85f, 1.25f);
    }

    public synchronized List<MarketListing> getListings() {
        return queryListings("SELECT * FROM et_market_listings ORDER BY created_at DESC", null);
    }

    public synchronized List<MarketListing> getListingsBySeller(UUID sellerUuid) {
        return queryListings("SELECT * FROM et_market_listings WHERE seller_uuid = ? ORDER BY created_at DESC",
                sellerUuid != null ? sellerUuid.toString() : null);
    }

    public synchronized int countListingsBySeller(UUID sellerUuid) {
        Connection conn = plugin.getDatabaseManager().getConnection();
        if (conn == null || sellerUuid == null) return 0;
        try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM et_market_listings WHERE seller_uuid = ?")) {
            ps.setString(1, sellerUuid.toString());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException ignored) {
        }
        return 0;
    }

    public synchronized MarketListing getListing(int listingId) {
        Connection conn = plugin.getDatabaseManager().getConnection();
        if (conn == null) return null;
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM et_market_listings WHERE id = ?")) {
            ps.setInt(1, listingId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapListing(rs);
            }
        } catch (SQLException ignored) {
        }
        return null;
    }

    public ItemStack deserializeItem(String data) {
        if (data == null || data.isBlank()) return null;
        try {
            byte[] bytes = Base64.getDecoder().decode(data);
            ItemStack[] items = ItemStack.deserializeItemsFromBytes(bytes);
            if (items.length > 0 && items[0] != null && items[0].getType() != Material.AIR) {
                ItemStack stack = items[0].clone();
                String itemId = plugin.getOraxenHook().getItemId(stack);
                if (plugin.getCrownManager() != null && plugin.getCrownManager().isCrown(itemId)) {
                    plugin.getCrownManager().applyCrownLore(stack, itemId);
                }
                if (plugin.getCombatManager() != null && CombatManager.getWeaponSpec(itemId) != null) {
                    plugin.getCombatManager().applyWeaponLore(stack, itemId);
                }
                return stack;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private String serializeItem(ItemStack stack) {
        try {
            byte[] bytes = ItemStack.serializeItemsAsBytes(new ItemStack[]{stack});
            return Base64.getEncoder().encodeToString(bytes);
        } catch (Throwable e) {
            return null;
        }
    }

    private String resolvePlainDisplayName(ItemStack stack, String itemId) {
        ItemMeta meta = stack.getItemMeta();
        if (meta != null && meta.hasDisplayName() && meta.displayName() != null) {
            String plain = PlainTextComponentSerializer.plainText().serialize(meta.displayName()).trim();
            if (!plain.isEmpty()) return plain;
        }
        String friendly = plugin.getOraxenHook().friendlyName(itemId);
        return (friendly != null && !friendly.isEmpty()) ? friendly : stack.getType().name();
    }

    private List<MarketListing> queryListings(String sql, String param) {
        List<MarketListing> out = new ArrayList<>();
        Connection conn = plugin.getDatabaseManager().getConnection();
        if (conn == null) return out;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            if (param != null) {
                ps.setString(1, param);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(mapListing(rs));
                }
            }
        } catch (SQLException e) {
            plugin.getLogger().warning("Lỗi truy vấn danh sách Shop 2: " + e.getMessage());
        }
        return out;
    }

    private boolean deleteListingById(int listingId) {
        Connection conn = plugin.getDatabaseManager().getConnection();
        if (conn == null) return false;
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM et_market_listings WHERE id = ?")) {
            ps.setInt(1, listingId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            plugin.getLogger().warning("Lỗi xóa tin đăng Shop 2 #" + listingId + ": " + e.getMessage());
            return false;
        }
    }

    private void recordPendingEarning(UUID sellerUuid, double amount, String summary) {
        Connection conn = plugin.getDatabaseManager().getConnection();
        if (conn == null || sellerUuid == null || amount <= 0) return;
        String sql = "INSERT INTO et_market_earnings (seller_uuid, amount, summary, created_at) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, sellerUuid.toString());
            ps.setDouble(2, amount);
            ps.setString(3, summary != null ? summary : "");
            ps.setLong(4, System.currentTimeMillis());
            ps.executeUpdate();
        } catch (SQLException e) {
            plugin.getLogger().warning("Lỗi ghi nhận tiền chờ Shop 2 cho " + sellerUuid + ": " + e.getMessage());
        }
    }

    private static MarketListing mapListing(ResultSet rs) throws SQLException {
        return new MarketListing(
                rs.getInt("id"),
                UUID.fromString(rs.getString("seller_uuid")),
                rs.getString("seller_name"),
                rs.getString("item_id"),
                rs.getString("display_name"),
                rs.getInt("amount"),
                rs.getDouble("price_vault"),
                rs.getString("item_data"),
                rs.getLong("created_at")
        );
    }
}
