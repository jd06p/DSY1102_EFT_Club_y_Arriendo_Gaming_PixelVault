package dev.jd06p.caso_pixelvault.dao;

import dev.jd06p.caso_pixelvault.database.DatabaseConnection;
import dev.jd06p.caso_pixelvault.model.Jugador;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JugadorDAOOracle implements JugadorDAO{


    @Override
    public List<Jugador> listarTodos(){

        List<Jugador>jugadores=new ArrayList<>();

        String sql="SELECT rut, nickname, correo, nivel_membresia "+
                "FROM jugador ORDER BY nickname";

        try(Connection con = DatabaseConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()){

            while (rs.next()) {

                String rut = rs.getString("rut");
                String nickname = rs.getString("nickname");
                String correo = rs.getString("correo");
                String nivelMembresia = rs.getString("nivel_membresia");

                Jugador jugador = new Jugador(rut, nickname, correo, nivelMembresia);
                jugadores.add(jugador);
            }


        }catch(SQLException e){
            throw new PersistenciaException("Error al listar jugadores",e);
        }
        return jugadores;
    }



    @Override
    public Optional<Jugador> buscarPorRut(String rut) {

        String sql = "SELECT rut, nickname, correo, nivel_membresia " +
                "FROM jugador WHERE rut = ?";

        try (Connection con = DatabaseConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)){

            ps.setString(1,rut);

            try(ResultSet rs = ps.executeQuery()){
                if(rs.next()){

                    String rutEncontrado = rs.getString("rut");
                    String nickname = rs.getString("nickname");
                    String correo = rs.getString("correo");
                    String nivelMembresia = rs.getString("nivel_membresia");

                    Jugador jugador = new Jugador(rutEncontrado, nickname, correo, nivelMembresia);
                    return(Optional.of(jugador));

                }

            }

        }catch(SQLException e){
            throw new PersistenciaException("Error al buscar jugador por RUT",e);
        }
        return Optional.empty();
    }


    @Override
    public Optional<Jugador> buscarPorNickname(String nickname){
        String sql = "SELECT rut, nickname, correo, nivel_membresia " +
                "FROM jugador WHERE nickname = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)){
            ps.setString(1,nickname);

            try(ResultSet rs = ps.executeQuery()){
                if(rs.next()){
                    String rut = rs.getString("rut");
                    String nicknameEncontrado = rs.getString("nickname");
                    String correo = rs.getString("correo");
                    String nivelMembresia = rs.getString("nivel_membresia");

                    Jugador jugador = new Jugador(rut, nicknameEncontrado, correo, nivelMembresia);
                    return Optional.of(jugador);
                }
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar el nickname del jugador ",e);
        }
        return Optional.empty();

    }


    @Override
    public void insertar(Jugador jugador) {

        String sql = "INSERT INTO jugador " +
                "(rut, nickname, correo, nivel_membresia) " +
                "VALUES (?, ?, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, jugador.getRut());
            ps.setString(2, jugador.getNickname());
            ps.setString(3, jugador.getCorreo());
            ps.setString(4, jugador.getNivelMembresia());

            int filasAfectadas = ps.executeUpdate();

            if (filasAfectadas != 1) {
                throw new PersistenciaException("No se pudo insertar el jugador");
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error al insertar el jugador", e);
        }
    }



}

