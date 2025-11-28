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
import net.onlyzylo.zylolotto.ZyloLotto;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.ArrayList;
import java.util.List;

public class PlayerTicketDetailGUI implements Listener {

    private final ZyloLotto plugin;
    private final FileConfiguration lang;

    public PlayerTicketDetailGUI(ZyloLotto plugin) {
        this.plugin = plugin;
        this.lang = plugin.getLanguageConfig();
    }

    public void open(Player admin, String target) {

        if (!admin.hasPermission("zylolotto.admin")) {
            admin.sendMessage("§cKeine Berechtigung!");
            return;
        }

        openPage(admin, target, 0);
    }

    public void openPage(Player admin, String target, int page) {

        String title = lang.getString("gui.player_ticket_detail")
                .replace("{player}", target)
                .replace("{page}", String.valueOf(page + 1));

        Inventory gui = Bukkit.createInventory(new AdminHolder(), 27, title);

        List<String> tickets = plugin.getDatabaseManager().getPlayerTickets(target);

        int start = page * 18;
        int end = Math.min(start + 18, tickets.size());

        // Tickets (0–17)
        for (int i = start; i < end; i++) {
            String ticket = tickets.get(i);

            ItemStack item = new ItemStack(Material.PAPER);
            ItemMeta meta = item.getItemMeta();

            meta.setDisplayName("§a§lTicket " + (i + 1));
            List<String> lore = new ArrayList<>();
            lore.add("§7Zahlen: §e" + ticket);
            lore.add("§cKlicke zum Löschen");
            meta.setLore(lore);

            item.setItemMeta(meta);

            gui.setItem(i - start, item);
        }

        // Navigation
        ItemStack prev = new ItemStack(Material.ARROW);
        ItemMeta pMeta = prev.getItemMeta();
        pMeta.setDisplayName(lang.getString("button.previous_page.title"));
        prev.setItemMeta(pMeta);
        gui.setItem(18, prev);

        ItemStack back = new ItemStack(Material.BARRIER);
        ItemMeta bMeta = back.getItemMeta();
        bMeta.setDisplayName(lang.getString("button.back.title"));
        back.setItemMeta(bMeta);
        gui.setItem(22, back);

        ItemStack next = new ItemStack(Material.ARROW);
        ItemMeta nMeta = next.getItemMeta();
        nMeta.setDisplayName(lang.getString("button.next_page.title"));
        next.setItemMeta(nMeta);
        gui.setItem(26, next);

        admin.openInventory(gui);
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {

        if (!(event.getInventory().getHolder() instanceof AdminHolder)) return;
        event.setCancelled(true);

        Player admin = (Player) event.getWhoClicked();

        if (!admin.hasPermission("zylolotto.admin")) {
            admin.closeInventory();
            return;
        }

        String title = event.getView().getTitle();

        // Extract target + page
        String target = title.replaceAll("^.*Tickets (?:von|of) (.+?) - .*", "$1");
        int page = extractPage(title);
        if (page < 0) return;

        int slot = event.getSlot();

        if (slot == 18) {
            if (page > 0) openPage(admin, target, page - 1);
            return;
        }

        if (slot == 26) {
            List<String> tickets = plugin.getDatabaseManager().getPlayerTickets(target);
            if ((page + 1) * 18 < tickets.size()) {
                openPage(admin, target, page + 1);
            }
            return;
        }

        if (slot == 22) {
            new PlayerTicketsGUI(plugin).open(admin);
            return;
        }

        // Ticket löschen
        if (slot >= 0 && slot < 18) {
            List<String> tickets = plugin.getDatabaseManager().getPlayerTickets(target);
            int index = page * 18 + slot;

            if (index < tickets.size()) {
                plugin.getDatabaseManager().deleteTicket(target, tickets.get(index));
                admin.sendMessage(lang.getString("message.ticket_deleted"));
                openPage(admin, target, page);
            }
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
