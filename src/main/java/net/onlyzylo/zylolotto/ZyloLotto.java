package net.onlyzylo.zylolotto;

import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import net.onlyzylo.zylolotto.commands.LottoCommand;
import net.onlyzylo.zylolotto.commands.LottoDrawCommand;
import net.onlyzylo.zylolotto.commands.LottoTestCommand;
import net.onlyzylo.zylolotto.database.DatabaseManager;
import net.onlyzylo.zylolotto.gui.DrawHistoryGUI;
import net.onlyzylo.zylolotto.gui.MainGUI;
import net.onlyzylo.zylolotto.gui.TicketGUI;
import net.onlyzylo.zylolotto.gui.WinnersGUI;
import net.onlyzylo.zylolotto.gui.admin.AdminGUI;
import net.onlyzylo.zylolotto.gui.admin.PlayerTicketDetailGUI;
import net.onlyzylo.zylolotto.gui.admin.PlayerTicketsGUI;
import net.onlyzylo.zylolotto.utils.EconomyUtils;
import net.onlyzylo.zylolotto.utils.TicketPriceSetter;
import net.onlyzylo.zylolotto.utils.TestNumberSetter;
import net.onlyzylo.zylolotto.utils.DrawTimeSetter;
import net.onlyzylo.zylolotto.utils.JackpotSetter;
import net.onlyzylo.zylolotto.utils.JackpotAutoFillSetter;
import net.onlyzylo.zylolotto.utils.MaxTicketsSetter;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class ZyloLotto extends JavaPlugin implements Listener {
    private static ZyloLotto instance;
    private DatabaseManager databaseManager;
    private EconomyUtils economyUtils;
    private TicketPriceSetter ticketPriceSetter;
    private TestNumberSetter testNumberSetter;
    private DrawTimeSetter drawTimeSetter;
    private JackpotSetter jackpotSetter;
    private JackpotAutoFillSetter jackpotAutoFillSetter;
    private MaxTicketsSetter maxTicketsSetter;
    private double currentPot = 0;
    private BukkitTask autoDrawTask;
    private Map<String, FileConfiguration> languageFiles = new HashMap<>();

    @Override
    public void onEnable() {
        instance = this;
        this.saveDefaultConfig();
        this.loadLanguageFiles();

        this.economyUtils = new EconomyUtils(this);
        this.ticketPriceSetter = new TicketPriceSetter(this);
        this.testNumberSetter = new TestNumberSetter(this);
        this.drawTimeSetter = new DrawTimeSetter(this);
        this.jackpotSetter = new JackpotSetter(this);
        this.jackpotAutoFillSetter = new JackpotAutoFillSetter(this);
        this.maxTicketsSetter = new MaxTicketsSetter(this);

        this.databaseManager = new DatabaseManager(this);

        this.getCommand("lotto").setExecutor(new LottoCommand(this));
        this.getCommand("lottodraw").setExecutor(new LottoDrawCommand(this));
        this.getCommand("lottotest").setExecutor(new LottoTestCommand(this));

        getServer().getPluginManager().registerEvents(this, this);
        getServer().getPluginManager().registerEvents(new MainGUI(this), this);
        getServer().getPluginManager().registerEvents(new TicketGUI(this), this);
        getServer().getPluginManager().registerEvents(new DrawHistoryGUI(this), this);
        getServer().getPluginManager().registerEvents(new WinnersGUI(this), this);
        getServer().getPluginManager().registerEvents(new AdminGUI(this), this);
        getServer().getPluginManager().registerEvents(new PlayerTicketsGUI(this), this);
        getServer().getPluginManager().registerEvents(new PlayerTicketDetailGUI(this), this);

        if (getConfig().getBoolean("auto_draw_enabled", false)) {
            startAutoDraw();
        }

        getLogger().info("ZyloLottoV2 wurde aktiviert!");
    }

    @Override
    public void onDisable() {
        if (databaseManager != null) {
            databaseManager.closeConnection();
        }
        if (autoDrawTask != null) {
            autoDrawTask.cancel();
        }
        getLogger().info("ZyloLottoV2 wurde deaktiviert!");
    }

    public static ZyloLotto getInstance() {
        return instance;
    }

    public DatabaseManager getDatabaseManager() {
        return databaseManager;
    }

    public EconomyUtils getEconomyUtils() {
        return economyUtils;
    }

    public TicketPriceSetter getTicketPriceSetter() {
        return ticketPriceSetter;
    }

    public TestNumberSetter getTestNumberSetter() {
        return testNumberSetter;
    }

    public DrawTimeSetter getDrawTimeSetter() {
        return drawTimeSetter;
    }

    public JackpotSetter getJackpotSetter() {
        return jackpotSetter;
    }

    public JackpotAutoFillSetter getJackpotAutoFillSetter() {
        return jackpotAutoFillSetter;
    }

    public MaxTicketsSetter getMaxTicketsSetter() {
        return maxTicketsSetter;
    }

    public double getCurrentPot() {
        return currentPot;
    }

    public void setCurrentPot(double pot) {
        this.currentPot = pot;
        if (databaseManager != null) {
            databaseManager.saveCurrentPot();
        }
    }

    public FileConfiguration getLanguageConfig() {
        String language = getConfig().getString("language", "de_DE");
        return languageFiles.getOrDefault(language, languageFiles.get("de_DE"));
    }

    private void loadLanguageFiles() {
        File langFolder = new File(getDataFolder(), "lang");
        if (!langFolder.exists()) {
            langFolder.mkdirs();
            saveResource("lang/de_DE.yml", false);
            saveResource("lang/en_US.yml", false);
        }

        for (String lang : new String[]{"de_DE", "en_US"}) {
            File langFile = new File(langFolder, lang + ".yml");
            if (!langFile.exists()) {
                saveResource("lang/" + lang + ".yml", false);
            }
            languageFiles.put(lang, YamlConfiguration.loadConfiguration(langFile));
        }
    }

    @EventHandler
    public void onPlayerChat(AsyncPlayerChatEvent event) {
        Player player = event.getPlayer();
        String message = event.getMessage();

        if (ticketPriceSetter != null && ticketPriceSetter.getPlayer() == player) {
            try {
                double newPrice = Double.parseDouble(message);
                getConfig().set("ticket_price", newPrice);
                saveConfig();
                player.sendMessage(getLanguageConfig().getString("message.ticket_price_set").replace("{price}", String.valueOf(newPrice)));
            } catch (NumberFormatException e) {
                player.sendMessage(getLanguageConfig().getString("message.invalid_input"));
            }
            ticketPriceSetter.setPlayer(null);
            event.setCancelled(true);
        } else if (testNumberSetter != null && testNumberSetter.getPlayer() == player) {
            if (message.length() == 5 && message.matches("\\d+")) {
                // Synchron ausführen
                Bukkit.getScheduler().runTask(this, () -> {
                    Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "lottotest " + message);
                });
            } else {
                player.sendMessage(getLanguageConfig().getString("message.invalid_input"));
            }
            testNumberSetter.setPlayer(null);
            event.setCancelled(true);
        } else if (drawTimeSetter != null && drawTimeSetter.getPlayer() == player) {
            try {
                int newTime = Integer.parseInt(message);
                getConfig().set("auto_draw_interval", newTime);
                saveConfig();
                player.sendMessage(getLanguageConfig().getString("message.draw_time_set").replace("{interval}", String.valueOf(newTime)));
                if (getConfig().getBoolean("auto_draw_enabled", false)) {
                    startAutoDraw();
                }
            } catch (NumberFormatException e) {
                player.sendMessage(getLanguageConfig().getString("message.invalid_input"));
            }
            drawTimeSetter.setPlayer(null);
            event.setCancelled(true);
        } else if (jackpotSetter != null && jackpotSetter.getPlayer() == player) {
            try {
                double newJackpot = Double.parseDouble(message);
                setCurrentPot(newJackpot);
                player.sendMessage(getLanguageConfig().getString("message.jackpot_set")
                        .replace("{amount}", String.valueOf(newJackpot))
                        .replace("{current_pot}", String.valueOf(getCurrentPot())));
            } catch (NumberFormatException e) {
                player.sendMessage(getLanguageConfig().getString("message.invalid_input"));
            }
            jackpotSetter.setPlayer(null);
            event.setCancelled(true);
        } else if (jackpotAutoFillSetter != null && jackpotAutoFillSetter.getPlayer() == player) {
            try {
                double autoFillAmount = Double.parseDouble(message);
                getConfig().set("jackpot_autofill", autoFillAmount);
                saveConfig();
                player.sendMessage(getLanguageConfig().getString("message.autofill_set").replace("{amount}", String.valueOf(autoFillAmount)));
            } catch (NumberFormatException e) {
                player.sendMessage(getLanguageConfig().getString("message.invalid_input"));
            }
            jackpotAutoFillSetter.setPlayer(null);
            event.setCancelled(true);
        } else if (maxTicketsSetter != null && maxTicketsSetter.getPlayer() == player) {
            try {
                int newMax = Integer.parseInt(message);
                getConfig().set("max_tickets", newMax);
                saveConfig();
                player.sendMessage(getLanguageConfig().getString("message.max_tickets_set").replace("{value}", String.valueOf(newMax)));
            } catch (NumberFormatException e) {
                player.sendMessage(getLanguageConfig().getString("message.invalid_input"));
            }
            maxTicketsSetter.setPlayer(null);
            event.setCancelled(true);
        }
    }

    public void startAutoDraw() {
        if (autoDrawTask != null) {
            autoDrawTask.cancel();
        }
        if (getConfig().getBoolean("auto_draw_enabled", false)) {
            int interval = getConfig().getInt("auto_draw_interval", 60) * 60 * 20; // Minuten in Ticks umrechnen
            autoDrawTask = new BukkitRunnable() {
                @Override
                public void run() {
                    if (getDatabaseManager().getPlayerTicketsCount() > 0) {
                        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "lottodraw");
                    } else {
                        Bukkit.broadcastMessage(getLanguageConfig().getString("message.no_tickets"));
                    }
                }
            }.runTaskTimer(this, interval, interval);
        }
    }

    public void stopAutoDraw() {
        if (autoDrawTask != null) {
            autoDrawTask.cancel();
            autoDrawTask = null;
        }
    }
}
