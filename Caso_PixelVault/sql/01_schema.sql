//tablas

CREATE TABLE jugador (
    rut     VARCHAR2(10) NOT NULL,
    nickname    VARCHAR2(25) NOT NULL UNIQUE,
    correo  VARCHAR2(100) NOT NULL,
    nivel_membresia     VARCHAR2(6) NOT NULL
    
);

ALTER TABLE jugador ADD CONSTRAINT pk_jugador
    PRIMARY KEY (rut);

ALTER TABLE jugador ADD CONSTRAINT chk_jugador_membresia
    CHECK (nivel_membresia IN ('BRONCE', 'PLATA', 'ORO'));
    


CREATE TABLE prestamo (
    codigo  VARCHAR2(8) NOT NULL,
    tipo    VARCHAR2(10) NOT NULL,
    titulo_juego    VARCHAR2(100)   NOT NULL,
    plataforma  VARCHAR2(20)    NOT NULL,
    clasificacion_edad  VARCHAR2(10)    NOT NULL,
    tarifa_base NUMBER(5)   NOT NULL,
    estado  VARCHAR2(10)    NOT NULL,
    estado_disco    VARCHAR2(10),
    dias_arriendo   NUMBER(2),
    region_cuenta   VARCHAR2(10),
    horas_acceso    NUMBER(2),
    jugador_rut     VARCHAR2(10)    NOT NULL
);    

ALTER TABLE prestamo ADD CONSTRAINT codigo_pk PRIMARY KEY(codigo);

ALTER TABLE prestamo ADD CONSTRAINT jugador_rut_fk FOREIGN KEY(jugador_rut)
REFERENCES jugador(rut);
    
    
    
//restricciones

ALTER TABLE prestamo ADD CONSTRAINT chk_prestamo_tipo
    CHECK (tipo IN ('FISICO', 'DIGITAL'));

ALTER TABLE prestamo ADD CONSTRAINT chk_prestamo_plataforma
    CHECK (plataforma IN ('PS5', 'XBOX_SERIES','NINTENDO_SWITCH','PC'));


ALTER TABLE prestamo ADD CONSTRAINT chk_prestamo_clasificacion_edad
    CHECK (clasificacion_edad IN ('TODOS', 'MAYORES_13','MAYORES_18'));


ALTER TABLE prestamo ADD CONSTRAINT chk_prestamo_estado
    CHECK (estado IN ('RESERVADO', 'EN_USO','FINALIZADO'));
    
    

ALTER TABLE prestamo ADD CONSTRAINT chk_prestamo_estado_disco
    CHECK (estado_disco IN ('SELLADO', 'COMO_NUEVO','USADO'));
        
        
ALTER TABLE prestamo ADD CONSTRAINT chk_prestamo_region_cuenta
    CHECK (region_cuenta IN ('CHILE', 'USA','EUROPA'));
        
     
     
     
ALTER TABLE prestamo ADD CONSTRAINT chk_prestamo_tarifa_base
    CHECK (tarifa_base BETWEEN 3000 AND 30000);   
        
ALTER TABLE prestamo ADD CONSTRAINT chk_prestamo_dias_arriendo
    CHECK (dias_arriendo BETWEEN 1 AND 30);           
 
ALTER TABLE prestamo ADD CONSTRAINT chk_prestamo_horas_acceso
    CHECK (horas_acceso BETWEEN 1 AND 72);           
       
    
    
//secuencias

CREATE SEQUENCE seq_prestamo
    START WITH 1
    INCREMENT BY 1
    MAXVALUE 9999
    NOCYCLE;
        
    
    