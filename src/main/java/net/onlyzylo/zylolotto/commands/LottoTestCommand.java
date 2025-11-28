package net.onlyzylo.zylolotto.commands;

import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import net.onlyzylo.zylolotto.ZyloLotto;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Random;

public class LottoTestCommand implements CommandExecutor {
    private final ZyloLotto plugin;

    public LottoTestCommand(ZyloLotto plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (plugin.getDatabaseManager().getPlayerTicketsCount() == 0) {
            sender.sendMessage(plugin.getLanguageConfig().getString("message.no_tickets"));
            return true;
        }

        if (args.length != 1 || args[0].length() != 5 || !args[0].matches("\\d+")) {
            sender.sendMessage(plugin.getLanguageConfig().getString("message.invalid_input"));
            return true;
        }

        final String testNumbers = args[0];

        new BukkitRunnable() {
            @Override
            public void run() {
                SimpleDateFormat dateFormat = new SimpleDateFormat("dd.MM.yyyy HH:mm");
                String date = dateFormat.format(new Date());

                for (Player p : Bukkit.getOnlinePlayers()) {
                    p.sendTitle(
                        plugin.getLanguageConfig().getString("animation.test_draw_title"),
                        plugin.getLanguageConfig().getString("animation.test_draw_subtitle"),
                        10, 70, 20
                    );
                }

                // Animation für jede Zahl einzeln
                String[] display = {"§k0", "§k0", "§k0", "§k0", "§k0"};
                Random random = new Random();

                for (int i = 0; i < 5; i++) {
                    for (int spin = 0; spin < 10; spin++) {
                        for (int j = i; j < 5; j++) {
                            display[j] = "§k" + random.nextInt(10);
                        }
                        StringBuilder currentNumber = new StringBuilder();
                        for (String digit : display) {
                            currentNumber.append(digit).append(" ");
                        }
                        for (Player p : Bukkit.getOnlinePlayers()) {
                            p.spigot().sendMessage(ChatMessageType.ACTION_BAR, new TextComponent(
                                plugin.getLanguageConfig().getString("animation.test_draw_action_bar").replace("{numbers}", currentNumber.toString())
                            ));
                            p.playSound(p.getLocation(), Sound.BLOCK_NOTE_BLOCK_HAT, 1, 1);
                        }
                        try {
                            Thread.sleep(300);
                        } catch (InterruptedException e) {
                            e.printStackTrace();
                        }
                    }
                    display[i] = String.valueOf(testNumbers.charAt(i));
                    StringBuilder currentNumber = new StringBuilder();
                    for (String digit : display) {
                        currentNumber.append(digit).append(" ");
                    }
                    for (Player p : Bukkit.getOnlinePlayers()) {
                        p.spigot().sendMessage(ChatMessageType.ACTION_BAR, new TextComponent(
                            plugin.getLanguageConfig().getString("animation.test_draw_action_bar").replace("{numbers}", currentNumber.toString())
                        ));
                        p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1);
                    }
                    try {
                        Thread.sleep(500);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }

                for (Player p : Bukkit.getOnlinePlayers()) {
                    p.sendTitle(
                        plugin.getLanguageConfig().getString("animation.test_draw_result_title"),
                        "§a" + testNumbers,
                        10, 70, 20
                    );
                    p.playSound(p.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1, 1);
                }

                new BukkitRunnable() {
                    @Override
                    public void run() {
                        plugin.getDatabaseManager().performTestDraw(testNumbers);
                    }
                }.runTask(plugin);
            }
        }.runTaskAsynchronously(plugin);

        return true;
    }
}
