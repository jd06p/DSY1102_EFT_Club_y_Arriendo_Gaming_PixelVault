package dev.jd06p.caso_pixelvault.model;

public class PrestamoFisico extends PrestamoVideojuego{
    private String estadoDisco;
    private int diasArriendo;
    public PrestamoFisico(String codigo, String tituloJuego,
                          String plataforma,
                          String clasificacionEdad,
                          int tarifaBase,
                          String estado,
                          Jugador jugador,
                          String estadoDisco,
                          int diasArriendo){
        super(codigo,tituloJuego,plataforma,clasificacionEdad,tarifaBase,estado,jugador);
        setEstadoDisco(estadoDisco);
        setDiasArriendo(diasArriendo);
    }

    public PrestamoFisico(String codigo,
                              String tituloJuego,
                              String plataforma,
                              String clasificacionEdad,
                              int tarifaBase,
                              Jugador jugador,
                          String estadoDisco,
                          int diasArriendo){
        this(codigo,tituloJuego,plataforma,clasificacionEdad,tarifaBase,"RESERVADO",jugador,estadoDisco,diasArriendo);
    }


    public String getEstadoDisco() {
        return estadoDisco;
    }

    public void setEstadoDisco(String estadoDisco) {
        if(!"SELLADO".equals(estadoDisco)&&!"COMO_NUEVO".equals(estadoDisco)&&!"USADO".equals(estadoDisco)){
            throw new IllegalArgumentException("El estado del disco debe ser SELLADO, COMO_NUEVO o USADO");
        }
        this.estadoDisco=estadoDisco;
    }

    public int getDiasArriendo() {
        return diasArriendo;
    }

    public void setDiasArriendo(int diasArriendo) {
        if(diasArriendo<1||diasArriendo>30){
            throw new IllegalArgumentException("Los dias de arriendo deben estar entre 1 y 30");
        }
        this.diasArriendo=diasArriendo;
    }



    @Override
    public  int calcularCostoTotal(){
        int recargo =0;
        if("SELLADO".equals(estadoDisco)){
            recargo=5000;

        }else if("COMO_NUEVO".equals(estadoDisco)){
            recargo=2000;
        }else{
            recargo=0;
        }
        return (getTarifaBase()*diasArriendo)+recargo;
    }

    @Override
    public String emitirTicketDigital() {
        int subtotal=getTarifaBase()*getDiasArriendo();
        int recargo =calcularCostoTotal()-subtotal;
        return "Comprobante digital\n"+
                "Codigo: "+getCodigo()+ "\n"+
                "Jugador: "+getJugador().getNickname()+"\n"+
                "Tipo de prestamo: Fisico\n"+
                "Tarifa base: $"+getTarifaBase()+"\n"+
                "Dias de arriendo: "+getDiasArriendo()+"\n"+
                "Estado del disco: "+getEstadoDisco()+"\n"+
                "Subtotal: $"+subtotal+"\n"+
                "Recargo: $"+recargo+"\n"+
                "Costo total: $"+calcularCostoTotal()+"\n"+
                "Puntos obtenidos: "+calcularPuntosFidelidad()+"\n";
    }

}
