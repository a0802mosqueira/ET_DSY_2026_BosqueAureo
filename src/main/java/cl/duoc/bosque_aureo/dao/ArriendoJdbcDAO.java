package cl.duoc.bosque_aureo.dao;

import cl.duoc.bosque_aureo.conexion.ConexionBD;
import cl.duoc.bosque_aureo.model.Arriendo;
import cl.duoc.bosque_aureo.model.SalaChica;
import cl.duoc.bosque_aureo.model.SalaGrande;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class ArriendoJdbcDAO implements ArriendoDAO {

    private static final int TIPO_SALA_GRANDE = 1;
    private static final int TIPO_SALA_CHICA = 2;

    @Override
    public ArrayList<Arriendo> listarTodos() throws PersistenciaException {
        String sql = "SELECT * FROM arriendo ORDER BY id";
        ArrayList<Arriendo> arriendos = new ArrayList<>();

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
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
                arriendos.add(arriendo);
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron cargar los arriendos desde la base de datos.", e);
        }

        return arriendos;
    }

    @Override
    public Arriendo buscarPorCodigo(String codigo) throws PersistenciaException {
        String sql = "SELECT * FROM arriendo WHERE codigo = ?";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, codigo);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int tipo = rs.getInt("id_tipo");
                    String estado = rs.getString("estado");
                    int horaInicio = rs.getInt("hora_inicio");
                    int cantidadHoras = rs.getInt("cantidad_horas");
                    int cantidadPersonas = rs.getInt("cantidad_personas");

                    Arriendo arriendo;
                    if (tipo == TIPO_SALA_GRANDE) {
                        arriendo = new SalaGrande(
                                rs.getString("codigo"),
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
                                rs.getString("codigo"),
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
                    return arriendo;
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
                "cantidad_personas, tipo_actividad, modalidad, numero_plan_mensual, tipo_uso, usa_plan_mensual) " +
                "VALUES(?,?,?,?,?,?,?,?,?,?,?)";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(2, arriendo.getCodigo());
            ps.setString(3, arriendo.getEstado());
            ps.setInt(4, arriendo.getHoraInicio());
            ps.setInt(5, arriendo.getCantidadHoras());

            if (SalaGrande.TIPO.equals(arriendo.getTipo())) {
                SalaGrande salaGrande = (SalaGrande) arriendo;
                ps.setInt(1, TIPO_SALA_GRANDE);
                ps.setInt(6, salaGrande.getCantidadPersonas());
                ps.setString(7, salaGrande.getTipoActividad());
                ps.setString(8, salaGrande.getModalidad());
                ps.setInt(9, salaGrande.getNumeroPlanMensual());
                ps.setNull(10, Types.VARCHAR);
                ps.setInt(11, 0);
            } else if (SalaChica.TIPO.equals(arriendo.getTipo())) {
                SalaChica salaChica = (SalaChica) arriendo;
                ps.setInt(1, TIPO_SALA_CHICA);
                ps.setInt(6, salaChica.getCantidadPersonas());
                ps.setNull(7, Types.VARCHAR);
                ps.setNull(8, Types.VARCHAR);
                ps.setNull(9, Types.INTEGER);
                ps.setString(10, salaChica.getTipoUso());
                ps.setInt(11, salaChica.isUsaPlanMensual() ? 1 : 0);
            } else {
                throw new SQLException("Tipo de arriendo desconocido.");
            }

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo registrar el arriendo en la base de datos.", e);
        }
    }

    @Override
    public void actualizar(Arriendo arriendo) throws PersistenciaException {
        String sql = "UPDATE arriendo SET id_tipo = ?, estado = ?, hora_inicio = ?, cantidad_horas = ?, " +
                "cantidad_personas = ?, tipo_actividad = ?, modalidad = ?, numero_plan_mensual = ?, " +
                "tipo_uso = ?, usa_plan_mensual = ? WHERE codigo = ?";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(2, arriendo.getEstado());
            ps.setInt(3, arriendo.getHoraInicio());
            ps.setInt(4, arriendo.getCantidadHoras());

            if (SalaGrande.TIPO.equals(arriendo.getTipo())) {
                SalaGrande salaGrande = (SalaGrande) arriendo;
                ps.setInt(1, TIPO_SALA_GRANDE);
                ps.setInt(5, salaGrande.getCantidadPersonas());
                ps.setString(6, salaGrande.getTipoActividad());
                ps.setString(7, salaGrande.getModalidad());
                ps.setInt(8, salaGrande.getNumeroPlanMensual());
                ps.setNull(9, Types.VARCHAR);
                ps.setInt(10, 0);
            } else if (SalaChica.TIPO.equals(arriendo.getTipo())) {
                SalaChica salaChica = (SalaChica) arriendo;
                ps.setInt(1, TIPO_SALA_CHICA);
                ps.setInt(5, salaChica.getCantidadPersonas());
                ps.setNull(6, Types.VARCHAR);
                ps.setNull(7, Types.VARCHAR);
                ps.setNull(8, Types.INTEGER);
                ps.setString(9, salaChica.getTipoUso());
                ps.setInt(10, salaChica.isUsaPlanMensual() ? 1 : 0);
            } else {
                throw new SQLException("Tipo de arriendo desconocido.");
            }

            ps.setString(11, arriendo.getCodigo());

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
}