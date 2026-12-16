package com.dadobox.bedrockac.gui;

import com.dadobox.bedrockac.Alert;
import com.dadobox.bedrockac.BedrockAC;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class AlertasGUI implements Listener {
    private final BedrockAC plugin;
    private final Map<UUID, String> vista = new java.util.HashMap<>();
    private final Map<UUID, String> jugadorSel = new java.util.HashMap<>();

    public AlertasGUI(BedrockAC plugin) { this.plugin = plugin; }

    private String haceCuanto(long tiempo) {
        long s = (System.currentTimeMillis() - tiempo) / 1000;
        if (s < 60) return "hace " + s + "s";
        long m = s / 60;
        if (m < 60) return "hace " + m + "m";
        long h = m / 60;
        return "hace " + h + "h";
    }

    private ItemStack item(Material mat, String nombre, List<String> lore) {
        ItemStack it = new ItemStack(mat);
        ItemMeta meta = it.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(nombre);
            meta.setLore(lore);
            it.setItemMeta(meta);
        }
        return it;
    }

    private ItemStack cabeza(UUID uuid, String nombreJugador, String nombreMostrar, List<String> lore) {
        ItemStack it = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta meta = (SkullMeta) it.getItemMeta();
        if (meta != null) {
            try {
                OfflinePlayer off = Bukkit.getOfflinePlayer(uuid);
                meta.setOwningPlayer(off);
            } catch (Exception ignored) {}
            meta.setDisplayName(nombreMostrar);
            meta.setLore(lore);
            it.setItemMeta(meta);
        }
        return it;
    }

    private void rellenar(Inventory inv) {
        ItemStack vidrio = item(Material.GRAY_STAINED_GLASS_PANE, " ", new ArrayList<>());
        for (int i = 0; i < inv.getSize(); i++) {
            if (inv.getItem(i) == null) inv.setItem(i, vidrio);
        }
    }

    private List<String> lore(String... lineas) {
        List<String> out = new ArrayList<>();
        for (String s : lineas) out.add(s);
        return out;
    }

    public void abrirPrincipal(Player p) {
        vista.put(p.getUniqueId(), "principal");
        Inventory inv = Bukkit.createInventory(null, 27, "\u00a76DADOBOX \u00a78| \u00a7fAlertas");
        inv.setItem(10, cabeza(p.getUniqueId(), p.getName(), "\u00a7a\u00a7lJugadores", lore("\u00a77Ver todos los jugadores", "\u00a77con alertas.", "", "\u00a7eClick para ver")));
        inv.setItem(11, item(Material.DIAMOND_SWORD, "\u00a7c\u00a7lKillAura", lore("\u00a77Posible KillAura", "\u00a77CPS alto, giro brusco", "\u00a77o multi-target.", "", "\u00a7eClick para ver")));
        inv.setItem(12, item(Material.BOW, "\u00a7e\u00a7lReach", lore("\u00a77Golpes desde muy lejos", "\u00a77Mas de 4.5 bloques.", "", "\u00a7eClick para ver")));
        inv.setItem(13, item(Material.SLIME_BALL, "\u00a7d\u00a7lHitbox", lore("\u00a77Pega sin mirar", "\u00a77o con hitbox expandida.", "", "\u00a7eClick para ver")));
        inv.setItem(14, item(Material.OBSIDIAN, "\u00a75\u00a7lWallHit / Pared", lore("\u00a77Pega a traves de pared", "\u00a77o telarana.", "", "\u00a7eClick para ver")));
        inv.setItem(15, item(Material.FEATHER, "\u00a7b\u00a7lMovimiento", lore("\u00a77Fase, velocidad", "\u00a77o atravesar pared.", "", "\u00a7eClick para ver")));
        inv.setItem(16, item(Material.BOOK, "\u00a7f\u00a7lTodas las alertas", lore("\u00a77Ultimas 45 alertas", "\u00a77de cualquier tipo.", "", "\u00a7eClick para ver")));
        inv.setItem(22, item(Material.EMERALD, "\u00a7aActualizar", lore("\u00a77Recargar la lista.")));
        inv.setItem(26, item(Material.BARRIER, "\u00a7cCerrar", lore("\u00a77Cerrar el menu.")));
        rellenar(inv);
        p.openInventory(inv);
    }

    public void abrirSeccion(Player p, String seccion) {
        vista.put(p.getUniqueId(), "seccion:" + seccion);
        String titulo = "\u00a76DADOBOX \u00a78| \u00a7f";
        if (seccion.equals("killaura")) titulo += "KillAura";
        else if (seccion.equals("reach")) titulo += "Reach";
        else if (seccion.equals("hitbox")) titulo += "Hitbox";
        else if (seccion.equals("wallhit")) titulo += "WallHit";
        else if (seccion.equals("movimiento")) titulo += "Movimiento";
        else if (seccion.equals("jugadores")) titulo += "Jugadores";
        else titulo += "Todas";
        Inventory inv = Bukkit.createInventory(null, 54, titulo);
        int slot = 0;
        if (seccion.equals("todas")) {
            List<Alert> lista = plugin.getAlertManager().getRecientes();
            if (lista.isEmpty()) {
                inv.setItem(22, item(Material.BARRIER, "\u00a77Sin alertas", lore("\u00a77Aun no hay alertas.", "\u00a77Todo limpio por ahora.")));
            }
            for (Alert a : lista) {
                if (slot >= 45) break;
                inv.setItem(slot, item(Material.PAPER, "\u00a7f" + a.getJugador() + " \u00a78- \u00a7e" + a.getCheck(), lore("\u00a77" + a.getDetalle(), "\u00a77" + haceCuanto(a.getTiempo()), "", "\u00a7eClick para ver jugador")));
                slot++;
            }
        } else {
            Map<UUID, String> nombres;
            Map<UUID, Integer> conteo;
            if (seccion.equals("jugadores")) {
                nombres = plugin.getAlertManager().getJugadores();
                conteo = plugin.getAlertManager().getConteoTotal();
            } else {
                conteo = plugin.getAlertManager().getConteoPorCheck(seccion);
                nombres = new java.util.LinkedHashMap<>();
                for (Alert a : plugin.getAlertManager().getPorCheck(seccion)) {
                    nombres.putIfAbsent(a.getUuid(), a.getJugador());
                }
            }
            if (nombres.isEmpty()) {
                inv.setItem(22, item(Material.BARRIER, "\u00a77Sin alertas", lore("\u00a77Nadie tiene alertas de " + seccion + ".", "\u00a77Todo limpio por ahora.")));
            }
            for (Map.Entry<UUID, String> e : nombres.entrySet()) {
                if (slot >= 45) break;
                UUID uuid = e.getKey();
                String nombre = e.getValue();
                int c = conteo.getOrDefault(uuid, 0);
                List<Alert> delJug = plugin.getAlertManager().getPorJugador(uuid);
                String ultimo = delJug.isEmpty() ? "-" : delJug.get(0).getDetalle();
                String cuando = delJug.isEmpty() ? "" : haceCuanto(delJug.get(0).getTiempo());
                inv.setItem(slot, cabeza(uuid, nombre, "\u00a7f" + nombre + " \u00a78(\u00a7e" + c + "\u00a78)", lore("\u00a77Alertas: \u00a7e" + c, "\u00a77Ultima: \u00a7f" + ultimo, "\u00a77" + cuando, "", "\u00a7eClick para ver detalle")));
                slot++;
            }
        }
        inv.setItem(45, item(Material.ARROW, "\u00a7aVolver", lore("\u00a77Volver al menu principal.")));
        inv.setItem(49, item(Material.EMERALD, "\u00a7aActualizar", lore("\u00a77Recargar la lista.")));
        inv.setItem(53, item(Material.BARRIER, "\u00a7cCerrar", lore("\u00a77Cerrar el menu.")));
        rellenar(inv);
        p.openInventory(inv);
    }

    public void abrirDetalle(Player p, String nombreJugador) {
        jugadorSel.put(p.getUniqueId(), nombreJugador);
        vista.put(p.getUniqueId(), "detalle");
        Inventory inv = Bukkit.createInventory(null, 27, "\u00a76DADOBOX \u00a78| \u00a7f" + nombreJugador);
        UUID uuid = null;
        for (Map.Entry<UUID, String> e : plugin.getAlertManager().getJugadores().entrySet()) {
            if (e.getValue().equalsIgnoreCase(nombreJugador)) { uuid = e.getKey(); break; }
        }
        if (uuid == null) {
            inv.setItem(13, item(Material.BARRIER, "\u00a77Sin datos", lore("\u00a77No hay alertas de este jugador.")));
        } else {
            List<Alert> lista = plugin.getAlertManager().getPorJugador(uuid);
            inv.setItem(4, cabeza(uuid, nombreJugador, "\u00a7f" + nombreJugador + " \u00a78(\u00a7e" + lista.size() + "\u00a78)", lore("\u00a77Total alertas: \u00a7e" + lista.size())));
            int slot = 9;
            for (Alert a : lista) {
                if (slot >= 22) break;
                inv.setItem(slot, item(Material.PAPER, "\u00a7e" + a.getCheck(), lore("\u00a77" + a.getDetalle(), "\u00a77" + haceCuanto(a.getTiempo()))));
                slot++;
            }
        }
        inv.setItem(22, item(Material.ARROW, "\u00a7aVolver", lore("\u00a77Volver al menu principal.")));
        inv.setItem(26, item(Material.BARRIER, "\u00a7cCerrar", lore("\u00a77Cerrar el menu.")));
        rellenar(inv);
        p.openInventory(inv);
    }

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        if (!(e.getWhoClicked() instanceof Player)) return;
        Player p = (Player) e.getWhoClicked();
        String titulo = e.getView().getTitle();
        if (titulo == null || !titulo.startsWith("\u00a76DADOBOX")) return;
        e.setCancelled(true);
        if (e.getCurrentItem() == null || e.getCurrentItem().getType() == Material.GRAY_STAINED_GLASS_PANE) return;
        String v = vista.getOrDefault(p.getUniqueId(), "principal");
        int slot = e.getSlot();
        if (v.equals("principal")) {
            if (slot == 10) abrirSeccion(p, "jugadores");
            else if (slot == 11) abrirSeccion(p, "killaura");
            else if (slot == 12) abrirSeccion(p, "reach");
            else if (slot == 13) abrirSeccion(p, "hitbox");
            else if (slot == 14) abrirSeccion(p, "wallhit");
            else if (slot == 15) abrirSeccion(p, "movimiento");
            else if (slot == 16) abrirSeccion(p, "todas");
            else if (slot == 22) abrirPrincipal(p);
            else if (slot == 26) p.closeInventory();
        } else if (v.startsWith("seccion:")) {
            String seccion = v.substring(8);
            if (slot == 45) abrirPrincipal(p);
            else if (slot == 49) abrirSeccion(p, seccion);
            else if (slot == 53) p.closeInventory();
            else if (slot < 45 && e.getCurrentItem() != null) {
                // Click en un jugador o alerta -> abrir detalle
                if (seccion.equals("todas")) {
                    // El item tiene el nombre del jugador en el display
                    String disp = e.getCurrentItem().getItemMeta() != null ? e.getCurrentItem().getItemMeta().getDisplayName() : "";
                    // Formato: nombre - check, quitamos colores
                    String limpio = org.bukkit.ChatColor.stripColor(disp);
                    if (limpio.contains(" - ")) limpio = limpio.split(" - ")[0].trim();
                    if (!limpio.isEmpty() && !limpio.equals("Sin alertas")) abrirDetalle(p, limpio);
                } else {
                    String disp = e.getCurrentItem().getItemMeta() != null ? e.getCurrentItem().getItemMeta().getDisplayName() : "";
                    String limpio = org.bukkit.ChatColor.stripColor(disp);
                    // Formato: Nombre (X) -> quitamos (X)
                    if (limpio.contains(" (")) limpio = limpio.substring(0, limpio.indexOf(" (")).trim();
                    if (!limpio.isEmpty() && !limpio.equals("Sin alertas")) abrirDetalle(p, limpio);
                }
            }
        } else if (v.equals("detalle")) {
            if (slot == 22) abrirPrincipal(p);
            else if (slot == 26) p.closeInventory();
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        vista.remove(e.getPlayer().getUniqueId());
        jugadorSel.remove(e.getPlayer().getUniqueId());
    }
}
