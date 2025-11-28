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
import net.onlyzylo.zylolotto.ZyloLotto;
import java.util.List;
import java.util.ArrayList;
import org.bukkit.configuration.file.FileConfiguration;

public class DrawHistoryGUI implements Listener {
    private final ZyloLotto plugin;
    private final FileConfiguration lang;

    public DrawHistoryGUI(ZyloLotto plugin) {
        this.plugin = plugin;
        this.lang = plugin.getLanguageConfig();
    }

    public void open(Player player) {
        openPage(player, 0);
    }

    public void openPage(Player player, int page) {
        Inventory gui = Bukkit.createInventory((InventoryHolder) null, 27,
            lang.getString("gui.draw_history").replace("{page}", String.valueOf(page + 1)));

        List<String> draws = plugin.getDatabaseManager().getDrawHistory();
        int startIndex = page * 18;
        int endIndex = Math.min(startIndex + 18, draws.size());

        for (int i = startIndex; i < endIndex; i++) {
            String[] drawInfo = draws.get(i).split("\\|");
            ItemStack drawItem = new ItemStack(Material.PAPER);
            ItemMeta drawMeta = drawItem.getItemMeta();
            drawMeta.setDisplayName("§e§l" + drawInfo[1]);
            List<String> drawLore = new ArrayList<>();
            drawLore.add("§7Date: §e" + drawInfo[0]);
            drawLore.add("§7Number of winners: §e" + drawInfo[2]);
            drawLore.add("§7Total payout: §e" + drawInfo[3] + "$");
            drawMeta.setLore(drawLore);
            drawItem.setItemMeta(drawMeta);
            gui.setItem(i - startIndex, drawItem);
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

        // Prüfe exakt auf die DrawHistory-GUI
        if (!title.contains("Ziehungshistorie") && !title.contains("Draw History")) {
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
            List<String> draws = plugin.getDatabaseManager().getDrawHistory();
            int endIndex = (page + 1) * 18;
            if (endIndex < draws.size()) {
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
