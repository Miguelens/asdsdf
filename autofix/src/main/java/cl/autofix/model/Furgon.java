package cl.autofix.model;

/**
 * Furgón: $35.000, +25% si la capacidad de carga supera 1,5 toneladas.
 */
public class Furgon extends Vehiculo {

    public static final String TIPO = "Furgón";
    private static final int COSTO_BASE = 35_000;
    private static final int RECARGO_CAPACIDAD_PORCENTAJE = 25;
    private static final double LIMITE_TONELADAS = 1.5;

    private double capacidadToneladas;

    /** Constructor para un vehículo nuevo (id = 0). */
    public Furgon(String marca, int anioFabricacion, int kilometraje, double capacidadToneladas) {
        this(0, marca, anioFabricacion, kilometraje, capacidadToneladas);
    }

    /** Constructor completo (lo usa el DAO al leer de la base de datos). */
    public Furgon(int id, String marca, int anioFabricacion, int kilometraje, double capacidadToneladas) {
        super(id, marca, anioFabricacion, kilometraje);
        setCapacidadToneladas(capacidadToneladas);
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public int calcularCosto() {
        if (capacidadToneladas > LIMITE_TONELADAS) {
            // aritmética entera: 35.000 * 125 / 100 = 43.750 exacto
            return COSTO_BASE * (100 + RECARGO_CAPACIDAD_PORCENTAJE) / 100;
        }
        return COSTO_BASE;
    }

    public double getCapacidadToneladas() {
        return capacidadToneladas;
    }

    public void setCapacidadToneladas(double capacidadToneladas) {
        if (capacidadToneladas <= 0) {
            throw new IllegalArgumentException("La capacidad de carga debe ser mayor que cero.");
        }
        this.capacidadToneladas = capacidadToneladas;
    }
}
