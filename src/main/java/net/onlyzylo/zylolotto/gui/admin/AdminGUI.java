package net.onlyzylo.zylolotto.gui.admin;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import net.onlyzylo.zylolotto.ZyloLotto;
import net.onlyzylo.zylolotto.gui.MainGUI;
import java.util.ArrayList;
import java.util.List;
import org.bukkit.configuration.file.FileConfiguration;

public class AdminGUI implements Listener {
    private final ZyloLotto plugin;
    private final FileConfiguration lang;

    public AdminGUI(ZyloLotto plugin) {
        this.plugin = plugin;
        this.lang = plugin.getLanguageConfig();
    }

    public void open(Player player) {
        Inventory gui = Bukkit.createInventory((InventoryHolder) null, 36, lang.getString("gui.admin"));

        // Lottotest (Spalte 1, Reihe 1)
        ItemStack lottoTest = new ItemStack(Material.GLOWSTONE_DUST);
        ItemMeta lottoTestMeta = lottoTest.getItemMeta();
        lottoTestMeta.setDisplayName(lang.getString("button.lotto_test.title"));
        lottoTest.setItemMeta(lottoTestMeta);
        gui.setItem(0, lottoTest);

        // Lottodraw (Spalte 1, Reihe 2)
        ItemStack lottoDraw = new ItemStack(Material.REDSTONE);
        ItemMeta lottoDrawMeta = lottoDraw.getItemMeta();
        lottoDrawMeta.setDisplayName(lang.getString("button.lotto_draw.title"));
        lottoDraw.setItemMeta(lottoDrawMeta);
        gui.setItem(9, lottoDraw);

        // Auto Lottodraw an/aus (Spalte 1, Reihe 3)
        boolean autoDrawEnabled = plugin.getConfig().getBoolean("auto_draw_enabled", false);
        ItemStack autoDrawToggle = new ItemStack(autoDrawEnabled ? Material.LIME_WOOL : Material.RED_WOOL);
        ItemMeta autoDrawToggleMeta = autoDrawToggle.getItemMeta();
        autoDrawToggleMeta.setDisplayName(autoDrawEnabled ? lang.getString("button.auto_draw_toggle.title_on") : lang.getString("button.auto_draw_toggle.title_off"));
        autoDrawToggle.setItemMeta(autoDrawToggleMeta);
        gui.setItem(18, autoDrawToggle);

        // Auto Lottodraw Zeit (Spalte 1, Reihe 4)
        ItemStack autoDrawTime = new ItemStack(Material.CLOCK);
        ItemMeta autoDrawTimeMeta = autoDrawTime.getItemMeta();
        autoDrawTimeMeta.setDisplayName(lang.getString("button.auto_draw_time.title"));
        List<String> autoDrawTimeLore = lang.getStringList("button.auto_draw_time.lore");
        for (int i = 0; i < autoDrawTimeLore.size(); i++) {
            autoDrawTimeLore.set(i, autoDrawTimeLore.get(i).replace("{interval}", String.valueOf(plugin.getConfig().getInt("auto_draw_interval"))));
        }
        autoDrawTimeMeta.setLore(autoDrawTimeLore);
        autoDrawTime.setItemMeta(autoDrawTimeMeta);
        gui.setItem(27, autoDrawTime);

        // Spieler Tickets (Spalte 3, Reihe 1)
        ItemStack playerTickets = new ItemStack(Material.PLAYER_HEAD);
        ItemMeta playerTicketsMeta = playerTickets.getItemMeta();
        playerTicketsMeta.setDisplayName(lang.getString("button.player_tickets.title"));
        List<String> playerTicketsLore = lang.getStringList("button.player_tickets.lore");
        playerTicketsMeta.setLore(playerTicketsLore);
        playerTickets.setItemMeta(playerTicketsMeta);
        gui.setItem(2, playerTickets);

        // Alle Spieler Tickets löschen (Spalte 3, Reihe 2)
        ItemStack deleteAllTickets = new ItemStack(Material.LAVA_BUCKET);
        ItemMeta deleteAllTicketsMeta = deleteAllTickets.getItemMeta();
        deleteAllTicketsMeta.setDisplayName(lang.getString("button.delete_all_tickets.title"));
        deleteAllTickets.setItemMeta(deleteAllTicketsMeta);
        gui.setItem(11, deleteAllTickets);

        // Lotto Gewinnzahlen löschen (Spalte 3, Reihe 3)
        ItemStack deleteWinNumbers = new ItemStack(Material.WATER_BUCKET);
        ItemMeta deleteWinNumbersMeta = deleteWinNumbers.getItemMeta();
        deleteWinNumbersMeta.setDisplayName(lang.getString("button.delete_win_numbers.title"));
        deleteWinNumbers.setItemMeta(deleteWinNumbersMeta);
        gui.setItem(20, deleteWinNumbers);

        // Lotto letzte Gewinner löschen (Spalte 3, Reihe 4)
        ItemStack deleteWinners = new ItemStack(Material.BUCKET);
        ItemMeta deleteWinnersMeta = deleteWinners.getItemMeta();
        deleteWinnersMeta.setDisplayName(lang.getString("button.delete_winners.title"));
        deleteWinners.setItemMeta(deleteWinnersMeta);
        gui.setItem(29, deleteWinners);

        // Jackpot ändern (Spalte 5, Reihe 1)
        ItemStack setJackpot = new ItemStack(Material.GOLD_BLOCK);
        ItemMeta setJackpotMeta = setJackpot.getItemMeta();
        setJackpotMeta.setDisplayName(lang.getString("button.set_jackpot.title"));
        List<String> setJackpotLore = lang.getStringList("button.set_jackpot.lore");
        for (int i = 0; i < setJackpotLore.size(); i++) {
            setJackpotLore.set(i, setJackpotLore.get(i).replace("{current_pot}", String.valueOf(plugin.getCurrentPot())));
        }
        setJackpotMeta.setLore(setJackpotLore);
        setJackpot.setItemMeta(setJackpotMeta);
        gui.setItem(4, setJackpot);

        // Ticketpreis setzen (Spalte 5, Reihe 2)
        ItemStack setTicketPrice = new ItemStack(Material.GOLD_INGOT);
        ItemMeta setTicketPriceMeta = setTicketPrice.getItemMeta();
        setTicketPriceMeta.setDisplayName(lang.getString("button.set_ticket_price.title"));
        List<String> setTicketPriceLore = lang.getStringList("button.set_ticket_price.lore");
        for (int i = 0; i < setTicketPriceLore.size(); i++) {
            setTicketPriceLore.set(i, setTicketPriceLore.get(i).replace("{ticket_price}", String.valueOf(plugin.getConfig().getDouble("ticket_price"))));
        }
        setTicketPriceMeta.setLore(setTicketPriceLore);
        setTicketPrice.setItemMeta(setTicketPriceMeta);
        gui.setItem(13, setTicketPrice);

        // Max Tickets setzen (Slot 14)
        ItemStack setMaxTickets = new ItemStack(Material.PAPER);
        ItemMeta setMaxTicketsMeta = setMaxTickets.getItemMeta();
        setMaxTicketsMeta.setDisplayName(lang.getString("button.set_max_tickets.title"));
        List<String> setMaxTicketsLore = lang.getStringList("button.set_max_tickets.lore");
        for (int i = 0; i < setMaxTicketsLore.size(); i++) {
            setMaxTicketsLore.set(i, setMaxTicketsLore.get(i).replace("{current_limit}", String.valueOf(plugin.getConfig().getInt("max_tickets", 0))));
        }
        setMaxTicketsMeta.setLore(setMaxTicketsLore);
        setMaxTickets.setItemMeta(setMaxTicketsMeta);
        gui.setItem(14, setMaxTickets);

        // Jackpot Autofill (Spalte 5, Reihe 3)
        ItemStack setJackpotAutoFill = new ItemStack(Material.GOLD_NUGGET);
        ItemMeta setJackpotAutoFillMeta = setJackpotAutoFill.getItemMeta();
        setJackpotAutoFillMeta.setDisplayName(lang.getString("button.set_jackpot_autofill.title"));
        List<String> setJackpotAutoFillLore = lang.getStringList("button.set_jackpot_autofill.lore");
        for (int i = 0; i < setJackpotAutoFillLore.size(); i++) {
            setJackpotAutoFillLore.set(i, setJackpotAutoFillLore.get(i).replace("{autofill}", String.valueOf(plugin.getConfig().getDouble("jackpot_autofill", 0))));
        }
        setJackpotAutoFillMeta.setLore(setJackpotAutoFillLore);
        setJackpotAutoFill.setItemMeta(setJackpotAutoFillMeta);
        gui.setItem(22, setJackpotAutoFill);

        // Rollback an/aus (Spalte 5, Reihe 4)
        boolean rollbackEnabled = plugin.getConfig().getBoolean("rollback_enabled", true);
        ItemStack rollbackToggle = new ItemStack(rollbackEnabled ? Material.LIME_WOOL : Material.RED_WOOL);
        ItemMeta rollbackToggleMeta = rollbackToggle.getItemMeta();
        rollbackToggleMeta.setDisplayName(rollbackEnabled ? lang.getString("button.rollback_toggle.title_on") : lang.getString("button.rollback_toggle.title_off"));
        rollbackToggle.setItemMeta(rollbackToggleMeta);
        gui.setItem(31, rollbackToggle);

        // Zurück (Spalte 9, Reihe 6)
        ItemStack back = new ItemStack(Material.BARRIER);
        ItemMeta backMeta = back.getItemMeta();
        backMeta.setDisplayName(lang.getString("button.back.title"));
        back.setItemMeta(backMeta);
        gui.setItem(35, back);

        player.openInventory(gui);
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!event.getView().getTitle().equals(lang.getString("gui.admin"))) {
            return;
        }

