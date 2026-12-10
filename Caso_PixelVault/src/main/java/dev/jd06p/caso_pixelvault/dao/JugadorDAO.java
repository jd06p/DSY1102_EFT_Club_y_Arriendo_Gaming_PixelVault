package dev.jd06p.caso_pixelvault.dao;

import dev.jd06p.caso_pixelvault.model.Jugador;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface JugadorDAO {

    List<Jugador> listarTodos();
    Optional<Jugador> buscarPorRut(String rut);
    Optional<Jugador> buscarPorNickname(String nickname);
    void insertar(Jugador jugador);
    void insertar(Jugador jugador, Connection con)
            throws SQLException;

    boolean bloquearPorRut(String rut, Connection con)
            throws SQLException;
}