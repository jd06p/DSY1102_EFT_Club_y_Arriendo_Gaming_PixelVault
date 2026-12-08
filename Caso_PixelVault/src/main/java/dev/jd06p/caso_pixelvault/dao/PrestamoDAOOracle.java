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

                String rut = rs.getString("rut");
                String nickname = rs.getString("nickname");
                String correo = rs.getString("correo");
                String nivelMembresia = rs.getString("nivel_membresia");

                Jugador jugador = new Jugador(
                        rut, nickname, correo, nivelMembresia
                );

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

        String sql = "SELECT p.*, j.rut, j.nickname, j.correo, " +
                "j.nivel_membresia " +
                "FROM prestamo p " +
                "INNER JOIN jugador j ON p.jugador_rut = j.rut " +
                "WHERE p.codigo = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, codigo);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    String rut = rs.getString("rut");
                    String nickname = rs.getString("nickname");
                    String correo = rs.getString("correo");
                    String nivelMembresia = rs.getString("nivel_membresia");

                    Jugador jugador = new Jugador(
                            rut, nickname, correo, nivelMembresia
                    );

                    PrestamoVideojuego prestamo = PrestamoMapper.mapear(rs, jugador);

                    return Optional.of(prestamo);

                }
            }

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Error al buscar prestamo por codigo", e);
        }

        return Optional.empty();
    }


    @Override
    public void insertar(PrestamoVideojuego prestamo) {

        String sql = "INSERT INTO prestamo " +
                "(codigo, tipo, titulo_juego, plataforma, " +
                "clasificacion_edad, tarifa_base, estado, jugador_rut, " +
                "estado_disco, dias_arriendo, region_cuenta, horas_acceso) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";


        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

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
                throw new PersistenciaException("Tipo de prestamo desconocido");
            }

            int filasAfectadas = ps.executeUpdate();

            if (filasAfectadas != 1) {
                throw new PersistenciaException("No se pudo insertar el prestamo");
            }

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Error al insertar el prestamo", e);
        }

    }


    @Override
    public boolean actualizar(PrestamoVideojuego prestamo) {

        String sql = "UPDATE prestamo SET " +
                "tipo = ?, titulo_juego = ?, plataforma = ?, " +
                "clasificacion_edad = ?, tarifa_base = ?, " +
                "estado = ?, jugador_rut = ?, estado_disco = ?, " +
                "dias_arriendo = ?, region_cuenta = ?, " +
                "horas_acceso = ? WHERE codigo = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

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
                throw new PersistenciaException("Tipo de prestamo desconocido");
            }

            int filasAfectadas = ps.executeUpdate();
            return filasAfectadas == 1;

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Error al actualizar el prestamo", e);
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

        String sql = "SELECT COUNT(*) AS total " +
                "FROM prestamo " +
                "WHERE jugador_rut = ? " +
                "AND estado IN ('RESERVADO', 'EN_USO')";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, rut);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt("total");

                }
            }

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Error al contar los prestamos activos", e);
        }

        throw new PersistenciaException(
                "No se pudo obtener la cantidad de prestamos activos");
    }


}