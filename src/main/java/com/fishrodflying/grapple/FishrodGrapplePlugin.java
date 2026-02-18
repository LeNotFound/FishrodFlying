/*
 * Fishrod Flying - A sneak reel-in grappling hook for fishing rods.
 * Copyright (C) 2026 LeNotFound
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as
 * published by the Free Software Foundation, either version 3 of the
 * License, or (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */
package com.fishrodflying.grapple;

import org.bukkit.plugin.java.JavaPlugin;

public final class FishrodGrapplePlugin extends JavaPlugin {

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(new GrappleListener(this), this);
        getLogger().info("FishrodFlying enabled.");
    }

    @Override
    public void onDisable() {
        getLogger().info("FishrodFlying disabled.");
    }
}
