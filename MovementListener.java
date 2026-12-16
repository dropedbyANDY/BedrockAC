package com.dadobox.bedrockac.checks;

import com.dadobox.bedrockac.BedrockAC;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.util.Vector;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class MovementListener implements Listener {
    private final BedrockAC plugin;
    private final Set<UUID> teleporting = new HashSet<>();

    public MovementListener(BedrockAC plugin) { this.plugin = plugin; }

    @EventHandler
    public void onMove(PlayerMoveEvent e) {
        Player p = e.getPlayer();
        if (!plugin.isBedrock(p)) return;
        if (p.hasPermission("bedrockac.bypass")) return;
        if (!plugin.getConfig().getBoolean("movimiento.enabled", true)) return;
        if (p.getGameMode() == GameMode.CREATIVE || p.getGameMode() == GameMode.SPECTATOR) return;
        if (p.isFlying() || p.isGliding()) return;
        if (p.getVehicle() != null) return;
        Location from = e.getFrom();
        Location to = e.getTo();
        if (to == null) return;
        if (from.getWorld() != to.getWorld()) return;
        if (teleporting.contains(p.getUniqueId())) {
            teleporting.remove(p.getUniqueId());
            return;
        }
        double dx = to.getX() - from.getX();
        double dy = to.getY() - from.getY();
        double dz = to.getZ() - from.getZ();
        double distSq = dx * dx + dy * dy + dz * dz;
        if (distSq < 0.0001) return;
        boolean fase = false;
        boolean velocidad = false;
        try {
            if (to.getBlock().getType().isSolid() && !from.getBlock().getType().isSolid()) {
                Location eye = p.getEyeLocation();
                if (eye.getBlock().getType().isSolid() && to.getBlock().getType().isSolid()) {
                    fase = true;
                }
            }
            if (!fase && to.clone().add(0, 1.2, 0).getBlock().getType().isSolid() && !from.clone().add(0, 1.2, 0).getBlock().getType().isSolid()) {
                if (distSq > 0.01) fase = true;
            }
        } catch (Exception ignored) {}
        double horizontal = dx * dx + dz * dz;
        if (horizontal > 1.44 && !p.hasPotionEffect(org.bukkit.potion.PotionEffectType.SPEED)) {
            velocidad = true;
        }
        if (!fase && !velocidad) return;
        double fuerza = plugin.getConfig().getDouble("movimiento.fuerza-retroceso", 1.2);
        if (fuerza < 0.1) fuerza = 0.1;
        if (fuerza > 3.0) fuerza = 3.0;
        String accion = plugin.getConfig().getString("movimiento.accion", "TELEPORT");
        Vector dir = new Vector(dx, 0, dz);
        if (dir.lengthSquared() > 0.0001) {
            dir.normalize().multiply(fuerza);
        } else {
            Vector look = p.getLocation().getDirection().setY(0).normalize().multiply(-fuerza);
            dir = look;
        }
        Location target = from.clone().subtract(dir);
        target.setYaw(from.getYaw());
        target.setPitch(from.getPitch());
        try {
            if (target.getBlock().getType().isSolid()) {
                target = from.clone();
            }
        } catch (Exception ignored) {
            target = from.clone();
        }
        if (accion.equalsIgnoreCase("TELEPORT") || accion.equalsIgnoreCase("WARN") || accion.equalsIgnoreCase("KICK") || accion.equalsIgnoreCase("BAN")) {
            if (!plugin.isModoPrueba()) {
                teleporting.add(p.getUniqueId());
                p.setVelocity(new Vector(0, 0, 0));
                p.teleport(target);
                String msg = plugin.getConfig().getString("castigos.mensaje-retroceso", "&c[BedrockAC] Retroceso! Movimiento no permitido.");
                p.sendMessage(org.bukkit.ChatColor.translateAlternateColorCodes('&', msg));
            }
        }
        String detalle = fase ? "Fase / Atraveso pared" : "Velocidad no permitida";
        plugin.getFlagManager().handleFlag(p, "movimiento", "movimiento", detalle);
    }
}
