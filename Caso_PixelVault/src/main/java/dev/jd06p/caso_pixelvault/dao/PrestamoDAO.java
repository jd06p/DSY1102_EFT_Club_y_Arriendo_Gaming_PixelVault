package dev.jd06p.caso_pixelvault.dao;

import dev.jd06p.caso_pixelvault.model.PrestamoVideojuego;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface PrestamoDAO {

    List<PrestamoVideojuego> listarTodos();
    Optional<PrestamoVideojuego> buscarPorCodigo(String codigo);
    void insertar(PrestamoVideojuego prestamo);
    void insertar(PrestamoVideojuego prestamo, Connection con)
            throws SQLException;
    boolean actualizar(PrestamoVideojuego prestamo);
    boolean eliminar(String codigo);
    String generarCodigo();
    int contarPrestamosActivos(String rut);

    int contarPrestamosActivos(String rut, Connection con)
            throws SQLException;

    boolean bloquearPorCodigo(String codigo, Connection con)
            throws SQLException;

    Optional<PrestamoVideojuego> buscarPorCodigo(
            String codigo, Connection con)
            throws SQLException;

    boolean actualizar(
            PrestamoVideojuego prestamo, Connection con)
            throws SQLException;
}