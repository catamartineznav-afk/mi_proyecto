package cl.logitrack.core;

import cl.logitrack.core.db.Database;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.Statement;
import java.util.UUID;

/**
 * Apoyo para las pruebas: crea una base H2 en memoria (modo MySQL) nueva por
 * cada test, carga el esquema desde schema_h2.sql e inserta los datos mínimos
 * (roles y permisos) necesarios para ejercitar los servicios.
 */
public final class TestBaseDatos {

    private TestBaseDatos() { }

    /** Crea una base aislada y devuelve su proveedor de conexión. */
    public static Database nueva() {
        // Nombre único por test para evitar interferencia entre casos.
        String url = "jdbc:h2:mem:logitrack_" + UUID.randomUUID()
                   + ";MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1";
        Database db = new Database(url, "sa", "");
        cargarEsquema(db);
        cargarDatosBase(db);
        return db;
    }

    private static void cargarEsquema(Database db) {
        String sql = leerRecurso("/schema_h2.sql");
        ejecutarScript(db, sql);
    }

    /** Roles y permisos base: ADMINISTRADOR (gestiona usuarios) y ENCARGADO. */
    private static void cargarDatosBase(Database db) {
        String sql =
            "INSERT INTO rol (id, nombre, descripcion) VALUES "
          + " (1,'ADMINISTRADOR','Administra usuarios e inventario'),"
          + " (2,'ENCARGADO_INVENTARIO','Gestiona inventario');"
          + "INSERT INTO permiso (id, codigo, descripcion) VALUES "
          + " (1,'GESTION_USUARIOS','Gestiona usuarios'),"
          + " (2,'GESTION_INVENTARIO','Gestiona inventario'),"
          + " (3,'CONSULTA','Consulta');"
          + "INSERT INTO rol_permiso (rol_id, permiso_id) VALUES "
          + " (1,1),(1,2),(1,3),(2,2),(2,3);";
        ejecutarScript(db, sql);
    }

    private static void ejecutarScript(Database db, String script) {
        try (Connection c = db.abrir(); Statement st = c.createStatement()) {
            for (String sentencia : script.split(";")) {
                String s = sentencia.trim();
                if (!s.isEmpty()) {
                    st.execute(s);
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("No se pudo inicializar la base de prueba", e);
        }
    }

    private static String leerRecurso(String ruta) {
        try (InputStream in = TestBaseDatos.class.getResourceAsStream(ruta)) {
            if (in == null) {
                throw new IllegalStateException("No se encontró el recurso " + ruta);
            }
            StringBuilder sb = new StringBuilder();
            try (BufferedReader br = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
                String linea;
                while ((linea = br.readLine()) != null) {
                    // Omite comentarios de línea para no romper el split por ';'
                    if (!linea.trim().startsWith("--")) {
                        sb.append(linea).append('\n');
                    }
                }
            }
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException("Error al leer " + ruta, e);
        }
    }
}