        event.setCancelled(true);

        Player player = (Player) event.getWhoClicked();
        int slot = event.getSlot();

        switch (slot) {
            case 0: // Lottotest
                player.closeInventory();
                player.sendMessage(lang.getString("message.test_draw_prompt"));
                plugin.getTestNumberSetter().setPlayer(player);
                Bukkit.getScheduler().runTaskLater(plugin, () -> {
                    if (plugin.getTestNumberSetter().getPlayer() == player) {
                        plugin.getTestNumberSetter().setPlayer(null);
                    }
                }, 200);
                break;
            case 9: // Lottodraw
                if (plugin.getDatabaseManager().getPlayerTicketsCount() == 0) {
                    player.sendMessage(lang.getString("message.no_tickets"));
                    return;
                }
                Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "lottodraw");
                break;
            case 18: // Auto Lottodraw an/aus
                boolean autoDrawEnabled = plugin.getConfig().getBoolean("auto_draw_enabled", false);
                plugin.getConfig().set("auto_draw_enabled", !autoDrawEnabled);
                plugin.saveConfig();
                if (!autoDrawEnabled) {
                    plugin.startAutoDraw();
                } else {
                    plugin.stopAutoDraw();
                }
                player.sendMessage(!autoDrawEnabled ? lang.getString("message.auto_draw_enabled") : lang.getString("message.auto_draw_disabled"));
                new AdminGUI(plugin).open(player);
                break;
            case 27: // Auto Lottodraw Zeit
                player.closeInventory();
                player.sendMessage(lang.getString("message.draw_prompt"));
                plugin.getDrawTimeSetter().setPlayer(player);
                Bukkit.getScheduler().runTaskLater(plugin, () -> {
                    if (plugin.getDrawTimeSetter().getPlayer() == player) {
                        plugin.getDrawTimeSetter().setPlayer(null);
                    }
                }, 200);
                break;
            case 2: // Spieler Tickets
                new PlayerTicketsGUI(plugin).open(player);
                break;
            case 11: // Alle Spieler Tickets löschen
                plugin.getDatabaseManager().deleteAllTickets();
                player.sendMessage(lang.getString("message.all_tickets_deleted"));
                break;
            case 20: // Lotto Gewinnzahlen löschen
                plugin.getDatabaseManager().deleteWinNumbers();
                player.sendMessage(lang.getString("message.win_numbers_deleted"));
                break;
            case 29: // Lotto letzte Gewinner löschen
                plugin.getDatabaseManager().deleteWinners();
                player.sendMessage(lang.getString("message.winners_deleted"));
                break;
            case 4: // Jackpot ändern
                player.closeInventory();
                player.sendMessage(lang.getString("message.jackpot_prompt"));
                plugin.getJackpotSetter().setPlayer(player);
                Bukkit.getScheduler().runTaskLater(plugin, () -> {
                    if (plugin.getJackpotSetter().getPlayer() == player) {
                        plugin.getJackpotSetter().setPlayer(null);
                    }
                }, 200);
                break;
            case 13: // Ticketpreis setzen
                player.closeInventory();
                player.sendMessage(lang.getString("message.ticket_price_prompt"));
                plugin.getTicketPriceSetter().setPlayer(player);
                Bukkit.getScheduler().runTaskLater(plugin, () -> {
                    if (plugin.getTicketPriceSetter().getPlayer() == player) {
                        plugin.getTicketPriceSetter().setPlayer(null);
                    }
                }, 200);
                break;
            case 14: // Max Tickets setzen
                player.closeInventory();
                player.sendMessage(lang.getString("message.max_tickets_prompt"));
                plugin.getMaxTicketsSetter().setPlayer(player);
                Bukkit.getScheduler().runTaskLater(plugin, () -> {
                    if (plugin.getMaxTicketsSetter().getPlayer() == player) {
                        plugin.getMaxTicketsSetter().setPlayer(null);
                    }
                }, 200);
                break;
            case 22: // Jackpot Autofill
                player.closeInventory();
                player.sendMessage(lang.getString("message.autofill_prompt"));
                player.sendMessage("§7(§e0§7 = Kein Autofill)");
                plugin.getJackpotAutoFillSetter().setPlayer(player);
                Bukkit.getScheduler().runTaskLater(plugin, () -> {
                    if (plugin.getJackpotAutoFillSetter().getPlayer() == player) {
                        plugin.getJackpotAutoFillSetter().setPlayer(null);
                    }
                }, 200);
                break;
            case 31: // Rollback an/aus
                boolean rollbackEnabled = plugin.getConfig().getBoolean("rollback_enabled", true);
                plugin.getConfig().set("rollback_enabled", !rollbackEnabled);
                plugin.saveConfig();
                player.sendMessage(!rollbackEnabled ? lang.getString("message.rollback_enabled") : lang.getString("message.rollback_disabled"));
                new AdminGUI(plugin).open(player);
                break;
            case 35: // Zurück
                new MainGUI(plugin).open(player);
                break;
        }
    }
}
