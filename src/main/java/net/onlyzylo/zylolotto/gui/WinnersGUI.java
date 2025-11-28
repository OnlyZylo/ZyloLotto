package net.onlyzylo.zylolotto.gui;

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
import org.bukkit.inventory.meta.SkullMeta;
import net.onlyzylo.zylolotto.ZyloLotto;
import java.util.List;
import java.util.ArrayList;
import java.util.UUID;
import org.bukkit.configuration.file.FileConfiguration;

public class WinnersGUI implements Listener {
    private final ZyloLotto plugin;
    private final FileConfiguration lang;

    public WinnersGUI(ZyloLotto plugin) {
        this.plugin = plugin;
        this.lang = plugin.getLanguageConfig();
    }

    public void open(Player player) {
        openPage(player, 0);
    }

    public void openPage(Player player, int page) {
        Inventory gui = Bukkit.createInventory((InventoryHolder) null, 27,
            lang.getString("gui.winners").replace("{page}", String.valueOf(page + 1)));

        List<String> winners = plugin.getDatabaseManager().getWinners();
        int startIndex = page * 18;
        int endIndex = Math.min(startIndex + 18, winners.size());

        for (int i = startIndex; i < endIndex; i++) {
            String[] winnerInfo = winners.get(i).split("\\|");
            ItemStack winnerHead = new ItemStack(Material.PLAYER_HEAD);
            SkullMeta winnerMeta = (SkullMeta) winnerHead.getItemMeta();
            try {
                winnerMeta.setOwningPlayer(Bukkit.getOfflinePlayer(UUID.fromString(winnerInfo[0])));
            } catch (IllegalArgumentException e) {
                continue;
            }
            winnerMeta.setDisplayName("§6§l" + Bukkit.getOfflinePlayer(UUID.fromString(winnerInfo[0])).getName());
            List<String> winnerLore = new ArrayList<>();
            winnerLore.add("§7Date: §e" + winnerInfo[1]);
            winnerLore.add("§7Winning numbers: §e" + winnerInfo[2]);
            winnerLore.add("§7Correct numbers: §e" + winnerInfo[3]);
            winnerLore.add("§7Prize: §e" + winnerInfo[4] + "$");
            winnerMeta.setLore(winnerLore);
            winnerHead.setItemMeta(winnerMeta);
            gui.setItem(i - startIndex, winnerHead);
        }

        // Vorherige Seite
        ItemStack previousPage = new ItemStack(Material.ARROW);
        ItemMeta previousPageMeta = previousPage.getItemMeta();
        previousPageMeta.setDisplayName(lang.getString("button.previous_page.title"));
        previousPage.setItemMeta(previousPageMeta);
        gui.setItem(24, previousPage);

        // Zurück
        ItemStack back = new ItemStack(Material.BARRIER);
        ItemMeta backMeta = back.getItemMeta();
        backMeta.setDisplayName(lang.getString("button.back.title"));
        back.setItemMeta(backMeta);
        gui.setItem(25, back);

        // Nächste Seite
        ItemStack nextPage = new ItemStack(Material.ARROW);
        ItemMeta nextPageMeta = nextPage.getItemMeta();
        nextPageMeta.setDisplayName(lang.getString("button.next_page.title"));
        nextPage.setItemMeta(nextPageMeta);
        gui.setItem(26, nextPage);

        player.openInventory(gui);
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        String title = event.getView().getTitle();

        // Prüfe exakt auf die Winners-GUI
        if (!title.contains("Letzte Gewinner") && !title.contains("Recent Winners")) {
            return;
        }

        event.setCancelled(true);

        Player player = (Player) event.getWhoClicked();
        int slot = event.getSlot();

        // Extrahiere Seitenzahl (DE/EN)
        int page;
        if (title.contains(" - Seite ")) {
            try {
                page = Integer.parseInt(title.substring(title.indexOf(" - Seite ") + 9)) - 1;
            } catch (NumberFormatException e) {
                return;
            }
        } else if (title.contains(" - Page ")) {
            try {
                page = Integer.parseInt(title.substring(title.indexOf(" - Page ") + 8)) - 1;
            } catch (NumberFormatException e) {
                return;
            }
        } else {
            return;
        }

        if (slot == 24) { // Vorherige Seite
            if (page > 0) {
                openPage(player, page - 1);
            }
        } else if (slot == 26) { // Nächste Seite
            List<String> winners = plugin.getDatabaseManager().getWinners();
            int endIndex = (page + 1) * 18;
            if (endIndex < winners.size()) {
                openPage(player, page + 1);
            }
        } else if (slot == 25) { // Zurück -> immer zur MainGUI
            player.closeInventory();
            Bukkit.getScheduler().scheduleSyncDelayedTask(plugin, () -> {
                new MainGUI(plugin).open(player);
            }, 1L);
        }
    }
}
