package cl.duoc.estacionamiento.model;

import java.util.Locale;

public abstract class Vehiculo implements Cobrable {
    private long id;
    private String codigo;
    private String patente;

    protected Vehiculo(String codigo, String patente) {
        setCodigo(codigo);
        setPatente(patente);
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = texto(codigo, "Código"); }
    public String getPatente() { return patente; }
    public void setPatente(String patente) { this.patente = texto(patente, "Patente").toUpperCase(); }

    private static String texto(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(campo + ": no puede estar vacío.");
        }
        return valor.trim();
    }

    protected static int positivo(int valor, String campo) {
        if (valor <= 0) {
            throw new IllegalArgumentException(campo + ": debe ser mayor que cero.");
        }
        return valor;
    }

    public abstract String getTipo();
    public abstract int getTarifaHora();

    @Override
    public String getResultado() {
        return String.format(Locale.forLanguageTag("es-CL"), "$%,d/h", getTarifaHora());
    }
}
