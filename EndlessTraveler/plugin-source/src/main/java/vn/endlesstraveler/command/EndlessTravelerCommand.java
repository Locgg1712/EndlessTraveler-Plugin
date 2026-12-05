package vn.endlesstraveler.command;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import vn.endlesstraveler.EndlessTravelerPlugin;
import vn.endlesstraveler.gui.*;
import vn.endlesstraveler.model.BossVisualSpec;
import vn.endlesstraveler.model.Chapter;
import vn.endlesstraveler.model.ElementType;
import vn.endlesstraveler.model.OriginType;
import vn.endlesstraveler.model.PlayerProfile;
import vn.endlesstraveler.util.InventoryUtil;

import java.util.*;

public class EndlessTravelerCommand implements CommandExecutor, TabCompleter {
    private final EndlessTravelerPlugin plugin;

    public EndlessTravelerCommand(EndlessTravelerPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (args.length == 0) {
            if (!(sender instanceof Player player)) {
                plugin.getMessages().send(sender, "player-only");
                return true;
            }
            MainMenuGui.open(plugin, player);
            return true;
        }

        String sub = args[0].toLowerCase(Locale.ROOT);
        if (sub.equals("admin")) {
            return handleAdmin(sender, args);
        }

        if (!(sender instanceof Player player)) {
            plugin.getMessages().send(sender, "player-only");
            return true;
        }

        switch (sub) {
            case "quests" -> ChapterListGui.open(plugin, player, "MAIN");
            case "shop" -> ShopGui.open(plugin, player, 0);
            case "market", "shop2", "cho" -> MarketGui.open(plugin, player, 0);
            case "sell", "dangban" -> {
                if (args.length < 2) {
                    MarketGui.openSellPicker(plugin, player, -1, 500.0);
                } else {
                    try {
                        double price = Double.parseDouble(args[1].replace(",", ""));
                        plugin.getMarketManager().listItemFromSlot(player, player.getInventory().getHeldItemSlot(), price);
                    } catch (NumberFormatException e) {
                        plugin.getMessages().sendRaw(player, "<red>Cú pháp: /et sell <giá Vault> (VD: /et sell 1500)");
                    }
                }
            }
            case "titles" -> AchievementGui.open(plugin, player);
            case "accessories", "acc" -> AccessoryGui.open(plugin, player);
            case "forge" -> ForgeGui.open(plugin, player);
            case "cook" -> CookingGui.open(plugin, player);
            case "cooking" -> {
                var stats = plugin.getCookingManager().getStats(player.getUniqueId());
                int need = plugin.getCookingManager().getXpForNextLevel(stats.cookingLevel);
                plugin.getMessages().sendRaw(player, "<gold>👨‍🍳 Hồ Sơ Đầu Bếp: <yellow>Cooking Level "
                        + stats.cookingLevel + "/" + plugin.getCookingManager().getMaxCookingLevel()
                        + "</yellow> <gray>(XP: " + stats.cookingXp + "/" + need
                        + " · Đã nấu: " + stats.totalCooked + " · Tuyệt Phẩm: " + stats.legendaryDishes + ")</gray>");
                CookingGui.open(plugin, player);
            }
            case "fish" -> {
                if (args.length >= 2) {
                    String fSub = args[1].toLowerCase(Locale.ROOT);
                    if (fSub.equals("stats")) {
                        var st = plugin.getFishingManager().getStats(player.getUniqueId());
                        int disc = plugin.getFishingManager().getCodex(player.getUniqueId()).size();
                        int tot = plugin.getFishingManager().getAllFish().size();
                        plugin.getMessages().sendRaw(player, String.format(Locale.US,
                                "<aqua>🐟 Thống Kê Câu Cá: <gold>%d/%d loài</gold> · <green>%d cá custom</green> · Combo cao nhất: <yellow>×%d</yellow> · Kỷ lục: <yellow>%.2f kg</yellow> · Huyền Thoại: <gold>%d</gold>",
                                disc, tot, st.totalCaught, st.bestStreak, st.largestWeight, st.legendaryCaught));
                    } else if (fSub.equals("rod")) {
                        FishCodexGui.openRodUpgrade(plugin, player);
                    } else if (fSub.equals("sell")) {
                        plugin.getFishingManager().sellAllCaughtFish(player);
                    } else if (fSub.equals("trophy")) {
                        FishTrophyGui.open(plugin, player);
                    } else {
                        FishCodexGui.open(plugin, player);
                    }
                } else {
                    FishCodexGui.open(plugin, player);
                }
            }
            case "pet" -> CompanionGui.open(plugin, player);
            case "farm" -> {
                if (!player.hasPermission("endlesstraveler.farm.use")) {
                    plugin.getMessages().sendRaw(player, "<red>Bạn không có quyền sử dụng Nông Trại.");
                    return true;
                }
                if (args.length >= 2) {
                    String fSub = args[1].toLowerCase(Locale.ROOT);
                    if (fSub.equals("level")) {
                        var fs = plugin.getFarmingManager().getStats(player.getUniqueId());
                        int need = vn.endlesstraveler.manager.FarmingManager.computeXpForNextLevel(fs.farmingLevel);
                        plugin.getMessages().sendRaw(player, "<green>🌾 Nông Nghiệp: <yellow>Farming Lv."
                                + fs.farmingLevel + "/" + plugin.getFarmingManager().getMaxLevel()
                                + "</yellow> <gray>(XP: " + fs.farmingXp + "/" + need
                                + " · Đã thu hoạch: " + fs.totalHarvested + ")</gray>");
                    } else if (fSub.equals("crops")) {
                        FarmGui.openCropBook(plugin, player);
                    } else if (fSub.equals("guide")) {
                        FarmGui.openGuide(plugin, player);
                    } else {
                        FarmGui.openOverview(plugin, player);
                    }
                } else {
                    FarmGui.openOverview(plugin, player);
                }
            }
            case "ranch" -> {
                if (!player.hasPermission("endlesstraveler.ranch.use")) {
                    plugin.getMessages().sendRaw(player, "<red>Bạn không có quyền sử dụng Chăn Nuôi.");
                    return true;
                }
                if (args.length >= 2) {
                    String rSub = args[1].toLowerCase(Locale.ROOT);
                    if (rSub.equals("level")) {
                        var fs = plugin.getFarmingManager().getStats(player.getUniqueId());
                        int need = vn.endlesstraveler.manager.RanchingManager.computeXpForNextLevel(fs.ranchingLevel);
                        plugin.getMessages().sendRaw(player, "<gold>🐄 Chăn Nuôi: <yellow>Ranching Lv."
                                + fs.ranchingLevel + "/" + plugin.getRanchingManager().getMaxLevel()
                                + "</yellow> <gray>(XP: " + fs.ranchingXp + "/" + need
                                + " · Vật nuôi: " + plugin.getRanchingManager().countOwnerAnimals(player.getUniqueId()) + ")</gray>");
                    } else if (rSub.equals("animals")) {
                        RanchGui.openAnimalBook(plugin, player);
                    } else {
                        RanchGui.openOverview(plugin, player);
                    }
                } else {
                    RanchGui.openOverview(plugin, player);
                }
            }
            case "top" -> LeaderboardGui.open(plugin, player, "BOSSES");
            case "progress", "stats", "tientrinh" -> ProgressGui.open(plugin, player, 0);
            case "backpack", "bp" -> plugin.getBackpackManager().open(player);
            case "waystone", "ws" -> {
                if (args.length >= 2 && (args[1].equalsIgnoreCase("save") || args[1].equalsIgnoreCase("luu"))) {
                    if (args.length < 3) {
                        plugin.getWaystoneManager().promptSaveWithName(player);
                    } else {
                        String customName = String.join(" ", Arrays.copyOfRange(args, 2, args.length));
                        plugin.getWaystoneManager().saveCurrentLocation(player, customName);
                    }
                } else if (args.length >= 2 && (args[1].equalsIgnoreCase("rename") || args[1].equalsIgnoreCase("doiten"))) {
                    if (args.length < 4) {
                        plugin.getMessages().sendRaw(player, "<yellow>Cú pháp: /et ws rename <số thứ tự 1-12> <tên mới> (hoặc Shift+Chuột trái trong /et ws)");
                    } else {
                        try {
                            int idx = Integer.parseInt(args[2]);
                            String newName = String.join(" ", Arrays.copyOfRange(args, 3, args.length));
                            plugin.getWaystoneManager().renameWaystoneByIndex(player, idx, newName);
                        } catch (NumberFormatException e) {
                            plugin.getMessages().sendRaw(player, "<red>Số thứ tự Waystone phải là số nguyên (1..12)!");
                        }
                    }
                } else {
                    WaystoneGui.open(plugin, player);
                }
            }
            case "ritual", "nghithuc" -> plugin.getDungeonBossManager().tryPerformRitualFromCommand(player);
            case "origin", "toc", "element", "he" -> OriginGui.openProfile(plugin, player);
            case "power", "skill" -> plugin.getOriginManager().triggerActivePower(player);
            case "rebirth", "luanhoi" -> RebirthGui.open(plugin, player);
            case "guide", "huongdan", "help" -> {
                if (args.length >= 2 && args[1].equalsIgnoreCase("give")) {
                    GuideBookGui.giveIfNotOwned(plugin, player);
                } else {
                    GuideBookGui.open(plugin, player);
                }
            }
            case "hud" -> {
                PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());
                profile.setHudEnabled(!profile.isHudEnabled());
                if (!profile.isHudEnabled()) {
                    plugin.getSpellManager().clearActionBar(player);
                } else {
                    plugin.getSpellManager().sendManaActionBar(player, profile);
                }
                plugin.getMessages().send(player, "hud-toggled",
                        Map.of("state", profile.isHudEnabled() ? "<green>BẬT</green>" : "<red>TẮT</red>"));
            }
            case "regiontitle" -> {
                PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());
                profile.setRegionTitlesEnabled(!profile.isRegionTitlesEnabled());
                plugin.getMessages().send(player, "regiontitle-toggled",
                        Map.of("state", profile.isRegionTitlesEnabled() ? "<green>BẬT</green>" : "<red>TẮT</red>"));
            }
            case "fontsize", "cochu" -> {
                PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());
                int nextScale = (profile.getTitleFontScale() + 1) % 4;
                profile.setTitleFontScale(nextScale);
                String sizeLabel = vn.endlesstraveler.config.MessageManager.formatFontScaleLabel(nextScale);
                plugin.getMessages().send(player, "fontsize-changed", Map.of("size", sizeLabel));
                plugin.getMessages().showScaledBanner(
                        player,
                        profile,
                        "<aqua>✦ Xem thử cỡ chữ thông báo</aqua> <dark_gray>·</dark_gray> " + sizeLabel,
                        false,
                        java.time.Duration.ofMillis(200), java.time.Duration.ofMillis(1600), java.time.Duration.ofMillis(350)
                );
            }
            case "handbook" -> {
                String bookId = plugin.getConfigManager().getConfig().getString("plugin.handbook-item-id", "et_handbook");
                if (plugin.getQuestManager().countMatchingItems(player, bookId) > 0) {
                    plugin.getMessages().send(player, "handbook-already-owned");
                    return true;
                }
                ItemStack book = plugin.getOraxenHook().createItem(bookId, 1);
                if (book != null) {
                    InventoryUtil.giveOrDrop(plugin, player, book);
                    plugin.getMessages().send(player, "handbook-received");
                }
            }
            default -> MainMenuGui.open(plugin, player);
        }
        return true;
    }

    private boolean handleAdmin(CommandSender sender, String[] args) {
        if (!sender.hasPermission("endlesstraveler.admin")) {
            plugin.getMessages().send(sender, "no-permission");
            return true;
        }
        if (args.length < 2) {
            plugin.getMessages().sendRaw(sender, "<yellow>/et admin <reload|give|summon|unlock|coins|worldboss|setorigin|setelement|fixend>");
            return true;
        }

        String action = args[1].toLowerCase(Locale.ROOT);
        switch (action) {
            case "reload" -> {
                plugin.reloadAllSystems();
                plugin.getMessages().send(sender, "reloaded");
            }
            case "give" -> {
                if (args.length < 4) {
                    plugin.getMessages().sendRaw(sender, "<yellow>Dùng: /et admin give <player> <itemId> [amount]");
                    return true;
                }
                Player target = Bukkit.getPlayerExact(args[2]);
                if (target == null) {
                    plugin.getMessages().sendRaw(sender, "<red>Không tìm thấy người chơi: " + args[2]);
                    return true;
                }
                int amt = args.length >= 5 ? parseInt(args[4], 1) : 1;
                ItemStack item = args[3].equalsIgnoreCase(GuideBookGui.GUIDE_BOOK_ID)
                        ? GuideBookGui.createPhysicalBook(plugin)
                        : plugin.getOraxenHook().createItem(args[3], amt);
                if (item != null && args[3].equalsIgnoreCase(GuideBookGui.GUIDE_BOOK_ID)) {
                    item.setAmount(Math.max(1, amt));
                }
                if (item == null) {
                    plugin.getMessages().sendRaw(sender, "<red>Vật phẩm không hợp lệ: " + args[3]);
                    return true;
                }
                InventoryUtil.giveOrDrop(plugin, target, item);
                plugin.getMessages().sendRaw(sender, "<green>Đã gửi " + amt + "x " + args[3] + " cho " + target.getName());
            }
            case "summon" -> {
                if (!(sender instanceof Player player)) {
                    plugin.getMessages().send(sender, "player-only");
                    return true;
                }
                if (args.length < 3) {
                    plugin.getMessages().sendRaw(sender, "<yellow>Dùng: /et admin summon <bossId>");
                    return true;
                }
                BossVisualSpec spec = plugin.getBossVisualManager().getByBossId(args[2]);
                if (spec == null) {
                    var e = plugin.getMythicMobsHook().spawnMob(args[2], player.getLocation());
                    if (e != null) {
                        plugin.getMessages().sendRaw(sender, "<green>Đã triệu hồi " + args[2]);
                    } else {
                        plugin.getMessages().sendRaw(sender, "<red>Không thể triệu hồi " + args[2]);
                    }
                    return true;
                }
                plugin.getSpellManager().trySummonBoss(player, spec, true);
            }
            case "worldboss" -> {
                Player initiator = sender instanceof Player p ? p : null;
                String bossId = args.length >= 3 ? args[2] : null;
                if (!plugin.getWorldBossManager().spawnWorldBoss(initiator, bossId)) {
                    plugin.getMessages().sendRaw(sender, "<red>Không thể triệu hồi World Boss!");
                }
            }
            case "unlock" -> {
                if (args.length < 4) {
                    plugin.getMessages().sendRaw(sender, "<yellow>Dùng: /et admin unlock <player> <chapterId>");
                    return true;
                }
                Player target = Bukkit.getPlayerExact(args[2]);
                if (target == null) {
                    plugin.getMessages().sendRaw(sender, "<red>Không tìm thấy người chơi: " + args[2]);
                    return true;
                }
                PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(target.getUniqueId(), target.getName());
                plugin.getQuestManager().unlockChapter(target, profile, args[3]);
                plugin.getMessages().sendRaw(sender, "<green>Đã mở khóa chương " + args[3] + " cho " + target.getName());
            }
            case "coins" -> {
                if (args.length < 5) {
                    plugin.getMessages().sendRaw(sender, "<yellow>Dùng: /et admin coins <player> <add|set> <amount>");
                    return true;
                }
                Player target = Bukkit.getPlayerExact(args[2]);
                if (target == null) {
                    plugin.getMessages().sendRaw(sender, "<red>Không tìm thấy người chơi: " + args[2]);
                    return true;
                }
                PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(target.getUniqueId(), target.getName());
                int amt = parseInt(args[4], 0);
                if (args[3].equalsIgnoreCase("set")) {
                    profile.setCoins(amt);
                } else {
                    profile.addCoins(amt);
                }
                plugin.getMessages().sendRaw(sender, "<green>Xu Lữ Khách của " + target.getName() + " hiện tại: " + profile.getCoins());
            }
            case "setorigin" -> {
                if (args.length < 4) {
                    plugin.getMessages().sendRaw(sender, "<yellow>Dùng: /et admin setorigin <player> <HUMAN|AVIAN|BLAZEBORN|ENDERIAN|MERLING|FELINE|ARACHNID|SHULK|PHANTOM|reset>");
                    return true;
                }
                Player target = Bukkit.getPlayerExact(args[2]);
                if (target == null) {
                    plugin.getMessages().sendRaw(sender, "<red>Không tìm thấy người chơi: " + args[2]);
                    return true;
                }
                PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(target.getUniqueId(), target.getName());
                if (args[3].equalsIgnoreCase("reset")) {
                    profile.setOriginType("");
                    plugin.getOriginManager().applyOriginStats(target, profile);
                    OriginGui.openPicker(plugin, target, false);
                    plugin.getMessages().sendRaw(sender, "<green>Đã reset Chủng Tộc cho " + target.getName());
                } else {
                    OriginType o = OriginType.fromString(args[3]);
                    if (o == null) {
                        plugin.getMessages().sendRaw(sender, "<red>Chủng tộc không hợp lệ: " + args[3]);
                        return true;
                    }
                    plugin.getOriginManager().selectOrigin(target, profile, o, false);
                    plugin.getMessages().sendRaw(sender, "<green>Đã đặt Chủng Tộc " + o.displayName() + " cho " + target.getName());
                }
            }
            case "setelement" -> {
                if (args.length < 4) {
                    plugin.getMessages().sendRaw(sender, "<yellow>Dùng: /et admin setelement <player> <FIRE|WATER|EARTH|WIND|DARKNESS|random>");
                    return true;
                }
                Player target = Bukkit.getPlayerExact(args[2]);
                if (target == null) {
                    plugin.getMessages().sendRaw(sender, "<red>Không tìm thấy người chơi: " + args[2]);
                    return true;
                }
                PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(target.getUniqueId(), target.getName());
                if (args[3].equalsIgnoreCase("random")) {
                    ElementType next = plugin.getElementManager().rerollRandom(target, profile);
                    plugin.getMessages().sendRaw(sender, "<green>Đã quay ngẫu nhiên Hệ " + next.plainName() + " cho " + target.getName());
                } else {
                    ElementType el = ElementType.fromString(args[3]);
                    if (!el.isPlayable()) {
                        plugin.getMessages().sendRaw(sender, "<red>Hệ không hợp lệ: " + args[3]);
                        return true;
                    }
                    plugin.getElementManager().setElement(target, profile, el);
                    plugin.getMessages().sendRaw(sender, "<green>Đã đặt Hệ " + el.plainName() + " cho " + target.getName());
                }
            }
            case "fixend" -> {
                boolean awaken = args.length >= 3 && args[2].equalsIgnoreCase("awaken");
                plugin.getEndDragonFixManager().forceFixEnd(sender, awaken);
            }
            case "fish" -> {
                if (args.length < 3) {
                    plugin.getMessages().sendRaw(sender, "<yellow>/et admin fish <reload | give <player> <id> [amount]>");
                    return true;
                }
                String subAct = args[2].toLowerCase(Locale.ROOT);
                if (subAct.equals("reload")) {
                    plugin.getConfigManager().reloadFishingConfigs();
                    plugin.getFishingManager().reload();
                    plugin.getMessages().sendRaw(sender, "<green>✔ Đã tải lại toàn bộ cấu hình Fishing (rarities, fish, rods, baits)!");
                } else if (subAct.equals("give")) {
                    if (args.length < 5) {
                        plugin.getMessages().sendRaw(sender, "<yellow>Dùng: /et admin fish give <player> <fishId|rodId|baitId> [amount]");
                        return true;
                    }
                    Player target = Bukkit.getPlayerExact(args[3]);
                    if (target == null) {
                        plugin.getMessages().sendRaw(sender, "<red>Không tìm thấy người chơi: " + args[3]);
                        return true;
                    }
                    int amt = args.length >= 6 ? parseInt(args[5], 1) : 1;
                    String id = args[4].toLowerCase(Locale.ROOT);
                    var fishSpec = plugin.getFishingManager().getFish(id);
                    if (fishSpec != null) {
                        var normQ = plugin.getFishingManager().getAllQualities().get("NORMAL");
                        double midW = Math.round(((fishSpec.minWeight() + fishSpec.maxWeight()) / 2.0) * 100.0) / 100.0;
                        ItemStack stack = plugin.getFishingManager().createFishItem(fishSpec, midW, normQ, false);
                        if (stack != null) {
                            stack.setAmount(Math.max(1, amt));
                            InventoryUtil.giveOrDrop(plugin, target, stack);
                            plugin.getMessages().sendRaw(sender, "<green>Đã gửi " + amt + "x " + id + " cho " + target.getName() + " <gray>(không tăng Codex)</gray>");
                        }
                    } else {
                        ItemStack stack = plugin.getOraxenHook().createItem(id, Math.max(1, amt));
                        if (stack == null) {
                            plugin.getMessages().sendRaw(sender, "<red>Vật phẩm câu cá không hợp lệ: " + id);
                            return true;
                        }
                        InventoryUtil.giveOrDrop(plugin, target, stack);
                        plugin.getMessages().sendRaw(sender, "<green>Đã gửi " + amt + "x " + id + " cho " + target.getName());
                    }
                } else {
                    plugin.getMessages().sendRaw(sender, "<yellow>/et admin fish <reload | give <player> <id> [amount]>");
                }
            }
            case "cooking" -> {
                if (args.length < 3) {
                    plugin.getMessages().sendRaw(sender, "<yellow>/et admin cooking <reload | give <player> <id> [amount]>");
                    return true;
                }
                String subAct = args[2].toLowerCase(Locale.ROOT);
                if (subAct.equals("reload")) {
                    plugin.getConfigManager().reloadCookingConfigs();
                    plugin.getCookingManager().reload();
                    plugin.getMessages().sendRaw(sender, "<green>✔ Đã tải lại toàn bộ cấu hình Cooking (ingredients, recipes, quality, buffs)!");
                } else if (subAct.equals("give")) {
                    if (args.length < 5) {
                        plugin.getMessages().sendRaw(sender, "<yellow>Dùng: /et admin cooking give <player> <itemId> [amount]");
                        return true;
                    }
                    Player target = Bukkit.getPlayerExact(args[3]);
                    if (target == null) {
                        plugin.getMessages().sendRaw(sender, "<red>Không tìm thấy người chơi: " + args[3]);
                        return true;
                    }
                    int amt = args.length >= 6 ? parseInt(args[5], 1) : 1;
                    String id = args[4].toLowerCase(Locale.ROOT);
                    ItemStack stack = plugin.getOraxenHook().createItem(id, Math.max(1, amt));
                    if (stack == null) {
                        plugin.getMessages().sendRaw(sender, "<red>Vật phẩm nấu ăn không hợp lệ: " + id);
                        return true;
                    }
                    InventoryUtil.giveOrDrop(plugin, target, stack);
                    plugin.getMessages().sendRaw(sender, "<green>Đã gửi " + amt + "x " + id + " cho " + target.getName());
                } else {
                    plugin.getMessages().sendRaw(sender, "<yellow>/et admin cooking <reload | give <player> <id> [amount]>");
                }
            }
            case "trophy" -> {
                if (args.length < 3) {
                    plugin.getMessages().sendRaw(sender, "<yellow>/et admin trophy <reload | list | remove <stand-id> | restore <stand-id>>");
                    return true;
                }
                String subAct = args[2].toLowerCase(Locale.ROOT);
                var tm = plugin.getFishTrophyManager();
                switch (subAct) {
                    case "reload" -> {
                        plugin.getConfigManager().reloadFishingConfigs();
                        tm.reload();
                        for (var st : tm.getAllStands()) tm.spawnDisplays(st);
                        plugin.getMessages().sendRaw(sender, "<green>✔ Đã tải lại cấu hình Fish Trophy Display!");
                    }
                    case "list" -> {
                        var all = tm.getAllStands();
                        plugin.getMessages().sendRaw(sender, "<gold><bold>🏆 Danh sách Giá Trưng Bày Cá (" + all.size() + "):</bold></gold>");
                        int shown = 0;
                        for (var st : all) {
                            if (shown++ >= 25) break;
                            String fishLabel = st.content != null ? st.content.fishId() + " (" + st.content.weightKg() + "kg)" : "Trống";
                            plugin.getMessages().sendRaw(sender, "<gray>• <yellow>" + st.standId + "</yellow> [" + st.type.name()
                                    + "] @ " + st.worldName + " (" + st.x + "," + st.y + "," + st.z + ") · Chủ: " + st.ownerName + " · Cá: <aqua>" + fishLabel + "</aqua>");
                        }
                    }
                    case "remove" -> {
                        if (args.length < 4) {
                            plugin.getMessages().sendRaw(sender, "<yellow>Dùng: /et admin trophy remove <stand-id>");
                            return true;
                        }
                        if (tm.adminRemoveStand(sender, args[3])) {
                            plugin.getMessages().sendRaw(sender, "<green>✔ Đã tháo giá " + args[3] + " và hoàn trả cá an toàn.");
                        } else {
                            plugin.getMessages().sendRaw(sender, "<red>Không tìm thấy stand-id: " + args[3]);
                        }
                    }
                    case "restore" -> {
                        if (args.length < 4) {
                            plugin.getMessages().sendRaw(sender, "<yellow>Dùng: /et admin trophy restore <stand-id>");
                            return true;
                        }
                        if (tm.adminRestoreStand(args[3])) {
                            plugin.getMessages().sendRaw(sender, "<green>✔ Đã khôi phục hiển thị 3D cho giá " + args[3] + "!");
                        } else {
                            plugin.getMessages().sendRaw(sender, "<red>Không tìm thấy stand-id: " + args[3]);
                        }
                    }
                    default -> plugin.getMessages().sendRaw(sender, "<yellow>/et admin trophy <reload | list | remove <stand-id> | restore <stand-id>>");
                }
            }
            case "recipe-discovery", "recipediscovery" -> {
                if (args.length < 4) {
                    plugin.getMessages().sendRaw(sender, "<yellow>/et admin recipe-discovery <status <player> | unlock <player> <recipe-id> | reset <player> <recipe-id>>");
                    return true;
                }
                String subAct = args[2].toLowerCase(Locale.ROOT);
                Player target = Bukkit.getPlayerExact(args[3]);
                UUID targetUuid = target != null ? target.getUniqueId() : Bukkit.getOfflinePlayer(args[3]).getUniqueId();
                var cm = plugin.getCookingManager();
                switch (subAct) {
                    case "status" -> {
                        Set<String> disc = cm.getDiscoveredHiddenRecipeIds(targetUuid);
                        plugin.getMessages().sendRaw(sender, "<gold><bold>📖 Công thức bí mật của " + args[3] + ":</bold></gold>");
                        for (var rule : cm.getAllHiddenRules().values()) {
                            boolean has = disc.contains(rule.recipeId());
                            plugin.getMessages().sendRaw(sender, "  " + (has ? "<green>✔ Đã mở" : "<red>🔒 Khóa")
                                    + " <yellow>" + rule.recipeId() + "</yellow> <gray>(" + rule.displayName() + ")</gray>");
                        }
                    }
                    case "unlock" -> {
                        if (args.length < 5) {
                            plugin.getMessages().sendRaw(sender, "<yellow>Dùng: /et admin recipe-discovery unlock <player> <recipe-id>");
                            return true;
                        }
                        String rid = args[4].toLowerCase(Locale.ROOT);
                        if (cm.getRecipe(rid) == null) {
                            plugin.getMessages().sendRaw(sender, "<red>Không tìm thấy recipe-id: " + rid);
                            return true;
                        }
                        cm.grantHiddenRecipeDiscovery(targetUuid, rid, "admin:" + sender.getName());
                        plugin.getMessages().sendRaw(sender, "<green>✔ Đã mở khóa công thức bí mật <yellow>" + rid + "</yellow> cho " + args[3] + ".");
                    }
                    case "reset" -> {
                        if (args.length < 5) {
                            plugin.getMessages().sendRaw(sender, "<yellow>Dùng: /et admin recipe-discovery reset <player> <recipe-id>");
                            return true;
                        }
                        String rid = args[4].toLowerCase(Locale.ROOT);
                        cm.resetHiddenRecipeDiscovery(targetUuid, rid);
                        plugin.getMessages().sendRaw(sender, "<yellow>✔ Đã đặt lại trạng thái khám phá <white>" + rid + "</white> cho " + args[3] + ".");
                    }
                    default -> plugin.getMessages().sendRaw(sender, "<yellow>/et admin recipe-discovery <status <player> | unlock <player> <recipe-id> | reset <player> <recipe-id>>");
                }
            }
            case "farm" -> {
                if (args.length < 3) {
                    plugin.getMessages().sendRaw(sender, "<yellow>/et admin farm <reload | give <player> <item-id> [amount] | remove <machine-id>>");
                    return true;
                }
                var fm = plugin.getFarmingManager();
                String subAct = args[2].toLowerCase(Locale.ROOT);
                switch (subAct) {
                    case "reload" -> {
                        plugin.getConfigManager().reloadFarmingConfigs();
                        fm.reload();
                        fm.restartTask();
                        plugin.getMessages().sendRaw(sender, "<green>✔ Đã tải lại cấu hình Farming.");
                    }
                    case "give" -> {
                        if (args.length < 5) {
                            plugin.getMessages().sendRaw(sender, "<yellow>Dùng: /et admin farm give <player> <item-id> [amount]");
                            return true;
                        }
                        Player target = Bukkit.getPlayerExact(args[3]);
                        if (target == null) {
                            plugin.getMessages().send(sender, "player-not-found");
                            return true;
                        }
                        int amt = Math.max(1, Math.min(64, args.length >= 6 ? parseInt(args[5], 1) : 1));
                        ItemStack stack = plugin.getOraxenHook().createItem(args[4].toLowerCase(Locale.ROOT), amt);
                        if (stack == null) {
                            plugin.getMessages().send(sender, "invalid-item", Map.of("item", args[4]));
                            return true;
                        }
                        InventoryUtil.giveOrDrop(plugin, target, stack);
                        plugin.getMessages().sendRaw(sender, "<green>✔ Đã trao " + amt + "x <aqua>" + plugin.getOraxenHook().friendlyName(args[4]) + "</aqua> cho " + target.getName());
                    }
                    case "remove" -> {
                        if (args.length < 4) {
                            plugin.getMessages().sendRaw(sender, "<yellow>Dùng: /et admin farm remove <machine-id>");
                            return true;
                        }
                        if (fm.adminRemoveMachine(args[3])) {
                            plugin.getMessages().sendRaw(sender, "<green>✔ Đã xóa máy nông trại " + args[3] + ".");
                        } else {
                            plugin.getMessages().sendRaw(sender, "<red>Không tìm thấy machine-id: " + args[3]);
                        }
                    }
                    default -> plugin.getMessages().sendRaw(sender, "<yellow>/et admin farm <reload | give <player> <item-id> [amount] | remove <machine-id>>");
                }
            }
            case "ranch" -> {
                if (args.length < 3) {
                    plugin.getMessages().sendRaw(sender, "<yellow>/et admin ranch <reload | give <player> <item-id> [amount] | remove <station-id>>");
                    return true;
                }
                var rm = plugin.getRanchingManager();
                String subAct = args[2].toLowerCase(Locale.ROOT);
                switch (subAct) {
                    case "reload" -> {
                        plugin.getConfigManager().reloadRanchingConfigs();
                        rm.reload();
                        rm.restartTask();
                        plugin.getMessages().sendRaw(sender, "<green>✔ Đã tải lại cấu hình Chăn Nuôi.");
                    }
                    case "give" -> {
                        if (args.length < 5) {
                            plugin.getMessages().sendRaw(sender, "<yellow>Dùng: /et admin ranch give <player> <item-id> [amount]");
                            return true;
                        }
                        Player target = Bukkit.getPlayerExact(args[3]);
                        if (target == null) {
                            plugin.getMessages().send(sender, "player-not-found");
                            return true;
                        }
                        int amt = Math.max(1, Math.min(64, args.length >= 6 ? parseInt(args[5], 1) : 1));
                        ItemStack stack = plugin.getOraxenHook().createItem(args[4].toLowerCase(Locale.ROOT), amt);
                        if (stack == null) {
                            plugin.getMessages().send(sender, "invalid-item", Map.of("item", args[4]));
                            return true;
                        }
                        InventoryUtil.giveOrDrop(plugin, target, stack);
                        plugin.getMessages().sendRaw(sender, "<green>✔ Đã trao " + amt + "x <gold>" + plugin.getOraxenHook().friendlyName(args[4]) + "</gold> cho " + target.getName());
                    }
                    case "remove" -> {
                        if (args.length < 4) {
                            plugin.getMessages().sendRaw(sender, "<yellow>Dùng: /et admin ranch remove <station-id>");
                            return true;
                        }
                        if (rm.adminRemoveStation(args[3])) {
                            plugin.getMessages().sendRaw(sender, "<green>✔ Đã xóa thiết bị chăn nuôi " + args[3] + ".");
                        } else {
                            plugin.getMessages().sendRaw(sender, "<red>Không tìm thấy station-id: " + args[3]);
                        }
                    }
                    default -> plugin.getMessages().sendRaw(sender, "<yellow>/et admin ranch <reload | give <player> <item-id> [amount] | remove <station-id>>");
                }
            }
            default -> plugin.getMessages().sendRaw(sender, "<yellow>/et admin <reload|give|summon|unlock|coins|worldboss|setorigin|setelement|fixend|fish|cooking|farm|ranch|trophy|recipe-discovery>");
        }
        return true;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String[] args) {
        if (args.length == 1) {
            List<String> list = new ArrayList<>(List.of("quests", "shop", "market", "sell", "titles",
                    "accessories", "forge", "cook", "cooking", "fish", "farm", "ranch", "pet", "top", "progress", "backpack", "waystone", "ritual",
                    "origin", "element", "power", "rebirth", "guide", "hud", "regiontitle", "fontsize", "handbook"));
            if (sender.hasPermission("endlesstraveler.admin")) list.add("admin");
            return filter(list, args[0]);
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("fish")) {
            return filter(List.of("stats", "rod", "sell", "trophy"), args[1]);
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("farm")) {
            return filter(List.of("level", "crops", "guide"), args[1]);
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("ranch")) {
            return filter(List.of("level", "animals"), args[1]);
        }
        if (args.length == 2 && (args[0].equalsIgnoreCase("sell") || args[0].equalsIgnoreCase("dangban"))) {
            return filter(List.of("100", "500", "1000", "5000", "10000"), args[1]);
        }
        if ((args[0].equalsIgnoreCase("waystone") || args[0].equalsIgnoreCase("ws"))) {
            if (args.length == 2) {
                return filter(List.of("save", "rename"), args[1]);
            }
            if (args.length == 3 && args[1].equalsIgnoreCase("rename") && sender instanceof Player p) {
                PlayerProfile prof = plugin.getDatabaseManager().getOrLoad(p.getUniqueId(), p.getName());
                int count = plugin.getWaystoneManager().getWaystones(prof).size();
                List<String> nums = new ArrayList<>();
                for (int i = 1; i <= count; i++) nums.add(String.valueOf(i));
                return filter(nums, args[2]);
            }
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("admin") && sender.hasPermission("endlesstraveler.admin")) {
            return filter(List.of("reload", "give", "summon", "worldboss", "unlock", "coins", "setorigin", "setelement", "fixend", "fish", "cooking", "farm", "ranch", "trophy", "recipe-discovery"), args[1]);
        }
        if (args.length >= 3 && args[0].equalsIgnoreCase("admin") && args[1].equalsIgnoreCase("ranch") && sender.hasPermission("endlesstraveler.admin")) {
            if (args.length == 3) return filter(List.of("reload", "give", "remove"), args[2]);
            if (args.length == 4 && args[2].equalsIgnoreCase("give")) {
                return filter(Bukkit.getOnlinePlayers().stream().map(Player::getName).toList(), args[3]);
            }
            if (args.length == 5 && args[2].equalsIgnoreCase("give")) {
                return filter(List.of("et_farm_registry", "et_feeder_wood", "et_feeder_iron", "et_animal_water_trough",
                        "et_animal_egg", "et_animal_milk", "et_animal_wool"), args[4]);
            }
        }
        if (args.length >= 3 && args[0].equalsIgnoreCase("admin") && args[1].equalsIgnoreCase("farm") && sender.hasPermission("endlesstraveler.admin")) {
            if (args.length == 3) return filter(List.of("reload", "give", "remove"), args[2]);
            if (args.length == 4 && args[2].equalsIgnoreCase("give")) {
                return filter(Bukkit.getOnlinePlayers().stream().map(Player::getName).toList(), args[3]);
            }
            if (args.length == 5 && args[2].equalsIgnoreCase("give")) {
                List<String> ids = new ArrayList<>();
                for (var c : plugin.getFarmingManager().getAllCrops().values()) {
                    ids.add(c.seedItemId());
                    ids.add(c.produceItemId());
                }
                ids.addAll(List.of("et_fertilizer_basic", "et_fertilizer_rich", "et_fertilizer_arcane",
                        "et_sprinkler_wood", "et_sprinkler_copper", "et_sprinkler_crystal", "et_sprinkler_starlight", "et_compost_bin"));
                return filter(ids, args[4]);
            }
        }
        if (args[0].equalsIgnoreCase("admin") && sender.hasPermission("endlesstraveler.admin")) {
            String sub = args[1].toLowerCase(Locale.ROOT);
            if (args.length == 3) {
                return switch (sub) {
                    case "give", "unlock", "coins", "setorigin", "setelement" -> filter(Bukkit.getOnlinePlayers().stream().map(Player::getName).toList(), args[2]);
                    case "summon", "worldboss" -> filter(new ArrayList<>(plugin.getBossVisualManager().getBossIds()), args[2]);
                    case "fixend" -> filter(List.of("awaken"), args[2]);
                    case "fish", "cooking" -> filter(List.of("reload", "give"), args[2]);
                    case "trophy" -> filter(List.of("reload", "list", "remove", "restore"), args[2]);
                    case "recipe-discovery", "recipediscovery" -> filter(List.of("status", "unlock", "reset"), args[2]);
                    default -> List.of();
                };
            }
            if (args.length == 4 && sub.equals("trophy") && (args[2].equalsIgnoreCase("remove") || args[2].equalsIgnoreCase("restore"))) {
                return filter(plugin.getFishTrophyManager().getAllStands().stream().map(s -> s.standId).toList(), args[3]);
            }
            if (args.length == 4 && (sub.equals("recipe-discovery") || sub.equals("recipediscovery"))) {
                return filter(Bukkit.getOnlinePlayers().stream().map(Player::getName).toList(), args[3]);
            }
            if (args.length == 5 && (sub.equals("recipe-discovery") || sub.equals("recipediscovery"))
                    && (args[2].equalsIgnoreCase("unlock") || args[2].equalsIgnoreCase("reset"))) {
                return filter(new ArrayList<>(plugin.getCookingManager().getAllHiddenRules().keySet()), args[4]);
            }
            if (args.length == 4 && (sub.equals("fish") || sub.equals("cooking")) && args[2].equalsIgnoreCase("give")) {
                return filter(Bukkit.getOnlinePlayers().stream().map(Player::getName).toList(), args[3]);
            }
            if (args.length == 5 && sub.equals("fish") && args[2].equalsIgnoreCase("give")) {
                List<String> ids = new ArrayList<>();
                ids.addAll(plugin.getFishingManager().getAllFish().keySet());
                ids.addAll(plugin.getFishingManager().getAllRods().keySet());
                ids.addAll(plugin.getFishingManager().getAllBaits().keySet());
                ids.add("et_fish_trophy_stand");
                ids.add("et_fish_trophy_wall");
                return filter(ids, args[4]);
            }
            if (args.length == 5 && sub.equals("cooking") && args[2].equalsIgnoreCase("give")) {
                List<String> ids = new ArrayList<>(List.of(
                        "et_station_cooking_pot", "et_station_grill", "et_station_cutting_board",
                        "et_cooking_tool_knife", "et_cooking_tool_ladle",
                        "et_ingredient_fish_fillet", "et_ingredient_chopped_veg", "et_ingredient_herb_blend",
                        "et_ingredient_sea_salt", "et_ingredient_spice_mix"
                ));
                for (var r : plugin.getCookingManager().getAllRecipes()) ids.add(r.resultItemId());
                return filter(ids, args[4]);
            }
            if (args.length == 4) {
                return switch (sub) {
                    case "give" -> filter(List.of(
                            "et_handbook", "et_guide_book", "et_boss_map", "et_coin", "et_mana_elixir", "et_upgrade_stone", "et_orb_rebirth",
                            "et_herb_vital", "et_stew_traveler", "et_honey_cake", "et_star_fish",
                            "et_twilight_carp", "et_abyss_chest", "et_dish_herb_soup", "et_dish_star_feast", "et_dish_dragon_steak",
                            "et_blade_origin", "et_blade_twilight", "et_staff_lich", "et_staff_frost",
                            "et_blade_echo", "et_spear_valkyrie", "et_greatsword_endless", "et_shield_aether",
                            "et_scythe_reaper", "et_greatsword_surtr", "et_trident_aegir", "et_hammer_mjolnir",
                            "et_dagger_shadow", "et_staff_snake", "et_gauntlet_titan", "et_staff_anubis", "et_shield_medusa",
                            "et_backpack", "et_waystone_scroll",
                            "et_spellbook_fire", "et_spellbook_frost", "et_spellbook_lightning", "et_spellbook_void", "et_spellbook_holy",
                            "et_ring_mana", "et_ring_power", "et_ring_vampiric",
                            "et_amulet_vitality", "et_amulet_wind", "et_belt_lantern",
                            "et_emblem_scholar", "et_emblem_endless", "et_emblem_chronicle",
                            "et_trophy_twilight", "et_trophy_abyss", "et_trophy_aether", "et_trophy_endless",
                            "et_key_twilight", "et_key_undergarden", "et_key_aether", "et_key_cataclysm",
                            "et_summon_guardian", "et_summon_naga", "et_summon_lich", "et_summon_snowqueen",
                            "et_summon_forgotten", "et_summon_echo", "et_summon_valkyrie",
                            "et_summon_sunspirit", "et_summon_frostfire", "et_summon_overlord",
                            "et_summon_honeyqueen", "et_summon_cellwarden", "et_summon_starlight",
                            "et_summon_frostdragon", "et_summon_firedragon",
                            "et_summon_kingslime", "et_summon_wroughtnaut", "et_summon_pumpkinlord",
                            "et_crown_twilight", "et_crown_lich", "et_crown_frost",
                            "et_mask_echo", "et_halo_valkyrie", "et_crown_overlord",
                            "et_crown_honey", "et_crown_starlight", "et_crown_slime",
                            "et_hat_demon_horns", "et_hat_witch", "et_hat_chef"
                    ), args[3]);
                    case "unlock" -> filter(plugin.getQuestManager().getAllChapters().stream().map(Chapter::id).toList(), args[3]);
                    case "coins" -> filter(List.of("add", "set"), args[3]);
                    case "setorigin" -> filter(List.of("HUMAN", "AVIAN", "BLAZEBORN", "ENDERIAN", "MERLING", "FELINE", "ARACHNID", "SHULK", "PHANTOM", "reset"), args[3]);
                    case "setelement" -> filter(List.of("FIRE", "WATER", "EARTH", "WIND", "DARKNESS", "random"), args[3]);
                    default -> List.of();
                };
            }
        }
        return List.of();
    }

    private static List<String> filter(List<String> source, String prefix) {
        String low = prefix.toLowerCase(Locale.ROOT);
        return source.stream().filter(s -> s.toLowerCase(Locale.ROOT).startsWith(low)).toList();
    }

    private static int parseInt(String s, int def) {
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException e) {
            return def;
        }
    }
}
