package com.dadobox.bedrockac;

import com.dadobox.bedrockac.checks.CombatListener;
import com.dadobox.bedrockac.checks.MovementListener;
import com.dadobox.bedrockac.gui.AlertasGUI;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import java.lang.reflect.Method;
import java.util.UUID;

public class BedrockAC extends JavaPlugin {
    private static BedrockAC instance;
    private FlagManager flagManager;
    private AlertManager alertManager;
    private AlertasGUI gui;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();
        alertManager = new AlertManager();
        flagManager = new FlagManager(this);
        gui = new AlertasGUI(this);
        getServer().getPluginManager().registerEvents(new MovementListener(this), this);
        getServer().getPluginManager().registerEvents(new CombatListener(this), this);
        getServer().getPluginManager().registerEvents(gui, this);
        getLogger().info("BedrockAC 1.2.0 prendido - Solo Bedrock, Java ignorado. Paper 1.21.11 - Con GUI DADOBOX");
        getLogger().info("Movimiento fuerza: " + getConfig().getDouble("movimiento.fuerza-retroceso", 1.2) + " | Modo-prueba: " + getConfig().getBoolean("general.modo-prueba", false) + " | GUI: " + getConfig().getBoolean("gui.enabled", true));
    }

    @Override
    public void onDisable() {
        getLogger().info("BedrockAC apagado.");
    }

    public static BedrockAC getInstance() { return instance; }
    public FlagManager getFlagManager() { return flagManager; }
    public AlertManager getAlertManager() { return alertManager; }
    public AlertasGUI getGui() { return gui; }

    public boolean isModoPrueba() { return getConfig().getBoolean("general.modo-prueba", false); }
    public boolean isDebug() { return getConfig().getBoolean("general.debug", false); }

    public boolean isBedrock(Player player) {
        try {
            Class<?> clazz = Class.forName("org.geysermc.floodgate.api.FloodgateApi");
            Method getInstance = clazz.getMethod("getInstance");
            Object api = getInstance.invoke(null);
            Method isFlood = clazz.getMethod("isFloodgatePlayer", UUID.class);
            Object result = isFlood.invoke(api, player.getUniqueId());
            return result instanceof Boolean && (Boolean) result;
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!command.getName().equalsIgnoreCase("bedrockac")) return false;
        if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("bedrockac.reload")) {
                sender.sendMessage("\u00a7cNo tienes permiso.");
                return true;
            }
            reloadConfig();
            flagManager.clearAll();
            sender.sendMessage("\u00a7a[BedrockAC] Config recargada. Fuerza: " + getConfig().getDouble("movimiento.fuerza-retroceso", 1.2));
            return true;
        }
        if (args.length == 1 && (args[0].equalsIgnoreCase("alertas") || args[0].equalsIgnoreCase("gui") || args[0].equalsIgnoreCase("menu"))) {
            if (!getConfig().getBoolean("gui.enabled", true)) {
                sender.sendMessage("\u00a7cEl GUI esta desactivado en config.");
                return true;
            }
            if (!(sender instanceof Player)) {
                sender.sendMessage("\u00a7cSolo un jugador puede abrir el menu.");
                return true;
            }
            Player p = (Player) sender;
            if (!p.hasPermission("bedrockac.gui")) {
                p.sendMessage("\u00a7cNo tienes permiso para ver alertas.");
                return true;
            }
            gui.abrirPrincipal(p);
            return true;
        }
        if (args.length == 1 && args[0].equalsIgnoreCase("limpiar")) {
            if (!sender.hasPermission("bedrockac.reload")) {
                sender.sendMessage("\u00a7cNo tienes permiso.");
                return true;
            }
            flagManager.clearAll();
            sender.sendMessage("\u00a7a[BedrockAC] Alertas limpiadas.");
            return true;
        }
        sender.sendMessage("\u00a7eUso: /bedrockac reload | /bedrockac alertas | /bedrockac limpiar");
        return true;
    }
}
