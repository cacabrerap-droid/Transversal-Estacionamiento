package cl.duoc.estacionamiento.model;

public class Automovil extends Vehiculo {
    public static final String TIPO = "Automovil";
    private int puertas;

    public Automovil(String codigo, String patente, int puertas) {
        super(codigo, patente);
        setPuertas(puertas);
    }

    public int getPuertas() { return puertas; }
    public void setPuertas(int puertas) { this.puertas = positivo(puertas, "Puertas"); }

    @Override
    public String getTipo() { return TIPO; }

    @Override
    public int getTarifaHora() { return 1500; }
}
