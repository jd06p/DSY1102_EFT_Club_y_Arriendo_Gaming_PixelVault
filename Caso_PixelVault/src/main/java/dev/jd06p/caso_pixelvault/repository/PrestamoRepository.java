package dev.jd06p.caso_pixelvault.repository;

import dev.jd06p.caso_pixelvault.dao.PrestamoDAO;
import dev.jd06p.caso_pixelvault.dao.PrestamoDAOOracle;
import dev.jd06p.caso_pixelvault.model.PrestamoVideojuego;

import java.util.List;
import java.util.Optional;

public class PrestamoRepository {

    private final PrestamoDAO dao;

    private final JugadorRepository jugadorRepository =
            new JugadorRepository();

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
        if (jugadorRepository.buscarPorRut(rut).isEmpty()) {
            throw new IllegalArgumentException(
                    "El jugador no se encuentra registrado");
        }

        //aca implemento la regla de negocio del profe
        if (esActivo(prestamo)) {
            int prestamosActivos = dao.contarPrestamosActivos(rut);
            if (prestamosActivos>= 4) {
                throw new IllegalArgumentException(
                        "El jugador ya tiene el maximo de 4 prestamos activos");
            }
        }

        dao.insertar(prestamo);
    }


    public boolean actualizar(PrestamoVideojuego prestamo) {

        if (prestamo == null) {
            throw new IllegalArgumentException(
                    "El prestamo no puede ser nulo");
        }
        Optional<PrestamoVideojuego> prestamoExistente =
                dao.buscarPorCodigo(prestamo.getCodigo());
        if (prestamoExistente.isEmpty()) {
            return false;
        }
        PrestamoVideojuego prestamoAnterior =
                prestamoExistente.get();

        String rutAnterior = prestamoAnterior.getJugador().getRut();
        String rutNuevo = prestamo.getJugador().getRut();

        if (jugadorRepository.buscarPorRut(rutNuevo).isEmpty()) {
            throw new IllegalArgumentException("El jugador no se encuentra registrado");
        }

        boolean eraActivo = esActivo(prestamoAnterior);
        boolean seraActivo = esActivo(prestamo);
        boolean mismoJugador = rutAnterior.equals(rutNuevo);

        if (seraActivo && (!eraActivo || !mismoJugador)) {

            int prestamosActivos =
                    dao.contarPrestamosActivos(rutNuevo);

            if (prestamosActivos >= 4) {
                throw new IllegalArgumentException(
                        "El jugador ya tiene el maximo de 4 prestamos activos");
            }
        }
        return dao.actualizar(prestamo);
    }


    public boolean eliminar(String codigo) {

        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException(
                    "El codigo del prestamo no puede estar vacio");
        }

        return dao.eliminar(codigo);
    }


}