package net.digiex.magiccarpet;

import org.bukkit.Bukkit;
import org.bukkit.FireworkEffect;
import org.bukkit.Location;
import org.bukkit.entity.Firework;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.metadata.FixedMetadataValue;

/**
 * Instantly explodes a FireworkEffect at a given location.
 *
 * Originally based on FireworkEffectPlayer by codename_B, which used
 * reflection into server internals. The Bukkit API now offers
 * {@link Firework#detonate()}, so no reflection is needed.
 */
public class Magic {

    /** Metadata key used to recognise our fireworks so they deal no damage. */
    public static final String METADATA = "MagicCarpetFirework";

    public void playFirework(final Location loc, final FireworkEffect fe) {
        final MagicCarpet plugin = (MagicCarpet) Bukkit.getPluginManager().getPlugin("MagicCarpet");
        final Firework fw = loc.getWorld().spawn(loc, Firework.class, firework -> {
            final FireworkMeta data = firework.getFireworkMeta();
            data.clearEffects();
            data.setPower(1);
            data.addEffect(fe);
            firework.setFireworkMeta(data);
            firework.setMetadata(METADATA, new FixedMetadataValue(plugin, true));
        });
        fw.detonate();
    }
}
