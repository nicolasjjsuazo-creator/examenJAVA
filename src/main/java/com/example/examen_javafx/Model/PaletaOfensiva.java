package com.example.examen_javafx.Model;

public class PaletaOfensiva extends PaletaMesa implements AjustableBalance {

    public static final String TIPO = "Paleta Ofensiva";
    private static final double PRECIO_BASE = 32000.0;
    private static final double RECARGO_POR_NIVEL = 1500.0;

    private String gomaDrive;
    private int nivelAgresividad;
    private String ajusteBalance;

    public PaletaOfensiva(Jugador jugadorPropietario, String codigoPaleta, String maderaBase,
                          double grosorEsponjaMm, String gomaDrive, int nivelAgresividad) {
        super(jugadorPropietario, codigoPaleta, maderaBase, grosorEsponjaMm);
        setGomaDrive(gomaDrive);
        setNivelAgresividad(nivelAgresividad);
        this.ajusteBalance = "Neutro";
    }

    public String getGomaDrive() {
        return gomaDrive;
    }

    public void setGomaDrive(String gomaDrive) {
        if (gomaDrive == null || gomaDrive.isBlank()) {
            throw new IllegalArgumentException("La goma de drive no puede estar vacía.");
        }
        this.gomaDrive = gomaDrive.trim();
    }

    public int getNivelAgresividad() {
        return nivelAgresividad;
    }

    public void setNivelAgresividad(int nivelAgresividad) {
        if (nivelAgresividad < 1 || nivelAgresividad > 10) {
            throw new IllegalArgumentException("El nivel de agresividad debe estar entre 1 y 10.");
        }
        this.nivelAgresividad = nivelAgresividad;
    }

    @Override
    public String obtenerAjusteBalance() {
        return ajusteBalance;
    }

    @Override
    public void configurarAjusteBalance(String ajuste) {
        if (ajuste == null || ajuste.isBlank()) {
            throw new IllegalArgumentException("El ajuste de balance no puede estar vacío.");
        }
        this.ajusteBalance = ajuste.trim();
    }

    @Override
    public String getTipoPaleta() {
        return TIPO;
    }

    @Override
    public double calcularPrecioPersonalizacion() {
        return PRECIO_BASE + (nivelAgresividad * RECARGO_POR_NIVEL);
    }
}