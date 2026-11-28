package cl.autofix.model;

/**
 * Contrato para los vehículos que pueden tener una garantía activa.
 */
public interface Garantizable {

    boolean isGarantiaActiva();

    void setGarantiaActiva(boolean garantiaActiva);
}
