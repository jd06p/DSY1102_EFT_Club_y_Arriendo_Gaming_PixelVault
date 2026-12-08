package dev.jd06p.caso_pixelvault.dao;

import dev.jd06p.caso_pixelvault.model.Jugador;

import java.sql.ResultSet;
import java.sql.SQLException;

public class JugadorMapper {

    public static Jugador mapear(ResultSet rs) throws SQLException {

        String rut = rs.getString("rut");
        String nickname = rs.getString("nickname");
        String correo = rs.getString("correo");
        String nivelMembresia = rs.getString("nivel_membresia");

        return new Jugador(
                rut,
                nickname,
                correo,
                nivelMembresia
        );
    }
}