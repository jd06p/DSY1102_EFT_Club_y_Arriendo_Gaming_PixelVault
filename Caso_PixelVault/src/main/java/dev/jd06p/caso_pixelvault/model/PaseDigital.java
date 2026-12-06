package dev.jd06p.caso_pixelvault.model;

public class PaseDigital extends PrestamoVideojuego{
    private String regionCuenta;
    private int horasAcceso;

    public PaseDigital(String codigo, String tituloJuego,
                       String plataforma,
                       String clasificacionEdad,
                       int tarifaBase,
                       String estado,
                       Jugador jugador,
                       String regionCuenta,
                       int horasAcceso) {
        super(codigo, tituloJuego, plataforma, clasificacionEdad, tarifaBase, estado, jugador);

        setRegionCuenta(regionCuenta);
        setHorasAcceso(horasAcceso);
    }


    public PaseDigital(String codigo, String tituloJuego,
                       String plataforma,
                       String clasificacionEdad,
                       int tarifaBase,
                       Jugador jugador,
                       String regionCuenta,
                       int horasAcceso){
        this(codigo,tituloJuego,plataforma,clasificacionEdad,tarifaBase,"RESERVADO",jugador,regionCuenta,horasAcceso);
    }


    public String getRegionCuenta() {
        return regionCuenta;
    }

    public void setRegionCuenta(String regionCuenta) {
        if(!"CHILE".equals(regionCuenta)&&!"USA".equals(regionCuenta)&&!"EUROPA".equals(regionCuenta)){
            throw new IllegalArgumentException("La region de la cuenta debe ser de CHILE, USA o EUROPA");
        }
        this.regionCuenta = regionCuenta;
    }

    public int getHorasAcceso() {
        return horasAcceso;
    }

    public void setHorasAcceso(int horasAcceso) {
        if(horasAcceso<1||horasAcceso>72){
            throw new IllegalArgumentException("Las horas de acceso deben estar entre 1 y 72");
        }
        this.horasAcceso=horasAcceso;
    }

    @Override
    public int calcularCostoTotal(){
        int recargo=0;
        if("USA".equals(regionCuenta)||"EUROPA".equals(regionCuenta)){
            recargo=3000;
        }
        return getTarifaBase()+(500*horasAcceso)+recargo;
    }

    @Override
    public String emitirTicketDigital() {
        int costoHoras = 500 * getHorasAcceso();
        int subtotal = getTarifaBase() + costoHoras;
        int recargo= calcularCostoTotal()-subtotal;
        return "Comprobante digital\n"+
                "Codigo: "+getCodigo()+ "\n"+
                "Jugador: "+getJugador().getNickname()+"\n"+
                "Tipo de prestamo: Digital\n"+
                "Tarifa base: $"+getTarifaBase()+"\n"+
                "Region de la cuenta: "+getRegionCuenta()+"\n"+
                "Horas de acceso: "+getHorasAcceso()+"\n"+
                "Costo horas: $"+costoHoras+"\n"+
                "Subtotal: $"+subtotal+"\n"+
                "Recargo regional: $"+recargo+"\n"+
                "Costo total: $"+calcularCostoTotal()+"\n"+
                "Puntos obtenidos: "+calcularPuntosFidelidad()+"\n";
    }



}
