package cl.duoc.bosque_aureo.dao;

import cl.duoc.bosque_aureo.conexion.ConexionBD;
import cl.duoc.bosque_aureo.model.Profesor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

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
}