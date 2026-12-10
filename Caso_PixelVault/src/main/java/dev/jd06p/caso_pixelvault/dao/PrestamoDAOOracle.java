package dev.jd06p.caso_pixelvault.dao;

import dev.jd06p.caso_pixelvault.database.DatabaseConnection;
import dev.jd06p.caso_pixelvault.model.Jugador;
import dev.jd06p.caso_pixelvault.model.PrestamoVideojuego;
import dev.jd06p.caso_pixelvault.model.PrestamoFisico;
import dev.jd06p.caso_pixelvault.model.PaseDigital;
import java.sql.Types;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PrestamoDAOOracle implements PrestamoDAO {


    @Override
    public List<PrestamoVideojuego> listarTodos() {

        List<PrestamoVideojuego> prestamos = new ArrayList<>();

        String sql = "SELECT p.*, j.rut, j.nickname, j.correo, " +
                "j.nivel_membresia " +
                "FROM prestamo p " +
                "INNER JOIN jugador j ON p.jugador_rut = j.rut " +
                "ORDER BY p.codigo";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Jugador jugador = JugadorMapper.mapear(rs);

                PrestamoVideojuego prestamo = PrestamoMapper.mapear(rs, jugador);

                prestamos.add(prestamo);
            }

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Error al listar los prestamos", e);
        }

        return prestamos;
    }


    @Override
    public Optional<PrestamoVideojuego> buscarPorCodigo(String codigo) {

        try (Connection con = DatabaseConnection.getConnection()) {

            return buscarPorCodigo(codigo, con);

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Error al buscar prestamo por codigo", e);
        }
    }

    @Override
    public Optional<PrestamoVideojuego> buscarPorCodigo(
            String codigo, Connection con) throws SQLException {

        String sql = "SELECT p.*, j.rut, j.nickname, j.correo, " +
                "j.nivel_membresia " +
                "FROM prestamo p " +
                "INNER JOIN jugador j ON p.jugador_rut = j.rut " +
                "WHERE p.codigo = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, codigo);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    Jugador jugador = JugadorMapper.mapear(rs);

                    PrestamoVideojuego prestamo =
                            PrestamoMapper.mapear(rs, jugador);

                    return Optional.of(prestamo);
                }
            }
        }

        return Optional.empty();
    }


    @Override
    public void insertar(PrestamoVideojuego prestamo) {

        try (Connection con = DatabaseConnection.getConnection()) {

            insertar(prestamo, con);

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Error al insertar el prestamo", e);
        }
    }


    @Override
    public void insertar(PrestamoVideojuego prestamo, Connection con)
            throws SQLException {

        String sql = "INSERT INTO prestamo " +
                "(codigo, tipo, titulo_juego, plataforma, " +
                "clasificacion_edad, tarifa_base, estado, jugador_rut, " +
                "estado_disco, dias_arriendo, region_cuenta, horas_acceso) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, prestamo.getCodigo());
            ps.setString(3, prestamo.getTituloJuego());
            ps.setString(4, prestamo.getPlataforma());
            ps.setString(5, prestamo.getClasificacionEdad());
            ps.setInt(6, prestamo.getTarifaBase());
            ps.setString(7, prestamo.getEstado());
            ps.setString(8, prestamo.getJugador().getRut());

            if (prestamo instanceof PrestamoFisico) {

                PrestamoFisico fisico = (PrestamoFisico) prestamo;

                ps.setString(2, "FISICO");
                ps.setString(9, fisico.getEstadoDisco());
                ps.setInt(10, fisico.getDiasArriendo());

                ps.setNull(11, Types.VARCHAR);
                ps.setNull(12, Types.NUMERIC);

            } else if (prestamo instanceof PaseDigital) {

                PaseDigital digital = (PaseDigital) prestamo;

                ps.setString(2, "DIGITAL");

                ps.setNull(9, Types.VARCHAR);
                ps.setNull(10, Types.NUMERIC);

                ps.setString(11, digital.getRegionCuenta());
                ps.setInt(12, digital.getHorasAcceso());

            } else {
                throw new PersistenciaException(
                        "Tipo de prestamo desconocido");
            }

            int filasAfectadas = ps.executeUpdate();

            if (filasAfectadas != 1) {
                throw new PersistenciaException(
                        "No se pudo insertar el prestamo");
            }
        }
    }


    @Override
    public boolean actualizar(PrestamoVideojuego prestamo) {

        try (Connection con = DatabaseConnection.getConnection()) {

            return actualizar(prestamo, con);

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Error al actualizar el prestamo", e);
        }
    }

    @Override
    public boolean actualizar(
            PrestamoVideojuego prestamo, Connection con)
            throws SQLException {

        String sql = "UPDATE prestamo SET " +
                "tipo = ?, titulo_juego = ?, plataforma = ?, " +
                "clasificacion_edad = ?, tarifa_base = ?, " +
                "estado = ?, jugador_rut = ?, estado_disco = ?, " +
                "dias_arriendo = ?, region_cuenta = ?, " +
                "horas_acceso = ? WHERE codigo = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(2, prestamo.getTituloJuego());
            ps.setString(3, prestamo.getPlataforma());
            ps.setString(4, prestamo.getClasificacionEdad());
            ps.setInt(5, prestamo.getTarifaBase());
            ps.setString(6, prestamo.getEstado());
            ps.setString(7, prestamo.getJugador().getRut());
            ps.setString(12, prestamo.getCodigo());

            if (prestamo instanceof PrestamoFisico) {

                PrestamoFisico fisico = (PrestamoFisico) prestamo;

                ps.setString(1, "FISICO");
                ps.setString(8, fisico.getEstadoDisco());
                ps.setInt(9, fisico.getDiasArriendo());

                ps.setNull(10, Types.VARCHAR);
                ps.setNull(11, Types.NUMERIC);

            } else if (prestamo instanceof PaseDigital) {

                PaseDigital digital = (PaseDigital) prestamo;

                ps.setString(1, "DIGITAL");

                ps.setNull(8, Types.VARCHAR);
                ps.setNull(9, Types.NUMERIC);

                ps.setString(10, digital.getRegionCuenta());
                ps.setInt(11, digital.getHorasAcceso());

            } else {
                throw new PersistenciaException(
                        "Tipo de prestamo desconocido");
            }

            int filasAfectadas = ps.executeUpdate();

            return filasAfectadas == 1;
        }
    }

    @Override
    public boolean eliminar(String codigo) {

        String sql = "DELETE FROM prestamo WHERE codigo = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            int filasAfectadas = ps.executeUpdate();
            return filasAfectadas == 1;

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Error al eliminar el prestamo", e);
        }
    }


    /**
     * Esto genera un identificador con formato JUE-NNNN.
     * la secuencia de Oracle tiene MAXVALUE 9999 y NOCYCLE.
     * una vez agotada, Oracle genera una SQLException,
     * que se encapsula en PersistenciaException.
     */

    @Override
    public String generarCodigo() {

        String sql = "SELECT 'JUE-' || " +
                "LPAD(seq_prestamo.NEXTVAL, 4, '0') AS codigo " +
                "FROM dual";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getString("codigo");

            }

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Error al generar el codigo del prestamo", e);
        }

        throw new PersistenciaException(
                "No se pudo generar el codigo del prestamo");
    }


    @Override
    public int contarPrestamosActivos(String rut) {

        try (Connection con = DatabaseConnection.getConnection()) {

            return contarPrestamosActivos(rut, con);

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Error al contar los prestamos activos", e);
        }
    }

    @Override
    public int contarPrestamosActivos(String rut, Connection con)
            throws SQLException {

        String sql = "SELECT COUNT(*) AS total " +
                "FROM prestamo " +
                "WHERE jugador_rut = ? " +
                "AND estado IN ('RESERVADO', 'EN_USO')";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, rut);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt("total");
                }
            }
        }

        throw new PersistenciaException(
                "No se pudo obtener la cantidad de prestamos activos");
    }

    @Override
    public boolean bloquearPorCodigo(String codigo, Connection con)
            throws SQLException {

        String sql = "SELECT codigo FROM prestamo " +
                "WHERE codigo = ? FOR UPDATE WAIT 5";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, codigo);

            try (ResultSet rs = ps.executeQuery()) {

                return rs.next();
            }
        }
    }


}