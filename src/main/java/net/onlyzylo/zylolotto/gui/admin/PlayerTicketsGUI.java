package net.onlyzylo.zylolotto.gui.admin;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import net.onlyzylo.zylolotto.ZyloLotto;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.ArrayList;
import java.util.List;

public class PlayerTicketsGUI implements Listener {

    private final ZyloLotto plugin;
    private final FileConfiguration lang;

    public PlayerTicketsGUI(ZyloLotto plugin) {
        this.plugin = plugin;
        this.lang = plugin.getLanguageConfig();
    }

    public void open(Player player) {

        // Sicherheit: Nur Admin!
        if (!player.hasPermission("zylolotto.admin")) {
            player.sendMessage("§cDu hast keine Berechtigung dafür!");
            return;
        }

        openPage(player, 0);
    }

    public void openPage(Player player, int page) {

        String title = lang.getString("gui.player_tickets").replace("{page}", String.valueOf(page + 1));

        Inventory gui = Bukkit.createInventory(new AdminHolder(), 27, title);

        List<String> players = plugin.getDatabaseManager().getPlayersWithTickets();
        int startIndex = page * 18;
        int endIndex = Math.min(startIndex + 18, players.size());

        for (int i = startIndex; i < endIndex; i++) {
            String name = players.get(i);

            ItemStack head = new ItemStack(Material.PLAYER_HEAD);
            SkullMeta meta = (SkullMeta) head.getItemMeta();

            meta.setDisplayName("§6§l" + name);
            List<String> lore = new ArrayList<>();
            lore.add("§7Tickets: §e" + plugin.getDatabaseManager().getPlayerTicketCount(name));
            lore.add("§7Klicken zum Öffnen");
            meta.setLore(lore);
            head.setItemMeta(meta);

            gui.setItem(i - startIndex, head);
        }

        // Seitensteuerung
        ItemStack prev = new ItemStack(Material.ARROW);
        ItemMeta prevMeta = prev.getItemMeta();
        prevMeta.setDisplayName(lang.getString("button.previous_page.title"));
        prev.setItemMeta(prevMeta);
        gui.setItem(24, prev);

        ItemStack back = new ItemStack(Material.BARRIER);
        ItemMeta backMeta = back.getItemMeta();
        backMeta.setDisplayName(lang.getString("button.back.title"));
        back.setItemMeta(backMeta);
        gui.setItem(25, back);

        ItemStack next = new ItemStack(Material.ARROW);
        ItemMeta nextMeta = next.getItemMeta();
        nextMeta.setDisplayName(lang.getString("button.next_page.title"));
        next.setItemMeta(nextMeta);
        gui.setItem(26, next);

        player.openInventory(gui);
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {

        // GUI erkennen
        if (!(event.getInventory().getHolder() instanceof AdminHolder)) return;

        event.setCancelled(true);

        Player player = (Player) event.getWhoClicked();

        // Admin-Permission?
        if (!player.hasPermission("zylolotto.admin")) {
            player.closeInventory();
            return;
        }

        String title = event.getView().getTitle();
        int page = extractPage(title);
        if (page < 0) return;

        int slot = event.getSlot();

        if (slot == 24 && page > 0) {
            openPage(player, page - 1);
            return;
        }

        if (slot == 26) {
            List<String> list = plugin.getDatabaseManager().getPlayersWithTickets();
            if ((page + 1) * 18 < list.size()) openPage(player, page + 1);
            return;
        }

        if (slot == 25) {
            new AdminGUI(plugin).open(player);
            return;
        }

        // Spieler-Klick
        List<String> players = plugin.getDatabaseManager().getPlayersWithTickets();
        int index = page * 18 + slot;
        if (index < players.size()) {
            new PlayerTicketDetailGUI(plugin).open(player, players.get(index));
        }
    }

    private int extractPage(String title) {
        try {
            if (title.contains(" - Seite ")) {
                return Integer.parseInt(title.split(" - Seite ")[1]) - 1;
            }
            if (title.contains(" - Page ")) {
                return Integer.parseInt(title.split(" - Page ")[1]) - 1;
            }
        } catch (Exception ignored) {}
        return -1;
    }
}
