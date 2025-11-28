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
import net.onlyzylo.zylolotto.utils.LottoUtils;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Random;

public class LottoDrawCommand implements CommandExecutor {
    private final ZyloLotto plugin;

    public LottoDrawCommand(ZyloLotto plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (plugin.getDatabaseManager().getPlayerTicketsCount() == 0) {
            sender.sendMessage(plugin.getLanguageConfig().getString("message.no_tickets"));
            return true;
        }

        new BukkitRunnable() {
            @Override
            public void run() {
                String winningNumbers = LottoUtils.generateRandomNumbers();
                SimpleDateFormat dateFormat = new SimpleDateFormat("dd.MM.yyyy HH:mm");
                String date = dateFormat.format(new Date());

                for (Player p : Bukkit.getOnlinePlayers()) {
                    p.sendTitle(
                        plugin.getLanguageConfig().getString("animation.draw_title"),
                        plugin.getLanguageConfig().getString("animation.draw_subtitle"),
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
                                plugin.getLanguageConfig().getString("animation.draw_action_bar").replace("{numbers}", currentNumber.toString())
                            ));
                            p.playSound(p.getLocation(), Sound.BLOCK_NOTE_BLOCK_HAT, 1, 1);
                        }
                        try {
                            Thread.sleep(300);
                        } catch (InterruptedException e) {
                            e.printStackTrace();
                        }
                    }
                    display[i] = String.valueOf(winningNumbers.charAt(i));
                    StringBuilder currentNumber = new StringBuilder();
                    for (String digit : display) {
                        currentNumber.append(digit).append(" ");
                    }
                    for (Player p : Bukkit.getOnlinePlayers()) {
                        p.spigot().sendMessage(ChatMessageType.ACTION_BAR, new TextComponent(
                            plugin.getLanguageConfig().getString("animation.draw_action_bar").replace("{numbers}", currentNumber.toString())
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
                        plugin.getLanguageConfig().getString("animation.draw_result_title"),
                        "§a" + winningNumbers,
                        10, 70, 20
                    );
                    p.playSound(p.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1, 1);
                }

                new BukkitRunnable() {
                    @Override
                    public void run() {
                        plugin.getDatabaseManager().performDraw(winningNumbers);
                    }
                }.runTask(plugin);
            }
        }.runTaskAsynchronously(plugin);

        return true;
    }
}
