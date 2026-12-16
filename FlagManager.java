package com.dadobox.bedrockac;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class FlagManager {
    private final BedrockAC plugin;
    private final Map<UUID, Map<String, Integer>> flags = new HashMap<>();

    public FlagManager(BedrockAC plugin) {
        this.plugin = plugin;
    }

    public void clearAll() {
        flags.clear();
        if (plugin.getAlertManager() != null) plugin.getAlertManager().limpiar();
    }

    public int getFlags(Player p, String check) {
        return flags.getOrDefault(p.getUniqueId(), new HashMap<>()).getOrDefault(check, 0);
    }

    public void handleFlag(Player p, String check, String configPath) {
        handleFlag(p, check, configPath, "Detectado " + check);
    }

    public void handleFlag(Player p, String check, String configPath, String detalle) {
        Map<String, Integer> map = flags.computeIfAbsent(p.getUniqueId(), k -> new HashMap<>());
        int count = map.getOrDefault(check, 0) + 1;
        map.put(check, count);

        if (plugin.getAlertManager() != null) {
            plugin.getAlertManager().agregar(p, check, detalle);
        }

        String accion = plugin.getConfig().getString(configPath + ".accion", "WARN");
        int kickAt = plugin.getConfig().getInt(configPath + ".flags-para-kick", 10);
        int banAt = plugin.getConfig().getInt(configPath + ".flags-para-ban", 20);

        if (plugin.isDebug()) {
            plugin.getLogger().info("[BedrockAC] Flag " + check + " x" + count + " -> " + p.getName() + " accion=" + accion + " detalle=" + detalle);
        } else {
            plugin.getLogger().info("[BedrockAC] " + p.getName() + " flag " + check + " (" + count + ") - " + detalle);
        }

        if (plugin.isModoPrueba()) {
            return;
        }

        if (count >= banAt) {
            String cmd = plugin.getConfig().getString("castigos.comando-ban", "ban {jugador} BedrockAC: hacks detectados").replace("{jugador}", p.getName());
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), cmd);
            map.put(check, 0);
            return;
        }
        if (count >= kickAt) {
            String cmd = plugin.getConfig().getString("castigos.comando-kick", "kick {jugador} BedrockAC: movimiento/golpe sospechoso").replace("{jugador}", p.getName());
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), cmd);
            map.put(check, 0);
            return;
        }

        if (accion.equalsIgnoreCase("WARN")) {
            String msg = plugin.getConfig().getString("castigos.mensaje-warn", "&c[BedrockAC] Detectado {check}. No uses hacks.").replace("{check}", check);
            p.sendMessage(org.bukkit.ChatColor.translateAlternateColorCodes('&', msg));
        }
    }
}
