package net.digiex.magiccarpet.plugins;

import net.digiex.magiccarpet.Config;
import net.digiex.magiccarpet.MagicCarpet;

import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.RegisteredServiceProvider;

public final class Plugins {

    private final MagicCarpet plugin;
    private static boolean vault;
    private static boolean worldGuard;
    private static boolean nocheatplus;

    public Plugins(final MagicCarpet plugin) {
        this.plugin = plugin;
        vault = false;
        worldGuard = false;
        nocheatplus = false;
        getVault();
        getWorldGuard();
        getNoCheatPlus();
    }

    private boolean isPresent(final String name) {
        final Plugin p = plugin.getServer().getPluginManager().getPlugin(name);
        return p != null && p.isEnabled();
    }

    private void getVault() {
        if (!isPresent("Vault"))
            return;
        final RegisteredServiceProvider<net.milkbowl.vault.economy.Economy> rsp = Bukkit.getServer().getServicesManager().getRegistration(net.milkbowl.vault.economy.Economy.class);
        if (rsp == null)
            return;
        new Vault(plugin, rsp.getProvider());
        vault = true;
    }

    private void getWorldGuard() {
        worldGuard = isPresent("WorldGuard");
    }

    private void getNoCheatPlus() {
        nocheatplus = isPresent("NoCheatPlus");
    }

    public static boolean isVaultEnabled() {
        return vault && Config.getCharge();
    }

    public static boolean isWorldGuardEnabled() {
        return worldGuard;
    }

    public static boolean isNoCheatPlusEnabled() {
        return nocheatplus;
    }
}
