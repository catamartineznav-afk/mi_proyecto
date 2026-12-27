package cl.logitrack.inventario.model;

/**
 * Tipo de movimiento de inventario registrado en la trazabilidad (RF-01).
 */
public enum TipoMovimiento {

    /** Ingreso de existencias a una ubicacion (aumenta stock). */
    ENTRADA("Entrada"),

    /** Retiro de existencias desde una ubicacion (disminuye stock). */
    SALIDA("Salida"),

    /** Movimiento entre dos ubicaciones (salida en origen, entrada en destino). */
    TRASLADO("Traslado");

    private final String etiqueta;

    TipoMovimiento(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
