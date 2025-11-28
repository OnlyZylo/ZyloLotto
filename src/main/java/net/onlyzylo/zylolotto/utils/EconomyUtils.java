package net.onlyzylo.zylolotto.utils;

import net.milkbowl.vault.economy.Economy;
import org.bukkit.plugin.RegisteredServiceProvider;
import net.onlyzylo.zylolotto.ZyloLotto;

public class EconomyUtils {
    private final ZyloLotto plugin;
    private Economy economy;

    public EconomyUtils(ZyloLotto plugin) {
        this.plugin = plugin;
        if (!setupEconomy()) {
            plugin.getLogger().severe("Vault not found! Disabling economy features.");
        }
    }

    private boolean setupEconomy() {
        RegisteredServiceProvider<Economy> rsp = plugin.getServer().getServicesManager().getRegistration(Economy.class);
        if (rsp == null) {
            return false;
        }
        economy = rsp.getProvider();
        return economy != null;
    }

    public Economy getEconomy() {
        return economy;
    }
}
