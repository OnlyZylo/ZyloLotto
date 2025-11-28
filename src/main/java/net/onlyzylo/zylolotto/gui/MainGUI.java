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
import net.onlyzylo.zylolotto.gui.admin.AdminGUI;
import net.onlyzylo.zylolotto.utils.LottoUtils;
import java.util.ArrayList;
import java.util.List;
import org.bukkit.configuration.file.FileConfiguration;

public class MainGUI implements Listener {
    private final ZyloLotto plugin;
    private final FileConfiguration lang;

    public MainGUI(ZyloLotto plugin) {
        this.plugin = plugin;
        this.lang = plugin.getLanguageConfig();
    }

    public void open(Player player) {
        Inventory gui = Bukkit.createInventory((InventoryHolder) null, 27, lang.getString("gui.main"));

        // Ticket kaufen (Slot 0)
        ItemStack buyTicket = new ItemStack(Material.EMERALD);
        ItemMeta buyTicketMeta = buyTicket.getItemMeta();
        buyTicketMeta.setDisplayName(lang.getString("button.buy_ticket.title"));
        List<String> buyLore = new ArrayList<>(lang.getStringList("button.buy_ticket.lore"));
        for (int i = 0; i < buyLore.size(); i++) {
            buyLore.set(i, buyLore.get(i).replace("{ticket_price}", String.valueOf(plugin.getConfig().getDouble("ticket_price"))));
        }
        boolean isAutoDrawEnabled = plugin.getConfig().getBoolean("auto_draw_enabled", false);
        String lottoStatusKey = isAutoDrawEnabled ? "button.auto_draw_toggle.title_on" : "button.auto_draw_toggle.title_off";
        String lottoStatus = lang.getString(lottoStatusKey).replace("§l", "");
        buyLore.add(lang.getString("button.buy_ticket.lotto_status").replace("{lotto_status}", lottoStatus));
        buyTicketMeta.setLore(buyLore);
        buyTicket.setItemMeta(buyTicketMeta);
        gui.setItem(0, buyTicket);

        // Meine Tickets (Slot 9)
        ItemStack myTickets = new ItemStack(Material.BOOK);
        ItemMeta myTicketsMeta = myTickets.getItemMeta();
        myTicketsMeta.setDisplayName(lang.getString("button.my_tickets.title"));
        List<String> myTicketsLore = lang.getStringList("button.my_tickets.lore");
        myTicketsMeta.setLore(myTicketsLore);
        myTickets.setItemMeta(myTicketsMeta);
        gui.setItem(9, myTickets);

        // Kontostand (Slot 18)
        ItemStack balance = new ItemStack(Material.DIAMOND);
        ItemMeta balanceMeta = balance.getItemMeta();
        balanceMeta.setDisplayName(lang.getString("button.balance.title"));
        List<String> balanceLore = lang.getStringList("button.balance.lore");
        for (int i = 0; i < balanceLore.size(); i++) {
            balanceLore.set(i, balanceLore.get(i).replace("{balance}", String.valueOf(plugin.getEconomyUtils().getEconomy().getBalance(player))));
        }
        balanceMeta.setLore(balanceLore);
        balance.setItemMeta(balanceMeta);
        gui.setItem(18, balance);

        // Letzte Gewinnzahlen (Slot 4)
        ItemStack lastWin = new ItemStack(Material.BOOKSHELF);
        ItemMeta lastWinMeta = lastWin.getItemMeta();
        lastWinMeta.setDisplayName(lang.getString("button.last_win.title"));
        List<String> lastWinLore = new ArrayList<>();
        String lastWinNumbers = plugin.getDatabaseManager().getLastWinNumbers();
        if (lastWinNumbers != null) {
            lastWinLore.add(lang.getStringList("button.last_win.lore").get(0));
        } else {
            lastWinLore.add("§7" + lang.getString("message.no_draw_yet"));
        }
        lastWinMeta.setLore(lastWinLore);
        lastWin.setItemMeta(lastWinMeta);
        gui.setItem(4, lastWin);

        // Letzte Gewinner (Slot 22)
        ItemStack lastWinners = new ItemStack(Material.PLAYER_HEAD);
        ItemMeta lastWinnersMeta = lastWinners.getItemMeta();
        lastWinnersMeta.setDisplayName(lang.getString("button.last_winners.title"));
        List<String> lastWinnersLore = lang.getStringList("button.last_winners.lore");
        lastWinnersMeta.setLore(lastWinnersLore);
        lastWinners.setItemMeta(lastWinnersMeta);
        gui.setItem(22, lastWinners);

        // Hauptgewinn (Slot 13)
        ItemStack jackpot = new ItemStack(Material.GOLD_BLOCK);
        ItemMeta jackpotMeta = jackpot.getItemMeta();
        jackpotMeta.setDisplayName(lang.getString("button.jackpot.title"));
        List<String> jackpotLore = lang.getStringList("button.jackpot.lore");
        for (int i = 0; i < jackpotLore.size(); i++) {
            jackpotLore.set(i, jackpotLore.get(i).replace("{jackpot}", String.valueOf(plugin.getCurrentPot())));
        }
        jackpotMeta.setLore(jackpotLore);
        jackpot.setItemMeta(jackpotMeta);
        gui.setItem(13, jackpot);

        // Admin Button (Slot 8, nur für Admins)
        if (player.hasPermission("zylolotto.admin")) {
            ItemStack admin = new ItemStack(Material.COMMAND_BLOCK);
            ItemMeta adminMeta = admin.getItemMeta();
            adminMeta.setDisplayName(lang.getString("button.admin.title"));
            admin.setItemMeta(adminMeta);
            gui.setItem(8, admin);
        }

        // Schließen (Slot 26)
        ItemStack close = new ItemStack(Material.BARRIER);
        ItemMeta closeMeta = close.getItemMeta();
        closeMeta.setDisplayName(lang.getString("button.close.title"));
        close.setItemMeta(closeMeta);
        gui.setItem(26, close);

        player.openInventory(gui);
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!event.getView().getTitle().equals(lang.getString("gui.main"))) {
            return;
        }

