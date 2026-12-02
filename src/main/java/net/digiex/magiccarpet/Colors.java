package net.digiex.magiccarpet;

import java.util.Arrays;
import java.util.Comparator;

import org.bukkit.Color;
import org.bukkit.DyeColor;
import org.bukkit.Material;

/*
 * Since Minecraft 1.13 a colour is part of the material itself (RED_WOOL,
 * LIME_STAINED_GLASS...) instead of a separate data byte. These helpers keep
 * the old "/mc red" behaviour working on top of that.
 */
public final class Colors {

    private static final String[] FAMILIES = { "_WOOL", "_STAINED_GLASS", "_TERRACOTTA", "_CONCRETE" };

    // Longest names first, so "light blue" wins over "blue".
    private static final DyeColor[] BY_LENGTH = Arrays.stream(DyeColor.values())
            .sorted(Comparator.comparingInt((final DyeColor c) -> c.name().length()).reversed())
            .toArray(DyeColor[]::new);

    private Colors() {
    }

    private static String family(final Material material) {
        if (material == null)
            return null;
        final String name = material.name();
        for (final DyeColor color : DyeColor.values())
            for (final String family : FAMILIES)
                if (name.equals(color.name() + family))
                    return family;
        return null;
    }

    public static boolean isColorable(final Material material) {
        return family(material) != null;
    }

    public static DyeColor colorOf(final Material material) {
        final String family = family(material);
        if (family == null)
            return null;
        return DyeColor.valueOf(material.name().substring(0, material.name().length() - family.length()));
    }

    public static Material recolor(final Material material, final DyeColor color) {
        final String family = family(material);
        if (family == null || color == null)
            return null;
        return Material.getMaterial(color.name() + family);
    }

    /** Finds a colour name at the start of the text, e.g. "light blue wool". */
    public static DyeColor prefix(final String text) {
        final String normalized = text.trim().toUpperCase().replace(' ', '_');
        for (final DyeColor color : BY_LENGTH)
            if (normalized.equals(color.name()) || normalized.startsWith(color.name() + "_"))
                return color;
        return null;
    }

    public static String strip(final String text, final DyeColor color) {
        return text.trim().substring(color.name().length()).trim();
    }

    public static Color fireworkColor(final Material material) {
        final DyeColor color = colorOf(material);
        return color == null ? Color.SILVER : color.getFireworkColor();
    }
}
