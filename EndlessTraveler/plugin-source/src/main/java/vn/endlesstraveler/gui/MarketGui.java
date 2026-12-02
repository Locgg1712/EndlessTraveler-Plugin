package vn.endlesstraveler.gui;

import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import vn.endlesstraveler.EndlessTravelerPlugin;
import vn.endlesstraveler.manager.MarketManager;

import java.util.ArrayList;
import java.util.List;

public class MarketGui {
    private static final int[] SLOTS = {
            10, 11, 12, 13, 14, 15, 16,
            19, 20, 21, 22, 23, 24, 25,
            28, 29, 30, 31, 32, 33, 34,
            37, 38, 39, 40, 41, 42, 43
    };

    public static void open(EndlessTravelerPlugin plugin, Player player, int page) {
        List<MarketManager.MarketListing> all = plugin.getMarketManager().getListings();
        int myCount = plugin.getMarketManager().countListingsBySeller(player.getUniqueId());
        int pageSize = SLOTS.length;
        int totalPages = Math.max(1, (int) Math.ceil(all.size() / (double) pageSize));
        int safePage = Math.max(0, Math.min(totalPages - 1, page));

        MenuHolder menu = new MenuHolder(plugin, 54,
                "<light_purple><bold>🏪 Shop 2: Chợ Người Chơi</bold></light_purple> <gray>(" + (safePage + 1) + "/" + totalPages + ")</gray>");
        menu.fillBorder(plugin, Material.PURPLE_STAINED_GLASS_PANE);

        menu.setItem(2, MenuHolder.makeIcon(plugin, Material.EMERALD,
                "<green><bold>➕ Đăng Bán Vật Phẩm</bold></green>",
                List.of(
                        "<gray>Đưa vật phẩm từ túi đồ lên Chợ Người Chơi.",
                        "<gray>Bạn có thể chọn giá trực tiếp hoặc gõ:",
                        "<yellow>/et sell <giá></yellow> <gray>khi đang cầm trên tay.",
                        "",
                        "<green>▸ Click để chọn đồ đăng bán"
                ), true), (p, c) -> {
            p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.7f, 1.2f);
            openSellPicker(plugin, p, -1, 500.0);
        });

        String vaultBal = plugin.getVaultHook().isAvailable()
                ? plugin.getVaultHook().format(plugin.getVaultHook().getBalance(player))
                : "0";
        menu.setItem(4, MenuHolder.makeIcon(plugin, Material.SUNFLOWER,
                "<gold><bold>Ví & Thống Kê Shop 2</bold></gold>",
                List.of(
                        "<gray>Tiền Vault: <yellow>" + vaultBal + "</yellow>",
                        "<gray>Tổng tin rao trên Chợ: <aqua>" + all.size() + " món</aqua>",
                        "<gray>Tin của bạn: <green>" + myCount + "/" + MarketManager.MAX_LISTINGS_PER_PLAYER + "</green>",
                        "",
                        "<gray>Không thu thuế · Tiền chuyển thẳng cho người bán!"
                ), true), null);