        event.setCancelled(true);
        Player player = (Player) event.getWhoClicked();
        ItemStack clickedItem = event.getCurrentItem();

        if (clickedItem == null || !clickedItem.hasItemMeta()) {
            return;
        }

        switch (event.getSlot()) {
            case 0: // Ticket kaufen
                double ticketPrice = plugin.getConfig().getDouble("ticket_price");
                int maxTickets = plugin.getConfig().getInt("max_tickets", 0);
                int current = plugin.getDatabaseManager().getPlayerTicketCount(player.getName());
                if (maxTickets > 0 && current >= maxTickets) {
                    player.sendMessage(lang.getString("message.max_tickets_reached").replace("{max}", String.valueOf(maxTickets)));
                    return;
                }
                if (plugin.getEconomyUtils().getEconomy().getBalance(player) < ticketPrice) {
                    player.sendMessage(lang.getString("message.not_enough_money"));
                    return;
                }
                plugin.getEconomyUtils().getEconomy().withdrawPlayer(player, ticketPrice);
                String numbers = LottoUtils.generateRandomNumbers();
                plugin.getDatabaseManager().addTicket(player.getName(), numbers);
                player.sendMessage(lang.getString("message.ticket_purchased")
                        .replace("{ticket_price}", String.valueOf(ticketPrice))
                        .replace("{numbers}", numbers));
                player.playSound(player.getLocation(), org.bukkit.Sound.ENTITY_PLAYER_LEVELUP, 1, 1);
                new MainGUI(plugin).open(player);
                break;

            case 9: // Meine Tickets
                new TicketGUI(plugin).open(player);
                break;

            case 4: // Letzte Gewinnzahlen (DrawHistoryGUI)
                new DrawHistoryGUI(plugin).open(player);
                break;

            case 22: // Letzte Gewinner (WinnersGUI)
                new WinnersGUI(plugin).open(player);
                break;

            case 8: // Admin Menü
                if (player.hasPermission("zylolotto.admin")) {
                    new AdminGUI(plugin).open(player);
                }
                break;

            case 26: // Schließen
                player.closeInventory();
                break;
        }
    }
}
