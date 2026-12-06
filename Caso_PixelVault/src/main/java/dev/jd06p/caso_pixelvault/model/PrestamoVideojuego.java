package dev.jd06p.caso_pixelvault.model;

public abstract class PrestamoVideojuego implements ComprobanteServicio {

    private String codigo;
    private String tituloJuego;
    private String plataforma;
    private String clasificacionEdad;
    private int tarifaBase;
    private String estado;
    private Jugador jugador;

    public PrestamoVideojuego(String codigo, String tituloJuego,
                              String plataforma,
                              String clasificacionEdad,
                              int tarifaBase,
                              String estado,
                              Jugador jugador) {

        setCodigo(codigo);
        setTituloJuego(tituloJuego);
        setPlataforma(plataforma);
        setClasificacionEdad(clasificacionEdad);
        setTarifaBase(tarifaBase);
        setEstado(estado);
        setJugador(jugador);
    }
    public PrestamoVideojuego(String codigo,
                              String tituloJuego,
                              String plataforma,
                              String clasificacionEdad,
                              int tarifaBase,
                              Jugador jugador){
        this(codigo,tituloJuego,plataforma,clasificacionEdad,tarifaBase,"RESERVADO",jugador);
    }



    public String getCodigo() {
        return codigo;
    }

    private void setCodigo(String codigo) {
        if(codigo==null||codigo.length()!=8||!codigo.startsWith("JUE-")){
            throw new IllegalArgumentException("El codigo debe tener 8 caracteres y comenzar con JUE-");
        }

        for (int i = 4; i < codigo.length(); i++) {
            if (codigo.charAt(i) < '0' || codigo.charAt(i) > '9') {
                throw new IllegalArgumentException(
                        "El codigo debe contener cuatro numeros despues del guion"
                );
            }
        }

        this.codigo=codigo;
    }



    public String getTituloJuego() {
        return tituloJuego;
    }

    public void setTituloJuego(String tituloJuego) {
        if(tituloJuego==null||tituloJuego.isBlank()||tituloJuego.length()<2||tituloJuego.length()>100){
            throw new IllegalArgumentException("El titulo del juego debe tener entre 2 y 100 caracteres");
        }
        this.tituloJuego=tituloJuego;
    }

    public String getPlataforma() {
        return plataforma;
    }

    public void setPlataforma(String plataforma) {
        if(!"PS5".equals(plataforma)&&!"XBOX_SERIES".equals(plataforma)&&!"NINTENDO_SWITCH".equals(plataforma)&&!"PC".equals(plataforma)){
            throw new IllegalArgumentException("La plataforma debe ser PS5, XBOX_SERIES, NINTENDO_SWITCH o PC");
        }
        this.plataforma=plataforma;
    }

    public String getClasificacionEdad() {
        return clasificacionEdad;
    }

    public void setClasificacionEdad(String clasificacionEdad) {
        if(!"TODOS".equals(clasificacionEdad)&&!"MAYORES_13".equals(clasificacionEdad)&&!"MAYORES_18".equals(clasificacionEdad)){
            throw new IllegalArgumentException("La clasificacion de edad debe ser TODOS, MAYORES_13 o MAYORES_18");
        }
        this.clasificacionEdad=clasificacionEdad;
    }

    public int getTarifaBase() {
        return tarifaBase;
    }

    public void setTarifaBase(int tarifaBase) {
        if(tarifaBase<3000||tarifaBase>30000){
            throw new IllegalArgumentException("La tarifa base debe estar entre 3000 y 30000");
        }
        this.tarifaBase=tarifaBase;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if(!"RESERVADO".equals(estado)&&!"EN_USO".equals(estado)&&!"FINALIZADO".equals(estado)){
            throw new IllegalArgumentException("El estado debe ser RESERVADO, EN_USO o FINALIZADO");
        }
        this.estado=estado;
    }

    public Jugador getJugador() {
        return jugador;
    }

    public void setJugador(Jugador jugador) {
        if(jugador==null){
            throw new IllegalArgumentException("El jugador no puede ser nulo");
        }
        this.jugador=jugador;
    }


    //estos son los puntos de fidelidad
    //se calcula los puntos base utilizando una división entre enteros.
    //por ejemplo, si el préstamo cuesta 13.500, obtendremos 13 puntos base, porque Java descarta la parte decimal en una division entre enteros.
    //y la segunda instrucción obtiene la membresía del jugador asociado:

    public int calcularPuntosFidelidad(){
        int puntos= calcularCostoTotal()/1000;
        String membresia=getJugador().getNivelMembresia();
        if("PLATA".equals(membresia)){
            puntos*=2;
        }else if("ORO".equals(membresia)){
            puntos*=3;
        }

        return puntos;
    }

    public abstract int calcularCostoTotal();






}

