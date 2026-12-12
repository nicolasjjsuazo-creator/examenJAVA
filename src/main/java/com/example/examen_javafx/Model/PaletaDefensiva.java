package com.example.examen_javafx.Model;

public class PaletaDefensiva extends PaletaMesa implements AjustableBalance {

    public static final String TIPO = "Paleta Defensiva";
    private static final double PRECIO_BASE = 26000.0;
    private static final double COSTO_BARNIZ_EXTRA = 4000.0;

    private String gomaDefensiva;
    private boolean requiereBarnizExtra;
    private String ajusteBalance;

    public PaletaDefensiva(Jugador jugadorPropietario, String codigoPaleta, String maderaBase,
                           double grosorEsponjaMm, String gomaDefensiva, boolean requiereBarnizExtra) {
        super(jugadorPropietario, codigoPaleta, maderaBase, grosorEsponjaMm);
        setGomaDefensiva(gomaDefensiva);
        this.requiereBarnizExtra = requiereBarnizExtra;
        this.ajusteBalance = "Control";
    }

    public String getGomaDefensiva() {
        return gomaDefensiva;
    }

    public void setGomaDefensiva(String gomaDefensiva) {
        if (gomaDefensiva == null || gomaDefensiva.isBlank()) {
            throw new IllegalArgumentException("La goma defensiva no puede estar vacía.");
        }
        this.gomaDefensiva = gomaDefensiva.trim();
    }

    public boolean isRequiereBarnizExtra() {
        return requiereBarnizExtra;
    }

    public void setRequiereBarnizExtra(boolean requiereBarnizExtra) {
        this.requiereBarnizExtra = requiereBarnizExtra;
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
        double precioFinal = PRECIO_BASE;
        if (requiereBarnizExtra) {
            precioFinal += COSTO_BARNIZ_EXTRA;
        }
        return precioFinal;
    }
}