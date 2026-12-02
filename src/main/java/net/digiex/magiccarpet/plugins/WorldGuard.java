package net.digiex.magiccarpet.plugins;

import java.util.Set;

import org.bukkit.Location;
import org.bukkit.entity.Player;

import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldguard.LocalPlayer;
import com.sk89q.worldguard.bukkit.WorldGuardPlugin;
import com.sk89q.worldguard.protection.flags.Flags;
import com.sk89q.worldguard.protection.regions.RegionQuery;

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
public class WorldGuard {

    public static boolean canFlyHere(final Player player, final Location location) {
        try {
            final RegionQuery query = com.sk89q.worldguard.WorldGuard.getInstance().getPlatform().getRegionContainer().createQuery();
            // Querying as the player lets region members/owners and bypass permissions apply.
            final LocalPlayer localPlayer = player == null ? null : WorldGuardPlugin.inst().wrapPlayer(player);
            final Set<String> blockedCommands = query.queryValue(BukkitAdapter.adapt(location), localPlayer, Flags.BLOCKED_CMDS);
            if (blockedCommands == null)
                return true;
            for (final String blocked : blockedCommands) {
                if (blocked == null)
                    continue;
                if (blocked.contains("/mc") || blocked.contains("/magiccarpet"))
                    return false;
            }
        } catch (final Exception e) {
            return true;
        }
        return true;
    }
}
