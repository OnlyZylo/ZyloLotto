package net.onlyzylo.zylolotto.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import net.onlyzylo.zylolotto.ZyloLotto;
import net.onlyzylo.zylolotto.gui.MainGUI;

public class LottoCommand implements CommandExecutor {
    private final ZyloLotto plugin;

    public LottoCommand(ZyloLotto plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(plugin.getLanguageConfig().getString("message.not_enough_money"));
            return true;
        }

        Player player = (Player) sender;
        new MainGUI(plugin).open(player);
        return true;
    }
}
