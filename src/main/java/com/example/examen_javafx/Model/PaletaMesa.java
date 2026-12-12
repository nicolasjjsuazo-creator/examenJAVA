package com.example.examen_javafx.Model;

import java.util.List;

public abstract class PaletaMesa {

    public static final List<String> ESTADOS_PERMITIDOS = List.of("INGRESADA", "EN_TALLER", "LISTA");
    private static final String FORMATO_CODIGO_REGEX = "^PAL-\\d{3}$";

    private int idPaleta;
    private Jugador jugadorPropietario;
    private String codigoPaleta;
    private String estadoTrabajo;
    private String maderaBase;
    private double grosorEsponjaMm;

    protected PaletaMesa(Jugador jugadorPropietario, String codigoPaleta, String maderaBase, double grosorEsponjaMm) {
        setJugadorPropietario(jugadorPropietario);
        setCodigoPaleta(codigoPaleta);
        this.estadoTrabajo = ESTADOS_PERMITIDOS.get(0);
        setMaderaBase(maderaBase);
        setGrosorEsponjaMm(grosorEsponjaMm);
    }

    public int getIdPaleta() {
        return idPaleta;
    }

    public void setIdPaleta(int idPaleta) {
        if (idPaleta < 0) {
            throw new IllegalArgumentException("El ID de la paleta no puede ser negativo.");
        }
        this.idPaleta = idPaleta;
    }

    public Jugador getJugadorPropietario() {
        return jugadorPropietario;
    }

    public void setJugadorPropietario(Jugador jugadorPropietario) {
        if (jugadorPropietario == null) {
            throw new IllegalArgumentException("Debes asociar un jugador a la paleta.");
        }
        this.jugadorPropietario = jugadorPropietario;
    }

    public String getCodigoPaleta() {
        return codigoPaleta;
    }

    public void setCodigoPaleta(String codigoPaleta) {
        if (codigoPaleta == null || !codigoPaleta.trim().matches(FORMATO_CODIGO_REGEX)) {
            throw new IllegalArgumentException("El código debe tener el formato PAL-000 (ejemplo: PAL-101).");
        }
        this.codigoPaleta = codigoPaleta.trim().toUpperCase();
    }

    public String getEstadoTrabajo() {
        return estadoTrabajo;
    }

    public void setEstadoTrabajo(String estadoTrabajo) {
        if (estadoTrabajo == null || !ESTADOS_PERMITIDOS.contains(estadoTrabajo)) {
            throw new IllegalArgumentException("Estado inválido. Valores permitidos: " + ESTADOS_PERMITIDOS);
        }
        this.estadoTrabajo = estadoTrabajo;
    }

    public String getMaderaBase() {
        return maderaBase;
    }

    public void setMaderaBase(String maderaBase) {
        if (maderaBase == null || maderaBase.isBlank()) {
            throw new IllegalArgumentException("La madera base no puede estar vacía.");
        }
        this.maderaBase = maderaBase.trim();
    }

    public double getGrosorEsponjaMm() {
        return grosorEsponjaMm;
    }

    public void setGrosorEsponjaMm(double grosorEsponjaMm) {
        if (grosorEsponjaMm < 0.5 || grosorEsponjaMm > 3.0) {
            throw new IllegalArgumentException("El grosor de esponja debe estar entre 0.5 y 3.0 mm.");
        }
        this.grosorEsponjaMm = grosorEsponjaMm;
    }

    public abstract String getTipoPaleta();

    public abstract double calcularPrecioPersonalizacion();
}