package cl.autofix.model;

/**
 * Auto: $25.000, +30% si no cuenta con garantía de fábrica vigente.
 */
public class Auto extends Vehiculo implements Garantizable {

    public static final String TIPO = "Auto";
    private static final int COSTO_BASE = 25_000;
    private static final int RECARGO_SIN_GARANTIA_PORCENTAJE = 30;

    private String modelo;
    private boolean garantiaVigente;
    private boolean garantiaActiva;

    /** Constructor para un vehículo nuevo (id = 0). */
    public Auto(String marca, int anioFabricacion, int kilometraje,
                String modelo, boolean garantiaVigente, boolean garantiaActiva) {
        this(0, marca, anioFabricacion, kilometraje, modelo, garantiaVigente, garantiaActiva);
    }

    /** Constructor completo (lo usa el DAO al leer de la base de datos). */
    public Auto(int id, String marca, int anioFabricacion, int kilometraje,
                String modelo, boolean garantiaVigente, boolean garantiaActiva) {
        super(id, marca, anioFabricacion, kilometraje);
        setModelo(modelo);
        this.garantiaVigente = garantiaVigente;
        this.garantiaActiva = garantiaActiva;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public int calcularCosto() {
        if (garantiaVigente) {
            return COSTO_BASE;
        }
        // aritmética entera: 25.000 * 130 / 100 = 32.500 exacto
        return COSTO_BASE * (100 + RECARGO_SIN_GARANTIA_PORCENTAJE) / 100;
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        if (modelo == null || modelo.isBlank()) {
            throw new IllegalArgumentException("Debe indicar el modelo del auto.");
        }
        this.modelo = modelo.trim();
    }

    public boolean isGarantiaVigente() {
        return garantiaVigente;
    }

    public void setGarantiaVigente(boolean garantiaVigente) {
        this.garantiaVigente = garantiaVigente;
    }

    @Override
    public boolean isGarantiaActiva() {
        return garantiaActiva;
    }

    @Override
    public void setGarantiaActiva(boolean garantiaActiva) {
        this.garantiaActiva = garantiaActiva;
    }
}
