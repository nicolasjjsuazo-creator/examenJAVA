package com.example.examen_javafx.Model;

public class Jugador {

    private int idJugador;
    private String rutJugador;
    private String nombreJugador;
    private String telefonoJugador;

    public Jugador(String rutJugador, String nombreJugador, String telefonoJugador) {
        setRutJugador(rutJugador);
        setNombreJugador(nombreJugador);
        setTelefonoJugador(telefonoJugador);
    }

    public Jugador(int idJugador, String rutJugador, String nombreJugador, String telefonoJugador) {
        this(rutJugador, nombreJugador, telefonoJugador);
        setIdJugador(idJugador);
    }

    public int getIdJugador() {
        return idJugador;
    }

    public void setIdJugador(int idJugador) {
        if (idJugador < 0) {
            throw new IllegalArgumentException("El ID del jugador no puede ser negativo.");
        }
        this.idJugador = idJugador;
    }

    public String getRutJugador() {
        return rutJugador;
    }

    public void setRutJugador(String rutJugador) {
        if (rutJugador == null || rutJugador.isBlank()) {
            throw new IllegalArgumentException("El RUT del jugador es obligatorio.");
        }
        this.rutJugador = rutJugador.trim();
    }

    public String getNombreJugador() {
        return nombreJugador;
    }

    public void setNombreJugador(String nombreJugador) {
        if (nombreJugador == null || nombreJugador.isBlank()) {
            throw new IllegalArgumentException("El nombre del jugador es obligatorio.");
        }
        this.nombreJugador = nombreJugador.trim();
    }

    public String getTelefonoJugador() {
        return telefonoJugador;
    }

    public void setTelefonoJugador(String telefonoJugador) {
        if (telefonoJugador == null || telefonoJugador.isBlank()) {
            throw new IllegalArgumentException("El teléfono del jugador es obligatorio.");
        }
        this.telefonoJugador = telefonoJugador.trim();
    }

    @Override
    public String toString() {
        return nombreJugador + " (" + rutJugador + ")";
    }
}