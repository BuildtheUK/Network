package net.bteuk.network.utils;

import org.bukkit.Material;

public class PlotUtils {
    public static Material getPlotIcon(int difficulty, boolean isOwner) {
        return switch (difficulty) {
            case 1 -> isOwner ? Material.LIME_CONCRETE : Material.LIME_CONCRETE_POWDER;
            case 2 -> isOwner ? Material.YELLOW_CONCRETE : Material.YELLOW_CONCRETE_POWDER;
            case 3 -> isOwner ? Material.RED_CONCRETE : Material.RED_CONCRETE_POWDER;
            default -> Material.BARRIER;
        };
    }
}
