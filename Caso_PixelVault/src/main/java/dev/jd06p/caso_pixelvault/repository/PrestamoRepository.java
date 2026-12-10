package dev.jd06p.caso_pixelvault.repository;

import dev.jd06p.caso_pixelvault.dao.PrestamoDAO;
import dev.jd06p.caso_pixelvault.dao.PrestamoDAOOracle;
import dev.jd06p.caso_pixelvault.model.PrestamoVideojuego;
import dev.jd06p.caso_pixelvault.dao.JugadorDAO;
import dev.jd06p.caso_pixelvault.dao.JugadorDAOOracle;
import dev.jd06p.caso_pixelvault.dao.PersistenciaException;
import dev.jd06p.caso_pixelvault.database.DatabaseConnection;
import dev.jd06p.caso_pixelvault.model.Jugador;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class PrestamoRepository {

    private final PrestamoDAO dao;

    private final JugadorRepository jugadorRepository =
            new JugadorRepository();

    private final JugadorDAO jugadorDAO =
            new JugadorDAOOracle();

    public PrestamoRepository(PrestamoDAO dao) {
        this.dao = dao;
    }

    public PrestamoRepository() {
        this(new PrestamoDAOOracle());
    }

    public List<PrestamoVideojuego> listarTodos() {
        return dao.listarTodos();
    }

    public Optional<PrestamoVideojuego> buscarPorCodigo(String codigo){
        return dao.buscarPorCodigo(codigo);
    }

    public String generarCodigo(){
        return dao.generarCodigo();
    }

    public int contarPrestamosActivos(String rut){
        return dao.contarPrestamosActivos(rut);
    }


    private boolean esActivo(PrestamoVideojuego prestamo) {


        return "RESERVADO".equals(prestamo.getEstado()) ||
                "EN_USO".equals(prestamo.getEstado());
    }


    public void insertar(PrestamoVideojuego prestamo) {

        if (prestamo == null) {
            throw new IllegalArgumentException(
                    "El prestamo no puede ser nulo");
        }

        if (dao.buscarPorCodigo(prestamo.getCodigo()).isPresent()) {
            throw new IllegalArgumentException(
                    "El codigo del prestamo ya se encuentra registrado");
        }

        String rut = prestamo.getJugador().getRut();

        try (Connection con = DatabaseConnection.getConnection()) {

            con.setAutoCommit(false);

            try {

                // Bloquear al jugador y verificar su existencia.
                if (!jugadorDAO.bloquearPorRut(rut, con)) {
                    throw new IllegalArgumentException(
                            "El jugador no se encuentra registrado");
                }

                // Validar la regla de negocio R2.
                if (esActivo(prestamo)) {

                    int prestamosActivos =
                            dao.contarPrestamosActivos(rut, con);

                    if (prestamosActivos >= 4) {
                        throw new IllegalArgumentException(
                                "El jugador ya tiene el maximo de 4 prestamos activos");
                    }
                }

                dao.insertar(prestamo, con);

                con.commit();

            } catch (SQLException | RuntimeException e) {

                try {
                    con.rollback();
                } catch (SQLException errorRollback) {
                    e.addSuppressed(errorRollback);
                }

                if (e instanceof IllegalArgumentException) {
                    throw (IllegalArgumentException) e;
                }

                throw new PersistenciaException(
                        "Error al registrar el prestamo: "
                                + e.getMessage(), e);
            }

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Error en la conexion transaccional: "
                            + e.getMessage(), e);
        }
    }

    public void insertarConJugadorNuevo(PrestamoVideojuego prestamo) {

        if (prestamo == null) {
            throw new IllegalArgumentException(
                    "El prestamo no puede ser nulo");
        }

        Jugador jugador = prestamo.getJugador();

        if (jugador == null) {
            throw new IllegalArgumentException(
                    "El jugador no puede ser nulo");
        }

        if (jugadorDAO.buscarPorRut(jugador.getRut()).isPresent()) {
            throw new IllegalArgumentException(
                    "El RUT ya se encuentra registrado");
        }

        if (jugadorDAO.buscarPorNickname(jugador.getNickname()).isPresent()) {
            throw new IllegalArgumentException(
                    "El nickname ya se encuentra registrado");
        }

        if (dao.buscarPorCodigo(prestamo.getCodigo()).isPresent()) {
            throw new IllegalArgumentException(
                    "El codigo del prestamo ya se encuentra registrado");
        }

        // Iniciar la transaccion.
        try (Connection con = DatabaseConnection.getConnection()) {

            con.setAutoCommit(false);

            try {

                jugadorDAO.insertar(jugador, con);

                dao.insertar(prestamo, con);

                con.commit();

            } catch (SQLException | RuntimeException e) {

                try {
                    con.rollback();
                } catch (SQLException errorRollback) {
                    e.addSuppressed(errorRollback);
                }

                throw new PersistenciaException(
                        "Error al registrar el jugador y su prestamo: "
                                + e.getMessage(), e);
            }

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Error en la conexion transaccional", e);
        }
    }




    public boolean actualizar(PrestamoVideojuego prestamo) {

        if (prestamo == null) {
            throw new IllegalArgumentException(
                    "El prestamo no puede ser nulo");
        }

        try (Connection con = DatabaseConnection.getConnection()) {

            con.setAutoCommit(false);

            try {
                if (!dao.bloquearPorCodigo(prestamo.getCodigo(), con)) {
                    con.rollback();
                    return false;
                }
                Optional<PrestamoVideojuego> prestamoExistente =
                        dao.buscarPorCodigo(prestamo.getCodigo(), con);

                if (prestamoExistente.isEmpty()) {
                    con.rollback();
                    return false;
                }
                PrestamoVideojuego prestamoAnterior =
                        prestamoExistente.get();

                String rutAnterior =
                        prestamoAnterior.getJugador().getRut();

                String rutNuevo =
                        prestamo.getJugador().getRut();


                if (!jugadorDAO.bloquearPorRut(rutNuevo, con)) {
                    throw new IllegalArgumentException(
                            "El jugador no se encuentra registrado");
                }

                boolean eraActivo = esActivo(prestamoAnterior);
                boolean seraActivo = esActivo(prestamo);
                boolean mismoJugador = rutAnterior.equals(rutNuevo);


                if (seraActivo && (!eraActivo || !mismoJugador)) {

                    int prestamosActivos =
                            dao.contarPrestamosActivos(rutNuevo, con);

                    if (prestamosActivos >= 4) {
                        throw new IllegalArgumentException(
                                "El jugador ya tiene el maximo de 4 prestamos activos");
                    }
                }

                boolean actualizado = dao.actualizar(prestamo, con);

                if (!actualizado) {
                    con.rollback();
                    return false;
                }
                con.commit();

                return true;

            } catch (SQLException | RuntimeException e) {

                try {
                    con.rollback();
                } catch (SQLException errorRollback) {
                    e.addSuppressed(errorRollback);
                }

                if (e instanceof IllegalArgumentException) {
                    throw (IllegalArgumentException) e;
                }
                throw new PersistenciaException(
                        "Error al actualizar el prestamo: "
                                + e.getMessage(), e);
            }

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Error en la conexion transaccional: "
                            + e.getMessage(), e);
        }
    }


    public boolean eliminar(String codigo) {

        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException(
                    "El codigo del prestamo no puede estar vacio");
        }

        return dao.eliminar(codigo);
    }




}