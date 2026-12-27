package cl.logitrack.inventario.model;

/**
 * Roles de acceso definidos para LogiTrack Solutions (RF-02).
 *
 * <p>El rol determina las acciones que un {@link Usuario} puede ejecutar dentro
 * de la aplicacion. Se modela como enum para garantizar un conjunto cerrado y
 * validado de valores, evitando cadenas magicas dispersas en el codigo.</p>
 */
public enum Rol {

    /** Acceso total: gestiona usuarios, productos, ubicaciones e inventario. */
    ADMINISTRADOR("Administrador"),

    /** Gestiona productos, ubicaciones y movimientos de inventario. */
    ENCARGADO_INVENTARIO("Encargado de inventario"),

    /** Consulta y registra movimientos (entradas/salidas) de existencias. */
    OPERADOR("Operador");

    private final String etiqueta;

    Rol(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    /** @return nombre legible del rol para mostrar en la interfaz. */
    public String getEtiqueta() {
        return etiqueta;
    }

    /**
     * Convierte un texto almacenado en base de datos al enum correspondiente.
     *
     * @param valor nombre tecnico del rol (no distingue mayusculas).
     * @return rol correspondiente.
     * @throws IllegalArgumentException si el valor no corresponde a un rol valido.
     */
    public static Rol desde(String valor) {
        if (valor == null) {
            throw new IllegalArgumentException("El rol no puede ser nulo");
        }
        return Rol.valueOf(valor.trim().toUpperCase());
    }
}
