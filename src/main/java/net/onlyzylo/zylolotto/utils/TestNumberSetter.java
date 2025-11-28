package net.onlyzylo.zylolotto.utils;

import org.bukkit.entity.Player;
import net.onlyzylo.zylolotto.ZyloLotto;

public class TestNumberSetter {
    private final ZyloLotto plugin;
    private Player player;

    public TestNumberSetter(ZyloLotto plugin) {
        this.plugin = plugin;
    }

    public Player getPlayer() {
        return player;
    }

    public void setPlayer(Player player) {
        this.player = player;
    }
}
