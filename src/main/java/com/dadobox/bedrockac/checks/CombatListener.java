package com.dadobox.bedrockac.checks;

import com.dadobox.bedrockac.BedrockAC;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.util.Vector;
import java.util.*;

public class CombatListener implements Listener {
    private final BedrockAC plugin;
    private final Map<UUID, List<Long>> cpsMap = new HashMap<>();
    private final Map<UUID, Float> lastYaw = new HashMap<>();
    private final Map<UUID, Float> lastPitch = new HashMap<>();
    private final Map<UUID, UUID> lastTarget = new HashMap<>();
    private final Map<UUID, Long> lastHitTime = new HashMap<>();

    public CombatListener(BedrockAC plugin) { this.plugin = plugin; }

    @EventHandler
    public void onHit(EntityDamageByEntityEvent e) {
        if (!(e.getDamager() instanceof Player)) return;
        Player atacante = (Player) e.getDamager();
        if (!plugin.isBedrock(atacante)) return;
        if (atacante.hasPermission("bedrockac.bypass")) return;
        if (!(e.getEntity() instanceof LivingEntity)) return;
        LivingEntity victima = (LivingEntity) e.getEntity();
        Location eye = atacante.getEyeLocation();
        Location centroVictima = victima.getLocation().clone().add(0, victima.getHeight() / 2.0, 0);
        double distancia = eye.distance(centroVictima);

        if (plugin.getConfig().getBoolean("combate.reach.enabled", true)) {
            double maxReach = plugin.getConfig().getDouble("combate.reach.max-reach", 4.5);
            if (distancia > maxReach) {
                String accion = plugin.getConfig().getString("combate.reach.accion", "CANCELAR_GOLPE");
                if (!plugin.isModoPrueba() && accion.equalsIgnoreCase("CANCELAR_GOLPE")) {
                    e.setCancelled(true);
                    atacante.sendMessage(org.bukkit.ChatColor.translateAlternateColorCodes('&', plugin.getConfig().getString("castigos.mensaje-golpe-cancelado", "&c[BedrockAC] Golpe cancelado: a traves de pared / reach.")));
                }
                plugin.getFlagManager().handleFlag(atacante, "reach", "combate.reach", "Reach " + String.format("%.1f", distancia) + " bloques (max " + maxReach + ")");
                if (distancia > 6.0) return;
            }
        }

        if (plugin.getConfig().getBoolean("combate.wallhit.enabled", true)) {
            boolean wall = isWallHit(atacante, eye, centroVictima, distancia);
            if (wall) {
                String accion = plugin.getConfig().getString("combate.wallhit.accion", "CANCELAR_GOLPE");
                if (!plugin.isModoPrueba() && accion.equalsIgnoreCase("CANCELAR_GOLPE")) {
                    e.setCancelled(true);
                    atacante.sendMessage(org.bukkit.ChatColor.translateAlternateColorCodes('&', plugin.getConfig().getString("castigos.mensaje-golpe-cancelado", "&c[BedrockAC] Golpe cancelado: a traves de pared / reach.")));
                }
                plugin.getFlagManager().handleFlag(atacante, "wallhit", "combate.wallhit", "Pego a traves de pared");
            }
        }

        if (plugin.getConfig().getBoolean("combate.hitbox.enabled", true)) {
            Vector aVictima = victima.getLocation().toVector().subtract(atacante.getLocation().toVector()).normalize();
            Vector mirada = atacante.getLocation().getDirection().normalize();
            double dot = mirada.dot(aVictima);
            double expansion = plugin.getConfig().getDouble("combate.hitbox.expansion-maxima", 0.35);
            if (dot < -0.1) {
                if (!e.isCancelled()) {
                    plugin.getFlagManager().handleFlag(atacante, "hitbox", "combate.hitbox", "Pego sin mirar (detras)");
                }
            }
            try {
                double distBorde = eye.toVector().distance(victima.getBoundingBox().getCenter()) - 0.5;
                if (distBorde > plugin.getConfig().getDouble("combate.reach.max-reach", 4.5) + expansion) {
                }
            } catch (Exception ignored) {}
        }

        if (plugin.getConfig().getBoolean("combate.killaura.enabled", true)) {
            long ahora = System.currentTimeMillis();
            int maxCps = plugin.getConfig().getInt("combate.killaura.max-cps", 16);
            double maxGiro = plugin.getConfig().getDouble("combate.killaura.max-giro", 120.0);
            boolean multi = plugin.getConfig().getBoolean("combate.killaura.multi-target", true);
            List<Long> lista = cpsMap.computeIfAbsent(atacante.getUniqueId(), k -> new ArrayList<>());
            lista.add(ahora);
            lista.removeIf(t -> ahora - t > 1000);
            boolean cpsFlag = lista.size() > maxCps;
            boolean giroFlag = false;
            Float ly = lastYaw.get(atacante.getUniqueId());
            Float lp = lastPitch.get(atacante.getUniqueId());
            if (ly != null && lp != null) {
                float dyaw = Math.abs(atacante.getLocation().getYaw() - ly);
                if (dyaw > 180) dyaw = 360 - dyaw;
                float dpitch = Math.abs(atacante.getLocation().getPitch() - lp);
                double giroTotal = Math.sqrt(dyaw * dyaw + dpitch * dpitch);
                Long last = lastHitTime.get(atacante.getUniqueId());
                if (last != null && ahora - last < 120 && giroTotal > maxGiro) {
                    giroFlag = true;
                }
            }
            boolean multiFlag = false;
            if (multi) {
                UUID lastT = lastTarget.get(atacante.getUniqueId());
                Long last = lastHitTime.get(atacante.getUniqueId());
                if (lastT != null && last != null && !lastT.equals(victima.getUniqueId()) && ahora - last < 50) {
                    multiFlag = true;
                }
            }
            lastYaw.put(atacante.getUniqueId(), atacante.getLocation().getYaw());
            lastPitch.put(atacante.getUniqueId(), atacante.getLocation().getPitch());
            lastTarget.put(atacante.getUniqueId(), victima.getUniqueId());
            lastHitTime.put(atacante.getUniqueId(), ahora);
            if (cpsFlag || giroFlag || multiFlag) {
                String detalle = "";
                if (cpsFlag) detalle += "CPS " + lista.size() + " ";
                if (giroFlag) detalle += "Giro brusco ";
                if (multiFlag) detalle += "Multi-target ";
                if (detalle.isEmpty()) detalle = "KillAura sospechoso";
                String accion = plugin.getConfig().getString("combate.killaura.accion", "WARN");
                if (!plugin.isModoPrueba() && accion.equalsIgnoreCase("CANCELAR_GOLPE")) {
                    e.setCancelled(true);
                }
                plugin.getFlagManager().handleFlag(atacante, "killaura", "combate.killaura", detalle.trim());
            }
        }
    }

