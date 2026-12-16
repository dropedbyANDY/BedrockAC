package com.dadobox.bedrockac;

import org.bukkit.entity.Player;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class AlertManager {
    private final List<Alert> recientes = new ArrayList<>();

    public synchronized void agregar(Player p, String check, String detalle) {
        recientes.add(0, new Alert(p.getName(), p.getUniqueId(), check, detalle, System.currentTimeMillis()));
        if (recientes.size() > 100) {
            recientes.remove(recientes.size() - 1);
        }
    }

    public synchronized List<Alert> getRecientes() {
        return new ArrayList<>(recientes);
    }

    public synchronized List<Alert> getPorCheck(String check) {
        List<Alert> out = new ArrayList<>();
        for (Alert a : recientes) {
            if (a.getCheck().equalsIgnoreCase(check)) out.add(a);
        }
        return out;
    }

    public synchronized List<Alert> getPorJugador(UUID uuid) {
        List<Alert> out = new ArrayList<>();
        for (Alert a : recientes) {
            if (a.getUuid().equals(uuid)) out.add(a);
        }
        return out;
    }

    public synchronized Map<UUID, String> getJugadores() {
        Map<UUID, String> out = new LinkedHashMap<>();
        for (Alert a : recientes) {
            out.putIfAbsent(a.getUuid(), a.getJugador());
        }
        return out;
    }

    public synchronized Map<UUID, Integer> getConteoPorCheck(String check) {
        Map<UUID, Integer> out = new LinkedHashMap<>();
        for (Alert a : recientes) {
            if (a.getCheck().equalsIgnoreCase(check)) {
                out.put(a.getUuid(), out.getOrDefault(a.getUuid(), 0) + 1);
            }
        }
        return out;
    }

    public synchronized Map<UUID, Integer> getConteoTotal() {
        Map<UUID, Integer> out = new LinkedHashMap<>();
        for (Alert a : recientes) {
            out.put(a.getUuid(), out.getOrDefault(a.getUuid(), 0) + 1);
        }
        return out;
    }

    public synchronized void limpiar() {
        recientes.clear();
    }
}
