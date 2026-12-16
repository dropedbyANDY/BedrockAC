package com.dadobox.bedrockac;

import java.util.UUID;

public class Alert {
    private final String jugador;
    private final UUID uuid;
    private final String check;
    private final String detalle;
    private final long tiempo;

    public Alert(String jugador, UUID uuid, String check, String detalle, long tiempo) {
        this.jugador = jugador;
        this.uuid = uuid;
        this.check = check;
        this.detalle = detalle;
        this.tiempo = tiempo;
    }

    public String getJugador() { return jugador; }
    public UUID getUuid() { return uuid; }
    public String getCheck() { return check; }
    public String getDetalle() { return detalle; }
    public long getTiempo() { return tiempo; }
}
