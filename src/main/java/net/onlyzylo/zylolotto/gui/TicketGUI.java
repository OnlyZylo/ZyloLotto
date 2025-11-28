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
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.bukkit.configuration.file.FileConfiguration;

public class TicketGUI implements Listener {
    private final ZyloLotto plugin;
    private final FileConfiguration lang;

    public TicketGUI(ZyloLotto plugin) {
        this.plugin = plugin;
        this.lang = plugin.getLanguageConfig();
    }

    public void open(Player player) {
        openPage(player, 0);
    }

    public void openPage(Player player, int page) {
        Inventory gui = Bukkit.createInventory((InventoryHolder) null, 27,
            lang.getString("gui.ticket").replace("{page}", String.valueOf(page + 1)));

        List<String> tickets = plugin.getDatabaseManager().getPlayerTickets(player.getName());
        int startIndex = page * 18;
        int endIndex = Math.min(startIndex + 18, tickets.size());

        for (int i = startIndex; i < endIndex; i++) {
            ItemStack ticket = new ItemStack(Material.PAPER);
            ItemMeta ticketMeta = ticket.getItemMeta();
            ticketMeta.setDisplayName("§a§lTicket " + (i + 1));
            List<String> ticketLore = new ArrayList<>();
            ticketLore.add("§7Numbers: §e" + tickets.get(i));
            ticketMeta.setLore(ticketLore);
            ticket.setItemMeta(ticketMeta);
            gui.setItem(i - startIndex, ticket);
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

        // Robustere Prüfung: builde Basis-Titel aus der Sprache (ohne die " - Seite {page}"-Erweiterung)
        String ticketLang = lang.getString("gui.ticket");
        String ticketBase = ticketLang != null ? ticketLang.split(" - ")[0].trim() : "";

        // Pattern: ^<ticketBase> - (Seite|Page) <number>$
        if (ticketBase.isEmpty()) return;
        Pattern pattern = Pattern.compile("^" + Pattern.quote(ticketBase) + " - (?:Seite|Page) (\\d+)$");
        Matcher matcher = pattern.matcher(title);
        if (!matcher.find()) {
            return;
        }

        event.setCancelled(true);

        Player player = (Player) event.getWhoClicked();
        int slot = event.getSlot();

        int page;
        try {
            page = Integer.parseInt(matcher.group(1)) - 1;
        } catch (NumberFormatException e) {
            return;
        }

        if (slot == 24) { // Vorherige Seite
            if (page > 0) {
                openPage(player, page - 1);
            }
        } else if (slot == 26) { // Nächste Seite
            List<String> tickets = plugin.getDatabaseManager().getPlayerTickets(player.getName());
            int endIndex = (page + 1) * 18;
            if (endIndex < tickets.size()) {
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