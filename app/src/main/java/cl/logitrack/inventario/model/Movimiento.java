package cl.logitrack.inventario.model;

import java.time.LocalDateTime;

/**
 * Registro de un movimiento de existencias para trazabilidad (RF-01).
 *
 * <p>Permite reconstruir el historial de entradas, salidas y traslados,
 * respondiendo a la necesidad del caso de mejorar la trazabilidad frente al uso
 * de archivos independientes. Para ENTRADA, {@code ubicacionOrigenId} es nulo;
 * para SALIDA, {@code ubicacionDestinoId} es nulo; para TRASLADO ambos existen.</p>
 */
public class Movimiento {

    private Integer id;
    private int productoId;
    private Integer ubicacionOrigenId;
    private Integer ubicacionDestinoId;
    private TipoMovimiento tipo;
    private int cantidad;
    private int usuarioId;
    private LocalDateTime fecha;

    public Movimiento() {
    }

    public Movimiento(Integer id, int productoId, Integer ubicacionOrigenId, Integer ubicacionDestinoId,
                      TipoMovimiento tipo, int cantidad, int usuarioId, LocalDateTime fecha) {
        this.id = id;
        this.productoId = productoId;
        this.ubicacionOrigenId = ubicacionOrigenId;
        this.ubicacionDestinoId = ubicacionDestinoId;
        this.tipo = tipo;
        this.cantidad = cantidad;
        this.usuarioId = usuarioId;
        this.fecha = fecha;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public int getProductoId() {
        return productoId;
    }

    public void setProductoId(int productoId) {
        this.productoId = productoId;
    }

    public Integer getUbicacionOrigenId() {
        return ubicacionOrigenId;
    }

    public void setUbicacionOrigenId(Integer ubicacionOrigenId) {
        this.ubicacionOrigenId = ubicacionOrigenId;
    }

    public Integer getUbicacionDestinoId() {
        return ubicacionDestinoId;
    }

    public void setUbicacionDestinoId(Integer ubicacionDestinoId) {
        this.ubicacionDestinoId = ubicacionDestinoId;
    }

    public TipoMovimiento getTipo() {
        return tipo;
    }

    public void setTipo(TipoMovimiento tipo) {
        this.tipo = tipo;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    public int getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(int usuarioId) {
        this.usuarioId = usuarioId;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }

    @Override
    public String toString() {
        return "Movimiento{tipo=" + tipo + ", productoId=" + productoId + ", cantidad=" + cantidad
                + ", origen=" + ubicacionOrigenId + ", destino=" + ubicacionDestinoId + ", fecha=" + fecha + '}';
    }
}
