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

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.FishHook;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class GrappleListener implements Listener {

    private static final double MAX_SPEED = 2.65;
    private static final double MIN_UPWARD_SPEED = 0.42;
    private static final double MAX_UPWARD_SPEED = 1.15;
    private static final long REEL_COOLDOWN_MS = 180;

    private final FishrodGrapplePlugin plugin;
    private final ConcurrentHashMap<UUID, Long> lastTrigger = new ConcurrentHashMap<>();

    public GrappleListener(FishrodGrapplePlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onFish(PlayerFishEvent event) {
        PlayerFishEvent.State state = event.getState();
        if (state != PlayerFishEvent.State.REEL_IN && state != PlayerFishEvent.State.IN_GROUND) {
            return;
        }

        Player player = event.getPlayer();
        if (!player.isSneaking()) {
            return;
        }

        FishHook hook = event.getHook();
        if (hook == null || hook.isDead()) {
            return;
        }

        World world = player.getWorld();
        if (!world.equals(hook.getWorld())) {
            return;
        }

        if (!isHookAnchoredToBlock(hook)) {
            return;
        }

        long now = System.currentTimeMillis();
        Long last = lastTrigger.put(player.getUniqueId(), now);
        if (last != null && now - last < REEL_COOLDOWN_MS) {
            return;
        }

        event.setCancelled(true);
        applyGrapplePull(player, hook.getLocation());
        keepHookStableBriefly(hook);
    }

    private void applyGrapplePull(Player player, Location hookLocation) {
        Location start = player.getLocation();
        Vector pullTarget = hookLocation.toVector().clone();

        // Aim above hook point so climbing over roof edges is easier.
        pullTarget.setY(pullTarget.getY() + 1.45);

        Vector toTarget = pullTarget.subtract(start.toVector());
        double horizontalDistance = Math.hypot(toTarget.getX(), toTarget.getZ());
        if (horizontalDistance < 0.001 && Math.abs(toTarget.getY()) < 0.001) {
            return;
        }

        Vector direction = toTarget.clone().normalize();

        double speed = Math.min(MAX_SPEED, 1.12 + horizontalDistance * 0.12);
        double upwardBase = MIN_UPWARD_SPEED;

        if (toTarget.getY() > 0.0) {
            upwardBase += Math.min(0.52, toTarget.getY() * 0.20);
        }

        if (horizontalDistance > 2.0) {
            upwardBase += 0.12;
        }

        upwardBase = Math.min(MAX_UPWARD_SPEED, upwardBase);

        Vector velocity = direction.multiply(speed);
        velocity.setY(Math.max(velocity.getY(), upwardBase));

        // Preserve only a small part of current momentum so grapple pull is dominant.
        Vector existing = player.getVelocity().clone().multiply(0.18);
        player.setVelocity(existing.add(velocity));

        // Sustain pull for a few ticks to improve consistency and roof-edge climbing.
        new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (!player.isOnline() || player.isDead()) {
                    cancel();
                    return;
                }

                if (player.isOnGround() && ticks > 0) {
                    cancel();
                    return;
                }

                if (ticks >= 8) {
                    cancel();
                    return;
                }

                Vector v = player.getVelocity();
                Vector toward = pullTarget.clone().subtract(player.getLocation().toVector());
                double towardLength = toward.length();
                if (towardLength > 0.001) {
                    Vector assist = toward.multiply(1.0 / towardLength).multiply(0.09);
                    v.add(assist);
                }

                if (v.getY() < 0.24) {
                    v.setY(0.24);
                }
                player.setVelocity(v);
                ticks++;
            }
        }.runTaskTimer(plugin, 1L, 1L);
    }

    private boolean isHookAnchoredToBlock(FishHook hook) {
        if (hook.getHookedEntity() != null) {
            return false;
        }

        Location l = hook.getLocation();
        int bx = l.getBlockX();
        int by = l.getBlockY();
        int bz = l.getBlockZ();
        World w = hook.getWorld();

        if (w.getBlockAt(bx, by, bz).getType().isSolid()) {
            return true;
        }
        if (w.getBlockAt(bx, by - 1, bz).getType().isSolid()) {
            return true;
        }
        if (w.getBlockAt(bx + 1, by, bz).getType().isSolid()) {
            return true;
        }
        if (w.getBlockAt(bx - 1, by, bz).getType().isSolid()) {
            return true;
        }
        if (w.getBlockAt(bx, by, bz + 1).getType().isSolid()) {
            return true;
        }
        return w.getBlockAt(bx, by, bz - 1).getType().isSolid();
    }

    private void keepHookStableBriefly(FishHook hook) {
        Location fixed = hook.getLocation().clone();

        new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (!hook.isValid() || hook.isDead()) {
                    cancel();
                    return;
                }

                if (ticks >= 3) {
                    cancel();
                    return;
                }

                hook.teleport(fixed);
                hook.setVelocity(new Vector(0, 0, 0));
                ticks++;
            }
        }.runTaskTimer(plugin, 0L, 1L);
    }
}
