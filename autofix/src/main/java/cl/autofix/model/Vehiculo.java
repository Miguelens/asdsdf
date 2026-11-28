package cl.autofix.model;

/**
 * Clase base de todos los vehículos.
 * El id vale 0 mientras el vehículo no ha sido almacenado.
 */
public abstract class Vehiculo {

    private int id;
    private String marca;
    private int anioFabricacion;
    private int kilometraje;

    protected Vehiculo(int id, String marca, int anioFabricacion, int kilometraje) {
        setId(id);
        setMarca(marca);
        setAnioFabricacion(anioFabricacion);
        setKilometraje(kilometraje);
    }

    /** Nombre del tipo ("Auto" o "Furgón"). */
    public abstract String getTipo();

    /** Costo del servicio en pesos. */
    public abstract int calcularCosto();

    // ---------- getters / setters con validación ----------

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El ID no puede ser negativo.");
        }
        this.id = id;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        if (marca == null || marca.isBlank()) {
            throw new IllegalArgumentException("La marca no puede estar vacía.");
        }
        this.marca = marca.trim();
    }

    public int getAnioFabricacion() {
        return anioFabricacion;
    }

    public void setAnioFabricacion(int anioFabricacion) {
        if (anioFabricacion < 1990 || anioFabricacion > 2026) {
            throw new IllegalArgumentException("El año de fabricación debe estar entre 1990 y 2026.");
        }
        this.anioFabricacion = anioFabricacion;
    }

    public int getKilometraje() {
        return kilometraje;
    }

    public void setKilometraje(int kilometraje) {
        if (kilometraje <= 0) {
            throw new IllegalArgumentException("El kilometraje debe ser mayor que cero.");
        }
        this.kilometraje = kilometraje;
    }

    @Override
    public String toString() {
        return getTipo() + " #" + id + " - " + marca;
    }
}
