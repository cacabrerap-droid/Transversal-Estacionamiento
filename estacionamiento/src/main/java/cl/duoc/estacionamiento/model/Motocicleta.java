package cl.duoc.estacionamiento.model;

public class Motocicleta extends Vehiculo {
    public static final String TIPO = "Motocicleta";
    private int cilindradaCc;

    public Motocicleta(String codigo, String patente, int cilindradaCc) {
        super(codigo, patente);
        setCilindradaCc(cilindradaCc);
    }

    public int getCilindradaCc() { return cilindradaCc; }
    public void setCilindradaCc(int cilindradaCc) { this.cilindradaCc = positivo(cilindradaCc, "Cilindrada"); }

    @Override
    public String getTipo() { return TIPO; }

    @Override
    public int getTarifaHora() { return 900; }
}
