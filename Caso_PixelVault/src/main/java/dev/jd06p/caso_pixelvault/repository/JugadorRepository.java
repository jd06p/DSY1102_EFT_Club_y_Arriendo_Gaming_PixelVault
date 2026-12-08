package dev.jd06p.caso_pixelvault.repository;

import dev.jd06p.caso_pixelvault.dao.JugadorDAO;
import dev.jd06p.caso_pixelvault.dao.JugadorDAOOracle;
import dev.jd06p.caso_pixelvault.model.Jugador;

import java.util.List;
import java.util.Optional;

public class JugadorRepository {

    private final JugadorDAO dao;

    public JugadorRepository(JugadorDAO dao) {
        this.dao = dao;
    }

    public JugadorRepository() {
        this(new JugadorDAOOracle());
    }

    public List<Jugador> listarTodos() {
        return dao.listarTodos();
    }

    public Optional<Jugador> buscarPorRut(String rut){
        return dao.buscarPorRut(rut);
    }

    public Optional<Jugador> buscarPorNickname(String nickname){
        return dao.buscarPorNickname(nickname);
    }

    public void insertar(Jugador jugador) {

        if (jugador == null) {
            throw new IllegalArgumentException(
                    "El jugador no puede ser nulo");
        }

        if (dao.buscarPorRut(jugador.getRut()).isPresent()) {
            throw new IllegalArgumentException(
                    "El RUT ya se encuentra registrado");
        }

        if (dao.buscarPorNickname(jugador.getNickname()).isPresent()) {
            throw new IllegalArgumentException(
                    "El nickname ya se encuentra registrado");
        }

        dao.insertar(jugador);
    }


}