package cl.duoc.bosque_aureo.dao;

import cl.duoc.bosque_aureo.conexion.ConexionBD;
import cl.duoc.bosque_aureo.model.Profesor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.UUID;

public class ProfesorJdbcDAO implements ProfesorDAO {

    @Override
    public Profesor buscarPorNombre(String nombreCompleto) throws PersistenciaException {
        String sql = "SELECT id, rut, nombre_completo, telefono, modalidad_pago " +
                "FROM profesor WHERE LOWER(nombre_completo) = LOWER(?) LIMIT 1";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, nombreCompleto.trim());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearProfesor(rs);
                }
                return null;
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo buscar el profesor por nombre.", e);
        }
    }

    @Override
    public Profesor buscarPorRut(String rut) throws PersistenciaException {
        String sql = "SELECT id, rut, nombre_completo, telefono, modalidad_pago " +
                "FROM profesor WHERE LOWER(rut) = LOWER(?) LIMIT 1";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, rut.trim());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearProfesor(rs);
                }
                return null;
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo buscar el profesor por RUT.", e);
        }
    }

    @Override
    public int insertar(Profesor profesor) throws PersistenciaException {
        String sql = "INSERT INTO profesor(rut, nombre_completo, telefono, modalidad_pago) VALUES(?,?,?,?)";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, profesor.getRut());
            ps.setString(2, profesor.getNombreCompleto());
            ps.setString(3, profesor.getTelefono());
            ps.setString(4, profesor.getModalidadPago());

            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se pudo registrar el profesor en la base de datos.");
            }

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int idGenerado = keys.getInt(1);
                    profesor.setId(idGenerado);
                    return idGenerado;
                }
            }

            throw new PersistenciaException("No se obtuvo el ID generado para el profesor.");

        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo guardar el profesor en la base de datos.", e);
        }
    }

    private Profesor mapearProfesor(ResultSet rs) throws SQLException {
        return new Profesor(
                rs.getInt("id"),
                rs.getString("rut"),
                rs.getString("nombre_completo"),
                rs.getString("telefono"),
                rs.getString("modalidad_pago")
        );
    }

    public static class ProfesorRepository {

        private static final String TELEFONO_POR_DEFECTO = "90000000";
        private static final String MODALIDAD_POR_DEFECTO = "porcentaje";

        private final ProfesorDAO profesorDAO;

        public ProfesorRepository(ProfesorDAO profesorDAO) {
            if (profesorDAO == null) {
                throw new IllegalArgumentException("El DAO de profesor no puede ser nulo.");
            }
            this.profesorDAO = profesorDAO;
        }

        public Profesor obtenerOCrearPorTexto(String textoIngresado) throws PersistenciaException {
            if (textoIngresado == null || textoIngresado.isBlank()) {
                return null;
            }

            String limpio = textoIngresado.trim();

            Profesor existentePorRut = profesorDAO.buscarPorRut(limpio);
            if (existentePorRut != null) {
                return existentePorRut;
            }

            Profesor existentePorNombre = profesorDAO.buscarPorNombre(limpio);
            if (existentePorNombre != null) {
                return existentePorNombre;
            }

            String rutGenerado = "S-RUT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            Profesor nuevo = new Profesor(rutGenerado, limpio, TELEFONO_POR_DEFECTO, MODALIDAD_POR_DEFECTO);
            profesorDAO.insertar(nuevo);
            return nuevo;
        }
    }
}