    private boolean isWallHit(Player atacante, Location eye, Location centroVictima, double distancia) {
        boolean permitirTelarana = plugin.getConfig().getBoolean("combate.wallhit.permitir-telarana", true);
        int maxSiAdentro = plugin.getConfig().getInt("combate.wallhit.max-telaranas-si-adentro", 1);
        int maxSiAfuera = plugin.getConfig().getInt("combate.wallhit.max-telaranas-si-afuera", 0);
        boolean atacanteEnTelarana = false;
        try {
            atacanteEnTelarana = atacante.getLocation().getBlock().getType() == Material.COBWEB
                    || eye.getBlock().getType() == Material.COBWEB;
        } catch (Exception ignored) {}
        int maxTelaranaPermitida = atacanteEnTelarana ? maxSiAdentro : maxSiAfuera;
        Vector dir = centroVictima.toVector().subtract(eye.toVector());
        double len = dir.length();
        if (len < 0.1) return false;
        dir.normalize();
        int telaranas = 0;
        for (double d = 0.3; d < distancia; d += 0.25) {
            Location punto = eye.clone().add(dir.clone().multiply(d));
            Material tipo = punto.getBlock().getType();
            if (tipo == Material.COBWEB) {
                telaranas++;
                continue;
            }
            if (tipo.isSolid()) {
                return true;
            }
            if (permitirTelarana) {
                if (telaranas > maxTelaranaPermitida + 1) {
                    return true;
                }
            } else {
                if (telaranas > 0) return true;
            }
        }
        if (permitirTelarana && telaranas > maxTelaranaPermitida + 1) return true;
        return false;
    }
}
