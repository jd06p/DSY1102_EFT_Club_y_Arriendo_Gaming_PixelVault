-- Inserts
-- JUGADORES

INSERT INTO jugador (rut, nickname, correo, nivel_membresia)
VALUES (
    '12345678-5',
    'ShadowHunter',
    'shadowhunter@gmail.com',
    'BRONCE'
);

INSERT INTO jugador (rut, nickname, correo, nivel_membresia)
VALUES (
    '11111111-1',
    'PixelQueen',
    'pixelqueen@gmail.com',
    'PLATA'
);


INSERT INTO jugador (rut, nickname, correo, nivel_membresia)
VALUES (
    '22222222-2',
    'DarkKnight',
    'darkknight@gmail.com',
    'ORO'
);

-- PRESTAMOS


INSERT INTO prestamo (
    codigo,
    tipo,
    titulo_juego,
    plataforma,
    clasificacion_edad,
    tarifa_base,
    estado,
    estado_disco,
    dias_arriendo,
    jugador_rut
)
VALUES (
    'JUE-' || LPAD(seq_prestamo.NEXTVAL, 4, '0'),
    'FISICO',
    'God of War Ragnarok',
    'PS5',
    'MAYORES_18',
    10000,
    'RESERVADO',
    'SELLADO',
    3,
    '12345678-5'
);



INSERT INTO prestamo (
    codigo,
    tipo,
    titulo_juego,
    plataforma,
    clasificacion_edad,
    tarifa_base,
    estado,
    region_cuenta,
    horas_acceso,
    jugador_rut
)
VALUES (
    'JUE-' || LPAD(seq_prestamo.NEXTVAL, 4, '0'),
    'DIGITAL',
    'Halo Infinite',
    'XBOX_SERIES',
    'MAYORES_13',
    8000,
    'EN_USO',
    'USA',
    24,
    '11111111-1'
);



INSERT INTO prestamo (
    codigo,
    tipo,
    titulo_juego,
    plataforma,
    clasificacion_edad,
    tarifa_base,
    estado,
    region_cuenta,
    horas_acceso,
    jugador_rut
)
VALUES (
    'JUE-' || LPAD(seq_prestamo.NEXTVAL, 4, '0'),
    'DIGITAL',
    'Minecraft',
    'PC',
    'TODOS',
    5000,
    'FINALIZADO',
    'CHILE',
    12,
    '22222222-2'
);





INSERT INTO prestamo (
    codigo,
    tipo,
    titulo_juego,
    plataforma,
    clasificacion_edad,
    tarifa_base,
    estado,
    estado_disco,
    dias_arriendo,
    jugador_rut
)
VALUES (
    'JUE-' || LPAD(seq_prestamo.NEXTVAL, 4, '0'),
    'FISICO',
    'The Legend of Zelda',
    'NINTENDO_SWITCH',
    'MAYORES_13',
    12000,
    'RESERVADO',
    'COMO_NUEVO',
    5,
    '22222222-2'
);


INSERT INTO prestamo (
    codigo,
    tipo,
    titulo_juego,
    plataforma,
    clasificacion_edad,
    tarifa_base,
    estado,
    estado_disco,
    dias_arriendo,
    jugador_rut
)
VALUES (
    'JUE-' || LPAD(seq_prestamo.NEXTVAL, 4, '0'),
    'FISICO',
    'Spider-Man 2',
    'PS5',
    'MAYORES_13',
    9000,
    'EN_USO',
    'USADO',
    4,
    '12345678-5'
);



COMMIT;