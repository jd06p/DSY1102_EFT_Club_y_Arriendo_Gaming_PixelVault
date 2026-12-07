package dev.jd06p.caso_pixelvault.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.io.InputStream;
import java.io.IOException;

public class DatabaseConnection {

    private static final String ARCHIVO_CONFIG = "/db.properties";
    private static final Properties CONFIG = cargarConfiguracion();
    private DatabaseConnection() {
    }

    private static Properties cargarConfiguracion() {
        try(InputStream in =DatabaseConnection.class.getResourceAsStream(ARCHIVO_CONFIG)){

            if(in==null){
                throw new IllegalStateException("No se encontro "+ARCHIVO_CONFIG);
            }
            Properties propiedades=new Properties();
            propiedades.load(in);
            return propiedades;
        }catch(IOException e){
            throw new IllegalStateException("No se pudo leer "+ARCHIVO_CONFIG,e);
        }
    }

    private static String valor(String propiedad, String variableEntorno){
        String deEntorno=System.getenv(variableEntorno);
        if(deEntorno!=null&&!deEntorno.isBlank()){
            return deEntorno;
        }
        String deArchivo=CONFIG.getProperty(propiedad);
        if(deArchivo==null){
            throw new IllegalStateException("No se encontro la propiedad "+propiedad);
        }
        return deArchivo;
    }

    public static Connection getConnection() throws SQLException {
        String url=valor("db.url","PIXELVAULT_DB_URL");
        String usuario=valor("db.usuario","PIXELVAULT_DB_USUARIO");
        String clave=valor("db.clave","PIXELVAULT_DB_CLAVE");
        return DriverManager.getConnection(url,usuario,clave);
    }

}