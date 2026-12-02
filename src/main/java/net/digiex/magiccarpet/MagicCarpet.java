package net.digiex.magiccarpet;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.EnumSet;
import java.util.logging.Logger;

import net.digiex.magiccarpet.plugins.Plugins;

import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;

/*
 * Magic Carpet 2.4 Copyright (C) 2012-2014 Android, Celtic Minstrel, xzKinGzxBuRnzx
 *
 * This program is free software: you can redistribute it and/or modify it under
 * the terms of the GNU General Public License as published by the Free Software
 * Foundation, either version 2 of the License, or (at your option) any later
 * version.
 *
 * This program is distributed in the hope that it will be useful, but WITHOUT
 * ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS
 * FOR A PARTICULAR PURPOSE. See the GNU General Public License for more
 * details.
 *
 * You should have received a copy of the GNU General Public License along with
 * this program. If not, see <http://www.gnu.org/licenses/>.
 */
public class MagicCarpet extends JavaPlugin {

    private static final EnumSet<Material> acceptableCarpet = EnumSet.noneOf(Material.class);
    private static final EnumSet<Material> acceptableLight = EnumSet.of(Material.GLOWSTONE, Material.JACK_O_LANTERN, Material.SEA_LANTERN, Material.SHROOMLIGHT, Material.OCHRE_FROGLIGHT, Material.VERDANT_FROGLIGHT, Material.PEARLESCENT_FROGLIGHT);

    private static Logger log;
    private static Storage carpets;
    private static Magic magic = new Magic();

    // Tags are read from the running server, so this is filled in onEnable.
    private static void loadAcceptableCarpet() {
        acceptableCarpet.clear();
        acceptableCarpet.addAll(EnumSet.of(Material.STONE, Material.GRASS_BLOCK, Material.DIRT, Material.COBBLESTONE, Material.BEDROCK, Material.GOLD_ORE, Material.IRON_ORE, Material.COAL_ORE, Material.SPONGE, Material.GLASS, Material.LAPIS_ORE, Material.LAPIS_BLOCK, Material.SANDSTONE, Material.GOLD_BLOCK, Material.IRON_BLOCK, Material.SMOOTH_STONE, Material.BRICKS, Material.BOOKSHELF, Material.MOSSY_COBBLESTONE, Material.OBSIDIAN, Material.DIAMOND_ORE, Material.DIAMOND_BLOCK, Material.SNOW_BLOCK, Material.CLAY, Material.PUMPKIN, Material.NETHERRACK, Material.MYCELIUM, Material.NETHER_BRICKS, Material.END_STONE, Material.BROWN_MUSHROOM_BLOCK, Material.RED_MUSHROOM_BLOCK, Material.MELON, Material.COAL_BLOCK, Material.EMERALD_BLOCK, Material.TERRACOTTA, Material.QUARTZ_BLOCK));
        acceptableCarpet.addAll(Tag.PLANKS.getValues());
        acceptableCarpet.addAll(Tag.LOGS.getValues());
        acceptableCarpet.addAll(Tag.LEAVES.getValues());
        for (final DyeColor color : DyeColor.values())
            for (final String family : new String[] { "_WOOL", "_STAINED_GLASS", "_TERRACOTTA", "_CONCRETE" }) {
                final Material material = Material.getMaterial(color.name() + family);
                if (material != null)
                    acceptableCarpet.add(material);
            }
    }

    private void registerCommands() {
        getCommand("magiccarpet").setExecutor(new net.digiex.magiccarpet.commands.Carpet());
        getCommand("magiclight").setExecutor(new net.digiex.magiccarpet.commands.Light());
        getCommand("magiccarpetbuy").setExecutor(new net.digiex.magiccarpet.commands.Buy());
        getCommand("magicreload").setExecutor(new net.digiex.magiccarpet.commands.Reload());
        getCommand("carpetswitch").setExecutor(new net.digiex.magiccarpet.commands.Switch());
        getCommand("magictools").setExecutor(new net.digiex.magiccarpet.commands.Tool());
    }

    private void registerEvents(final Listener listener) {
        getServer().getPluginManager().registerEvents(listener, this);
    }

    private File carpetsFile() {
        return new File(getDataFolder(), "carpets.dat");
    }

    @Override
    public void onDisable() {
        if (carpets == null)
            return;
        if (Config.getSaveCarpets())
            saveCarpets();
        else
            for (final Carpet c : carpets.all()) {
                if (c == null || !c.isVisible())
                    continue;
                c.removeCarpet();
            }
        log.info("is now disabled!");
    }

    @Override
    public void onEnable() {
        log = getLogger();
        loadAcceptableCarpet();
        if (!getDataFolder().exists())
            getDataFolder().mkdirs();
        new Config(this);
        carpets = new Storage();
        new Plugins(this);
        if (Config.getSaveCarpets())
            loadCarpets();
        new Permissions();
        registerEvents(new Listeners());
        registerCommands();
        log.info("is now enabled!");
    }

    public void saveCarpets() {
        final File carpetDat = carpetsFile();
        log.info("Saving carpets...");
        if (!carpetDat.exists())
            try {
                carpetDat.createNewFile();
            } catch (final Exception e) {
                log.severe("Unable to create carpets.dat");
            }
        try {
            final FileOutputStream file = new FileOutputStream(carpetDat);
            final ObjectOutputStream out = new ObjectOutputStream(file);
            out.writeObject(carpets);
            out.close();
        } catch (final Exception e) {
            log.warning("Error writing to carpets.dat; carpets data has not been saved!");
        }
        carpets.clear();
    }

    public void loadCarpets() {
        final File carpetDat = carpetsFile();
        if (!carpetDat.exists())
            return;
        log.info("Loading carpets...");
        try {
            final FileInputStream file = new FileInputStream(carpetDat);
            final ObjectInputStream in = new ObjectInputStream(file);
            carpets = (Storage) in.readObject();
            in.close();
        } catch (final Exception e) {
            log.warning("Error loading carpets.dat; it may be corrupt and will be overwritten with new data.");
            return;
        }
        carpets.checkCarpets();
    }

    public static Storage getCarpets() {
        return carpets;
    }

    public static Logger log() {
        return log;
    }

    public static Magic getMagic() {
        return magic;
    }

    public static EnumSet<Material> getAcceptableCarpetMaterial() {
        return acceptableCarpet;
    }

    public static EnumSet<Material> getAcceptableLightMaterial() {
        return acceptableLight;
    }
}
