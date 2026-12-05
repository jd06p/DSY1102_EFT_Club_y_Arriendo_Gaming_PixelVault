package dev.jd06p.caso_pixelvault.model;

public class Jugador {

    private String rut;
    private String nickname;
    private String correo;
    private String nivelMembresia;

    public Jugador(String rut, String nickname, String correo, String nivelMembresia){
        setRut(rut);
        setNickname(nickname);
        setCorreo(correo);
        setNivelMembresia(nivelMembresia);
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        if (rut == null || rut.length() < 9 || rut.length() > 10
                || rut.charAt(rut.length() - 2) != '-') {

            throw new IllegalArgumentException(
                    "Formato RUT invalido. Ejemplo: 12345678-5"
            );
        }
        for (int i = 0; i < rut.length() - 2; i++) {
            if (rut.charAt(i) < '0' || rut.charAt(i) > '9') {
                throw new IllegalArgumentException(
                        "El RUT debe contener numeros antes del guion"
                );
            }
        }
        char dv = rut.charAt(rut.length() - 1);

        if ((dv < '0' || dv > '9') && dv != 'K' && dv != 'k') {
            throw new IllegalArgumentException(
                    "El digito verificador debe ser un numero o K"
            );
        }

        this.rut = rut.toUpperCase();
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        if(nickname==null||nickname.isBlank()||nickname.length()<3||nickname.length()>25){
            throw new IllegalArgumentException("El nickname no puede estar nulo o vacio y debe estar entre 3 y 25 caracteres");
        }
        this.nickname = nickname;
    }


    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        if(correo==null||correo.isBlank() || correo.length() < 5 || correo.length() > 100 || correo.indexOf("@") <= 0 || correo.lastIndexOf(".") <= correo.indexOf("@") + 1 || correo.endsWith(".") || correo.contains(" ") || correo.indexOf("@") != correo.lastIndexOf("@")){
            throw new IllegalArgumentException("El correo debe tener un formato valido y entre 5 y 100 caracteres");
        }
        this.correo=correo;
    }

    public String getNivelMembresia() {
        return nivelMembresia;
    }

    public void setNivelMembresia(String nivelMembresia) {
        if(!"BRONCE".equals(nivelMembresia)&&!"PLATA".equals(nivelMembresia)&&!"ORO".equals(nivelMembresia)){
            throw new IllegalArgumentException("La membresia debe ser BRONCE, PLATA u ORO");
        }
        this.nivelMembresia = nivelMembresia;
    }
}
