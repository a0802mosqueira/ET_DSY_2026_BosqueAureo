package cl.duoc.bosque_aureo.dao;

import cl.duoc.bosque_aureo.conexion.ConexionBD;
import cl.duoc.bosque_aureo.model.Arriendo;
import cl.duoc.bosque_aureo.model.Profesor;
import cl.duoc.bosque_aureo.model.SalaChica;
import cl.duoc.bosque_aureo.model.SalaGrande;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;

public class ArriendoJdbcDAO implements ArriendoDAO {

    private static final int TIPO_SALA_GRANDE = 1;
    private static final int TIPO_SALA_CHICA = 2;

    @Override
    public ArrayList<Arriendo> listarTodos() throws PersistenciaException {
        String sql = "SELECT a.*, p.rut AS profesor_rut, p.nombre_completo AS profesor_nombre, " +
                "p.telefono AS profesor_telefono, p.modalidad_pago AS profesor_modalidad " +
                "FROM arriendo a " +
                "LEFT JOIN profesor p ON a.id_profesor = p.id " +
                "ORDER BY a.id";
        ArrayList<Arriendo> arriendos = new ArrayList<>();

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                arriendos.add(mapearArriendo(rs));
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron cargar los arriendos desde la base de datos.", e);
        }

        return arriendos;
    }

    @Override
    public Arriendo buscarPorCodigo(String codigo) throws PersistenciaException {
        String sql = "SELECT a.*, p.rut AS profesor_rut, p.nombre_completo AS profesor_nombre, " +
                "p.telefono AS profesor_telefono, p.modalidad_pago AS profesor_modalidad " +
                "FROM arriendo a " +
                "LEFT JOIN profesor p ON a.id_profesor = p.id " +
                "WHERE a.codigo = ?";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, codigo);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearArriendo(rs);
                }
                return null;
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo buscar el arriendo en la base de datos.", e);
        }
    }

    @Override
    public void insertar(Arriendo arriendo) throws PersistenciaException {
        String sql = "INSERT INTO arriendo(id_tipo, codigo, estado, hora_inicio, cantidad_horas, " +
                "cantidad_personas, tipo_actividad, modalidad, numero_plan_mensual, tipo_uso, " +
                "usa_plan_mensual, id_profesor) " +
                "VALUES(?,?,?,?,?,?,?,?,?,?,?,?)";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            asignarParametrosComunesYTipo(ps, arriendo, true);

            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se pudo registrar el arriendo en la base de datos.");
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo registrar el arriendo en la base de datos.", e);
        }
    }

    @Override
    public void actualizar(Arriendo arriendo) throws PersistenciaException {
        String sql = "UPDATE arriendo SET id_tipo = ?, estado = ?, hora_inicio = ?, cantidad_horas = ?, " +
                "cantidad_personas = ?, tipo_actividad = ?, modalidad = ?, numero_plan_mensual = ?, " +
                "tipo_uso = ?, usa_plan_mensual = ?, id_profesor = ? WHERE codigo = ?";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            asignarParametrosComunesYTipo(ps, arriendo, false);
            ps.setString(12, arriendo.getCodigo());

            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se pudo actualizar el arriendo, el registro ya no existe.");
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo actualizar el arriendo en la base de datos.", e);
        }
    }

    @Override
    public void eliminarPorCodigo(String codigo) throws PersistenciaException {
        String sql = "DELETE FROM arriendo WHERE codigo = ?";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, codigo);

            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se pudo eliminar el arriendo, el registro ya no existe.");
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo eliminar el arriendo en la base de datos.", e);
        }
    }

    private void asignarParametrosComunesYTipo(PreparedStatement ps, Arriendo arriendo, boolean incluirCodigo)
            throws SQLException {
        int idx = 1;

        int idTipo;
        if (SalaGrande.TIPO.equals(arriendo.getTipo())) {
            idTipo = TIPO_SALA_GRANDE;
        } else if (SalaChica.TIPO.equals(arriendo.getTipo())) {
            idTipo = TIPO_SALA_CHICA;
        } else {
            throw new SQLException("Tipo de arriendo desconocido.");
        }

        ps.setInt(idx++, idTipo);

        if (incluirCodigo) {
            ps.setString(idx++, arriendo.getCodigo());
        }

        ps.setString(idx++, arriendo.getEstado());
        ps.setInt(idx++, arriendo.getHoraInicio());
        ps.setInt(idx++, arriendo.getCantidadHoras());

        if (arriendo instanceof SalaGrande) {
            SalaGrande salaGrande = (SalaGrande) arriendo;
            ps.setInt(idx++, salaGrande.getCantidadPersonas());
            ps.setString(idx++, salaGrande.getTipoActividad());
            ps.setString(idx++, salaGrande.getModalidad());
            ps.setInt(idx++, salaGrande.getNumeroPlanMensual());
            ps.setNull(idx++, Types.VARCHAR);
            ps.setInt(idx++, 0);
        } else if (arriendo instanceof SalaChica) {
            SalaChica salaChica = (SalaChica) arriendo;
            ps.setInt(idx++, salaChica.getCantidadPersonas());
            ps.setNull(idx++, Types.VARCHAR);
            ps.setNull(idx++, Types.VARCHAR);
            ps.setNull(idx++, Types.INTEGER);
            ps.setString(idx++, salaChica.getTipoUso());
            ps.setInt(idx++, salaChica.isUsaPlanMensual() ? 1 : 0);
        } else {
            throw new SQLException("Tipo de arriendo desconocido.");
        }

        if (arriendo.getProfesor() != null && arriendo.getProfesor().getId() > 0) {
            ps.setInt(idx, arriendo.getProfesor().getId());
        } else {
            ps.setNull(idx, Types.INTEGER);
        }
    }

    private Arriendo mapearArriendo(ResultSet rs) throws SQLException {
        int tipo = rs.getInt("id_tipo");
        String codigo = rs.getString("codigo");
        String estado = rs.getString("estado");
        int horaInicio = rs.getInt("hora_inicio");
        int cantidadHoras = rs.getInt("cantidad_horas");
        int cantidadPersonas = rs.getInt("cantidad_personas");

        Arriendo arriendo;
        if (tipo == TIPO_SALA_GRANDE) {
            arriendo = new SalaGrande(
                    codigo,
                    estado,
                    horaInicio,
                    cantidadHoras,
                    rs.getString("tipo_actividad"),
                    cantidadPersonas,
                    rs.getString("modalidad"),
                    rs.getInt("numero_plan_mensual")
            );
        } else if (tipo == TIPO_SALA_CHICA) {
            arriendo = new SalaChica(
                    codigo,
                    estado,
                    horaInicio,
                    cantidadHoras,
                    rs.getString("tipo_uso"),
                    cantidadPersonas,
                    rs.getBoolean("usa_plan_mensual")
            );
        } else {
            throw new SQLException("Tipo de sala desconocido.");
        }

        arriendo.setId(rs.getInt("id"));

        int idProfesor = rs.getInt("id_profesor");
        if (!rs.wasNull()) {
            Profesor profesor = new Profesor(
                    idProfesor,
                    rs.getString("profesor_rut"),
                    rs.getString("profesor_nombre"),
                    rs.getString("profesor_telefono"),
                    rs.getString("profesor_modalidad")
            );
            arriendo.setProfesor(profesor);
        }

        return arriendo;
    }
}