        menu.setItem(6, MenuHolder.makeIcon(plugin, Material.ENDER_CHEST,
                "<aqua><bold>📦 Tin Đăng Của Tôi (" + myCount + "/" + MarketManager.MAX_LISTINGS_PER_PLAYER + ")</bold></aqua>",
                List.of(
                        "<gray>Xem lại các món bạn đang rao bán",
                        "<gray>và gỡ xuống hoàn trả về túi đồ.",
                        "",
                        "<yellow>▸ Click để quản lý tin đăng"
                ), false), (p, c) -> {
            p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.7f, 1.2f);
            openMyListings(plugin, p);
        });

        menu.setItem(8, MenuHolder.makeIcon(plugin, Material.COMPASS,
                "<green><bold>🔄 Làm Mới Danh Sách</bold></green>",
                List.of("<gray>Tải lại các tin rao mới nhất từ người chơi."), false), (p, c) -> {
            p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.7f, 1.2f);
            open(plugin, p, safePage);
        });

        if (all.isEmpty()) {
            menu.setItem(22, MenuHolder.makeIcon(plugin, Material.PAPER,
                    "<yellow><bold>Chưa Có Vật Phẩm Nào Đang Bán</bold></yellow>",
                    List.of(
                            "<gray>Hãy là người đầu tiên đăng đồ lên Chợ!",
                            "<green>• Click nút <white>➕ Đăng Bán Vật Phẩm</white> ở góc trên",
                            "<green>• Hoặc cầm đồ và gõ <white>/et sell <giá></white>"
                    ), false), null);
        } else {
            int start = safePage * pageSize;
            for (int i = 0; i < pageSize && (start + i) < all.size(); i++) {
                MarketManager.MarketListing listing = all.get(start + i);
                boolean isOwner = listing.sellerUuid().equals(player.getUniqueId());
                ItemStack icon = buildListingIcon(plugin, listing, isOwner, false);
                menu.setItem(SLOTS[i], icon, (p, click) -> {
                    if (isOwner) {
                        if (click.isRightClick()) {
                            plugin.getMarketManager().cancelListing(p, listing.id(), false);
                            open(plugin, p, safePage);
                        } else {
                            p.sendMessage(plugin.getMessages().parse(
                                    "<yellow>Đây là vật phẩm bạn đăng — <white>Chuột phải</white> để gỡ xuống!</yellow>"));
                        }
                        return;
                    }
                    plugin.getMarketManager().buyListing(p, listing.id());
                    open(plugin, p, safePage);
                });
            }
        }

        menu.setItem(45, MenuHolder.makeIcon(plugin, Material.GOLD_INGOT,
                "<gold><bold>🪙 Về Shop 1 (Vô Tận Lữ Quán)</bold></gold>",
                List.of("<yellow>▸ Click để mở Shop NPC hệ thống"), false), (p, c) -> {
            p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.7f, 1.1f);
            ShopGui.open(plugin, p, 0);
        });

        if (safePage > 0) {
            menu.setItem(48, MenuHolder.makeIcon(plugin, Material.SPECTRAL_ARROW,
                    "<yellow>◀ Trang Trước</yellow>", List.of(), false), (p, c) -> {
                p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.7f, 1.1f);
                open(plugin, p, safePage - 1);
            });
        }
        menu.setItem(49, MenuHolder.makeIcon(plugin, Material.ARROW,
                "<yellow>◀ Quay lại Sổ Tay</yellow>", List.of(), false), (p, c) -> MainMenuGui.open(plugin, p));
        if (safePage < totalPages - 1) {
            menu.setItem(50, MenuHolder.makeIcon(plugin, Material.SPECTRAL_ARROW,
                    "<yellow>Trang Sau ▶</yellow>", List.of(), false), (p, c) -> {
                p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.7f, 1.1f);
                open(plugin, p, safePage + 1);
            });
        }

        player.openInventory(menu.getInventory());
    }

    public static void openMyListings(EndlessTravelerPlugin plugin, Player player) {
        List<MarketManager.MarketListing> mine = plugin.getMarketManager().getListingsBySeller(player.getUniqueId());
        MenuHolder menu = new MenuHolder(plugin, 54,
                "<aqua><bold>📦 Tin Đăng Của Tôi</bold></aqua> <gray>(" + mine.size() + "/" + MarketManager.MAX_LISTINGS_PER_PLAYER + ")</gray>");
        menu.fillBorder(plugin, Material.CYAN_STAINED_GLASS_PANE);

        if (mine.isEmpty()) {
            menu.setItem(22, MenuHolder.makeIcon(plugin, Material.BARRIER,
                    "<gray>Bạn chưa đăng bán vật phẩm nào</gray>",
                    List.of("<yellow>Click <white>➕ Đăng Bán</white> ở Shop 2 hoặc dùng <white>/et sell <giá></white>"),
                    false), null);
        } else {
            for (int i = 0; i < Math.min(SLOTS.length, mine.size()); i++) {
                MarketManager.MarketListing listing = mine.get(i);
                ItemStack icon = buildListingIcon(plugin, listing, true, true);
                menu.setItem(SLOTS[i], icon, (p, click) -> {
                    plugin.getMarketManager().cancelListing(p, listing.id(), false);
                    openMyListings(plugin, p);
                });
            }
        }

        menu.setItem(49, MenuHolder.makeIcon(plugin, Material.ARROW,
                "<yellow>◀ Quay lại Chợ Người Chơi</yellow>", List.of(), false), (p, c) -> {
            p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.7f, 1.1f);
            open(plugin, p, 0);
        });

        player.openInventory(menu.getInventory());
    }

    public static void openSellPicker(EndlessTravelerPlugin plugin, Player player, int selectedSlot, double priceVault) {
        double safePrice = clampPrice(priceVault);
        MenuHolder menu = new MenuHolder(plugin, 54, "<green><bold>➕ Chọn Đồ & Định Giá (Shop 2)</bold></green>");
        menu.fillBorder(plugin, Material.LIME_STAINED_GLASS_PANE);

        ItemStack selected = (selectedSlot >= 0 && selectedSlot < player.getInventory().getSize())
                ? player.getInventory().getItem(selectedSlot)
                : null;
        if (selected != null && selected.getType() != Material.AIR) {
            ItemStack preview = selected.clone();
            menu.setItem(13, preview, null);
        } else {
            menu.setItem(13, MenuHolder.makeIcon(plugin, Material.LIGHT_GRAY_STAINED_GLASS_PANE,
                    "<yellow><bold>Chưa Chọn Vật Phẩm</bold></yellow>",
                    List.of(
                            "<gray>Hãy click vào vật phẩm muốn bán",
                            "<gray>ngay trong túi đồ phía dưới!",
                            "",
                            "<dark_gray>Mẹo nhanh: cầm đồ và gõ /et sell <giá>"
                    ), false), null);
        }

        setPriceDeltaButton(plugin, menu, 28, selectedSlot, safePrice, -1000.0, Material.RED_CONCRETE, "<red>-1,000</red>");
        setPriceDeltaButton(plugin, menu, 29, selectedSlot, safePrice, -100.0, Material.ORANGE_CONCRETE, "<gold>-100</gold>");
        setPriceDeltaButton(plugin, menu, 30, selectedSlot, safePrice, -10.0, Material.YELLOW_CONCRETE, "<yellow>-10</yellow>");

        menu.setItem(31, MenuHolder.makeIcon(plugin, Material.GOLD_INGOT,
                "<gold><bold>💰 Giá Bán Đề Xuất</bold></gold>",
                List.of(
                        "<gray>Giá đặt: <yellow><bold>" + plugin.getVaultHook().format(safePrice) + "</bold></yellow>",
                        "<gray>Giới hạn: <white>" + plugin.getVaultHook().format(MarketManager.MIN_PRICE)
                                + " – " + plugin.getVaultHook().format(MarketManager.MAX_PRICE) + "</white>",
                        "",
                        "<dark_aqua>Giữ Shift khi bấm nút để nhân ×10 mức tăng/giảm!</dark_aqua>"
                ), true), null);

        setPriceDeltaButton(plugin, menu, 32, selectedSlot, safePrice, 10.0, Material.LIME_CONCRETE, "<green>+10</green>");
        setPriceDeltaButton(plugin, menu, 33, selectedSlot, safePrice, 100.0, Material.GREEN_CONCRETE, "<green>+100</green>");
        setPriceDeltaButton(plugin, menu, 34, selectedSlot, safePrice, 1000.0, Material.EMERALD_BLOCK, "<aqua>+1,000</aqua>");

        if (selected != null && selected.getType() != Material.AIR) {
            menu.setItem(40, MenuHolder.makeIcon(plugin, Material.EMERALD,
                    "<green><bold>✔ XÁC NHẬN ĐĂNG BÁN</bold></green>",
                    List.of(
                            "<gray>Giá bán cả gói: <yellow>" + plugin.getVaultHook().format(safePrice) + "</yellow>",
                            "<gray>Số lượng đang chọn: <white>" + selected.getAmount() + "x</white>",
                            "",
                            "<green>▸ Click để đưa lên Shop 2"
                    ), true), (p, c) -> {
                if (plugin.getMarketManager().listItemFromSlot(p, selectedSlot, safePrice)) {
                    open(plugin, p, 0);
                } else {
                    openSellPicker(plugin, p, -1, safePrice);
                }
            });
        } else {
            menu.setItem(40, MenuHolder.makeIcon(plugin, Material.BARRIER,
                    "<gray>Hãy chọn vật phẩm ở túi đồ dưới trước</gray>", List.of(), false), null);
        }

        menu.setItem(49, MenuHolder.makeIcon(plugin, Material.ARROW,
                "<yellow>◀ Quay lại Chợ Người Chơi</yellow>", List.of(), false), (p, c) -> {
            p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.7f, 1.1f);
            open(plugin, p, 0);
        });

        menu.setBottomSlotClickHandler((p, slot, clickedItem) -> {
            String block = plugin.getMarketManager().validateItemForMarket(clickedItem);
            if (block != null) {
                p.sendMessage(plugin.getMessages().parse(block));
                p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.8f, 1.0f);
                return;
            }
            p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.7f, 1.25f);
            openSellPicker(plugin, p, slot, safePrice);
        });

        player.openInventory(menu.getInventory());
    }

    private static void setPriceDeltaButton(EndlessTravelerPlugin plugin, MenuHolder menu, int slot,
                                            int selectedSlot, double currentPrice, double delta,
                                            Material mat, String title) {
        menu.setItem(slot, MenuHolder.makeIcon(plugin, mat, title,
                List.of(
                        "<gray>Click: <white>" + (delta > 0 ? "+" : "") + (long) delta + "</white>",
                        "<gray>Shift+Click: <yellow>" + (delta > 0 ? "+" : "") + (long) (delta * 10) + "</yellow>"
                ), false), (p, click) -> {
            double mul = (click == ClickType.SHIFT_LEFT || click == ClickType.SHIFT_RIGHT) ? 10.0 : 1.0;
            double next = clampPrice(currentPrice + delta * mul);
            p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.6f, delta > 0 ? 1.3f : 0.9f);
            openSellPicker(plugin, p, selectedSlot, next);
        });
    }

    private static double clampPrice(double v) {
        return Math.max(MarketManager.MIN_PRICE, Math.min(MarketManager.MAX_PRICE, Math.round(v)));
    }

    private static ItemStack buildListingIcon(EndlessTravelerPlugin plugin, MarketManager.MarketListing listing,
                                              boolean isOwner, boolean myListingsView) {
        ItemStack icon = plugin.getMarketManager().deserializeItem(listing.itemData());
        if (icon == null) {
            icon = new ItemStack(Material.PAPER, Math.max(1, Math.min(64, listing.amount())));
        }
        ItemMeta meta = icon.getItemMeta();
        if (meta != null) {
            List<Component> lore = meta.hasLore() && meta.lore() != null
                    ? new ArrayList<>(meta.lore())
                    : new ArrayList<>();
            lore.add(plugin.getMessages().parse(""));
            lore.add(plugin.getMessages().parse("<dark_gray>───────────────</dark_gray>"));
            lore.add(plugin.getMessages().parse("<gray>Người bán: <yellow>" + listing.sellerName() + "</yellow></gray>"));
            lore.add(plugin.getMessages().parse("<gray>Số lượng: <white>" + listing.amount() + "x</white> · Giá: <gold>"
                    + plugin.getVaultHook().format(listing.priceVault()) + "</gold></gray>"));
            if (isOwner) {
                lore.add(plugin.getMessages().parse(myListingsView
                        ? "<red>▸ Click để gỡ xuống & nhận lại đồ</red>"
                        : "<red>▸ Chuột phải để gỡ xuống & nhận lại đồ</red>"));
            } else {
                lore.add(plugin.getMessages().parse("<green>▸ Click để MUA NGAY</green>"));
            }
            meta.lore(lore);
            icon.setItemMeta(meta);
        }
        return icon;
    }
}
