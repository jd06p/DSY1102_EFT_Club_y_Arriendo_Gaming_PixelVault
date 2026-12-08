package dev.jd06p.caso_pixelvault.dao;

import dev.jd06p.caso_pixelvault.model.Jugador;
import dev.jd06p.caso_pixelvault.model.PrestamoVideojuego;
import dev.jd06p.caso_pixelvault.model.PrestamoFisico;
import dev.jd06p.caso_pixelvault.model.PaseDigital;

import java.sql.ResultSet;
import java.sql.SQLException;

public class PrestamoMapper {

    public static PrestamoVideojuego mapear(
            ResultSet rs, Jugador jugador) throws SQLException {
        String codigo = rs.getString("codigo");
        String tipo = rs.getString("tipo");
        String tituloJuego = rs.getString("titulo_juego");
        String plataforma = rs.getString("plataforma");
        String clasificacionEdad = rs.getString("clasificacion_edad");
        int tarifaBase = rs.getInt("tarifa_base");
        String estado = rs.getString("estado");

        if ("FISICO".equals(tipo)) {

            String estadoDisco = rs.getString("estado_disco");
            int diasArriendo = rs.getInt("dias_arriendo");

            return new PrestamoFisico(
                    codigo,
                    tituloJuego,
                    plataforma,
                    clasificacionEdad,
                    tarifaBase,
                    estado,
                    jugador,
                    estadoDisco,
                    diasArriendo
            );

        } else if ("DIGITAL".equals(tipo)) {

            String regionCuenta = rs.getString("region_cuenta");
            int horasAcceso = rs.getInt("horas_acceso");

            return new PaseDigital(
                    codigo,
                    tituloJuego,
                    plataforma,
                    clasificacionEdad,
                    tarifaBase,
                    estado,
                    jugador,
                    regionCuenta,
                    horasAcceso
            );

        } else {
            throw new PersistenciaException("Tipo de prestamo desconocido");
        }
    }

}