BEGIN;

CREATE SCHEMA IF NOT EXISTS fpconnect;
SET search_path TO fpconnect, public;

CREATE TEMP TABLE usuarios_semilla (
    email VARCHAR(255) PRIMARY KEY
) ON COMMIT DROP;

INSERT INTO usuarios_semilla (email)
VALUES
    ('centro.demo@fpconnect.test'),
    ('estudiante.demo@fpconnect.test'),
    ('empresa.nttdata@fpconnect.test'),
    ('empresa.indra@fpconnect.test'),
    ('empresa.ayesa@fpconnect.test'),
    ('empresa.accenture@fpconnect.test'),
    ('empresa.sopra@fpconnect.test'),
    ('empresa.guadaltel@fpconnect.test'),
    ('empresa.isotrol@fpconnect.test'),
    ('empresa.soltel@fpconnect.test'),
    ('empresa.gmv@fpconnect.test'),
    ('jesus.navas.demo@fpconnect.test'),
    ('choquito.jr.demo@fpconnect.test'),
    ('sara@gmail.com'),
    ('iris@gmail.com'),
    ('saul@gmail.com'),
    ('indra@gmail.com'),
    ('ntt@gmail.com'),
    ('ayesa@gmail.com'),
    ('safa.reyes@gmail.com');

INSERT INTO usuarios_semilla (email)
SELECT u.email
FROM estudiante e
JOIN usuario u ON u.id_usuario = e.id_usuario
JOIN centro_educativo c ON c.id_usuario = e.id_usuario_centro
JOIN usuario uc ON uc.id_usuario = c.id_usuario
WHERE LOWER(uc.email) IN (
    LOWER('centro.demo@fpconnect.test'),
    LOWER('safa.reyes@gmail.com')
)
ON CONFLICT (email) DO NOTHING;

DELETE FROM actividad_seguimiento a
USING practica p, solicitud s
WHERE a.id_practica = p.id_practica
  AND p.id_solicitud = s.id_solicitud
  AND (
      s.id_usuario_estudiante IN (
          SELECT u.id_usuario
          FROM usuario u
          JOIN usuarios_semilla us ON LOWER(us.email) = LOWER(u.email)
      )
      OR s.id_oferta IN (
          SELECT o.id_oferta
          FROM oferta o
          JOIN usuario u ON u.id_usuario = o.id_usuario_empresa
          JOIN usuarios_semilla us ON LOWER(us.email) = LOWER(u.email)
      )
  );

DELETE FROM practica p
USING solicitud s
WHERE p.id_solicitud = s.id_solicitud
  AND (
      s.id_usuario_estudiante IN (
          SELECT u.id_usuario
          FROM usuario u
          JOIN usuarios_semilla us ON LOWER(us.email) = LOWER(u.email)
      )
      OR s.id_oferta IN (
          SELECT o.id_oferta
          FROM oferta o
          JOIN usuario u ON u.id_usuario = o.id_usuario_empresa
          JOIN usuarios_semilla us ON LOWER(us.email) = LOWER(u.email)
      )
  );

DELETE FROM solicitud s
WHERE s.id_usuario_estudiante IN (
    SELECT u.id_usuario
    FROM usuario u
    JOIN usuarios_semilla us ON LOWER(us.email) = LOWER(u.email)
)
OR s.id_oferta IN (
    SELECT o.id_oferta
    FROM oferta o
    JOIN usuario u ON u.id_usuario = o.id_usuario_empresa
    JOIN usuarios_semilla us ON LOWER(us.email) = LOWER(u.email)
);

DELETE FROM oferta o
WHERE o.id_usuario_empresa IN (
    SELECT u.id_usuario
    FROM usuario u
    JOIN usuarios_semilla us ON LOWER(us.email) = LOWER(u.email)
);

DELETE FROM estudiante_habilidad eh
WHERE eh.id_usuario_estudiante IN (
    SELECT u.id_usuario
    FROM usuario u
    JOIN usuarios_semilla us ON LOWER(us.email) = LOWER(u.email)
);

DELETE FROM estudiante e
WHERE e.id_usuario IN (
    SELECT u.id_usuario
    FROM usuario u
    JOIN usuarios_semilla us ON LOWER(us.email) = LOWER(u.email)
);

DELETE FROM centro_estudio ce
WHERE ce.id_usuario_centro IN (
    SELECT u.id_usuario
    FROM usuario u
    JOIN usuarios_semilla us ON LOWER(us.email) = LOWER(u.email)
);

DELETE FROM empresa em
WHERE em.id_usuario IN (
    SELECT u.id_usuario
    FROM usuario u
    JOIN usuarios_semilla us ON LOWER(us.email) = LOWER(u.email)
);

DELETE FROM centro_educativo c
WHERE c.id_usuario IN (
    SELECT u.id_usuario
    FROM usuario u
    JOIN usuarios_semilla us ON LOWER(us.email) = LOWER(u.email)
);

DELETE FROM usuario u
USING usuarios_semilla us
WHERE LOWER(u.email) = LOWER(us.email);

INSERT INTO usuario (email, contrasena_hash, tipo_cuenta, fecha_registro)
SELECT
    datos.email,
    '$2a$10$MWJBKQWlynCz3/gsvJoMBOuliZ1ddIJeW9oDp8Dne5L1jks0PSVCq',
    datos.tipo_cuenta::tipo_cuenta_enum,
    CURRENT_TIMESTAMP - datos.antiguedad
FROM (
    VALUES
        ('sara@gmail.com', 'ESTUDIANTE', INTERVAL '30 days'),
        ('iris@gmail.com', 'ESTUDIANTE', INTERVAL '28 days'),
        ('saul@gmail.com', 'ESTUDIANTE', INTERVAL '25 days'),
        ('indra@gmail.com', 'EMPRESA', INTERVAL '40 days'),
        ('ntt@gmail.com', 'EMPRESA', INTERVAL '38 days'),
        ('ayesa@gmail.com', 'EMPRESA', INTERVAL '35 days'),
        ('safa.reyes@gmail.com', 'CENTRO_EDUCATIVO', INTERVAL '60 days')
) AS datos(email, tipo_cuenta, antiguedad)
ON CONFLICT (LOWER(email)) DO UPDATE
SET contrasena_hash = EXCLUDED.contrasena_hash,
    tipo_cuenta = EXCLUDED.tipo_cuenta,
    fecha_registro = EXCLUDED.fecha_registro;

INSERT INTO centro_educativo (id_usuario, nombre, ciudad, pais)
SELECT id_usuario, 'SAFA Reyes', 'Sevilla', 'España'
FROM usuario
WHERE LOWER(email) = LOWER('safa.reyes@gmail.com')
ON CONFLICT (id_usuario) DO UPDATE
SET nombre = EXCLUDED.nombre,
    ciudad = EXCLUDED.ciudad,
    pais = EXCLUDED.pais;

INSERT INTO centro_estudio (id_usuario_centro, estudio)
SELECT
    c.id_usuario,
    datos.estudio::estudios_enum
FROM usuario u
JOIN centro_educativo c ON c.id_usuario = u.id_usuario
CROSS JOIN (
    VALUES ('DAM'), ('DAW'), ('ASIR'), ('SMR')
) AS datos(estudio)
WHERE LOWER(u.email) = LOWER('safa.reyes@gmail.com')
ON CONFLICT (id_usuario_centro, estudio) DO NOTHING;

INSERT INTO empresa
    (id_usuario, nombre, calle, numero_calle, ciudad, pais, telefono)
SELECT
    u.id_usuario,
    datos.nombre,
    datos.calle,
    datos.numero_calle,
    'Sevilla',
    'España',
    datos.telefono
FROM (
    VALUES
        ('indra@gmail.com', 'Indra', 'Calle de la Innovación', '10', '+34 600 000 101'),
        ('ntt@gmail.com', 'NTT', 'Avenida de la Tecnología', '20', '+34 600 000 102'),
        ('ayesa@gmail.com', 'Ayesa', 'Calle del Desarrollo', '30', '+34 600 000 103')
) AS datos(email, nombre, calle, numero_calle, telefono)
JOIN usuario u ON LOWER(u.email) = LOWER(datos.email)
ON CONFLICT (id_usuario) DO UPDATE
SET nombre = EXCLUDED.nombre,
    calle = EXCLUDED.calle,
    numero_calle = EXCLUDED.numero_calle,
    ciudad = EXCLUDED.ciudad,
    pais = EXCLUDED.pais,
    telefono = EXCLUDED.telefono;

INSERT INTO estudiante
    (id_usuario, nombre, apellido1, apellido2, ciudad, pais,
     id_usuario_centro, estudios, descripcion, curriculum_url)
SELECT
    u.id_usuario,
    datos.nombre,
    datos.apellido1,
    datos.apellido2,
    'Sevilla',
    'España',
    c.id_usuario,
    'DAM'::estudios_enum,
    datos.descripcion,
    datos.curriculum_url
FROM (
    VALUES
        (
            'sara@gmail.com',
            'Sara',
            'Vázquez',
            'Rivera',
            'Estudiante de segundo curso de Desarrollo de Aplicaciones Multiplataforma. Interesada en el desarrollo web, las bases de datos y el diseño de aplicaciones.',
            'https://fpconnect.test/cv/sara-vazquez.pdf'
        ),
        (
            'iris@gmail.com',
            'Iris',
            'Chocán',
            'Travé',
            'Estudiante de segundo curso de Desarrollo de Aplicaciones Multiplataforma. Interesada en Android, Kotlin, el diseño de interfaces y el desarrollo de aplicaciones móviles.',
            'https://fpconnect.test/cv/iris-chocan.pdf'
        ),
        (
            'saul@gmail.com',
            'Saúl',
            'Delgado',
            'Maya',
            'Estudiante de segundo curso de Desarrollo de Aplicaciones Multiplataforma. Interesado en Java, Spring Boot, PostgreSQL y el desarrollo de servicios backend.',
            'https://fpconnect.test/cv/saul-delgado.pdf'
        )
) AS datos(email, nombre, apellido1, apellido2, descripcion, curriculum_url)
JOIN usuario u ON LOWER(u.email) = LOWER(datos.email)
JOIN usuario uc ON LOWER(uc.email) = LOWER('safa.reyes@gmail.com')
JOIN centro_educativo c ON c.id_usuario = uc.id_usuario
ON CONFLICT (id_usuario) DO UPDATE
SET nombre = EXCLUDED.nombre,
    apellido1 = EXCLUDED.apellido1,
    apellido2 = EXCLUDED.apellido2,
    ciudad = EXCLUDED.ciudad,
    pais = EXCLUDED.pais,
    id_usuario_centro = EXCLUDED.id_usuario_centro,
    estudios = EXCLUDED.estudios,
    descripcion = EXCLUDED.descripcion,
    curriculum_url = EXCLUDED.curriculum_url;

INSERT INTO habilidad (nombre)
VALUES
    ('Java'),
    ('Kotlin'),
    ('SQL'),
    ('HTML'),
    ('CSS'),
    ('JavaScript'),
    ('Git'),
    ('Android'),
    ('Android Studio'),
    ('Spring Boot'),
    ('PostgreSQL'),
    ('Bases de datos'),
    ('APIs REST'),
    ('Testing'),
    ('XML'),
    ('Diseño de interfaces'),
    ('Figma'),
    ('Angular')
ON CONFLICT (nombre) DO NOTHING;

INSERT INTO estudiante_habilidad (id_usuario_estudiante, id_habilidad)
SELECT
    u.id_usuario,
    h.id_habilidad
FROM (
    VALUES
        ('sara@gmail.com', 'Java'),
        ('sara@gmail.com', 'Kotlin'),
        ('sara@gmail.com', 'SQL'),
        ('sara@gmail.com', 'HTML'),
        ('sara@gmail.com', 'CSS'),
        ('sara@gmail.com', 'JavaScript'),
        ('sara@gmail.com', 'Git'),
        ('sara@gmail.com', 'Angular'),
        ('sara@gmail.com', 'Diseño de interfaces'),

        ('iris@gmail.com', 'Kotlin'),
        ('iris@gmail.com', 'Android'),
        ('iris@gmail.com', 'Android Studio'),
        ('iris@gmail.com', 'XML'),
        ('iris@gmail.com', 'Java'),
        ('iris@gmail.com', 'SQL'),
        ('iris@gmail.com', 'Git'),
        ('iris@gmail.com', 'Diseño de interfaces'),
        ('iris@gmail.com', 'Figma'),
        ('iris@gmail.com', 'APIs REST'),

        ('saul@gmail.com', 'Java'),
        ('saul@gmail.com', 'Spring Boot'),
        ('saul@gmail.com', 'PostgreSQL'),
        ('saul@gmail.com', 'SQL'),
        ('saul@gmail.com', 'Kotlin'),
        ('saul@gmail.com', 'Git'),
        ('saul@gmail.com', 'APIs REST'),
        ('saul@gmail.com', 'Android')
) AS datos(email, habilidad)
JOIN usuario u ON LOWER(u.email) = LOWER(datos.email)
JOIN habilidad h ON h.nombre = datos.habilidad
ON CONFLICT (id_usuario_estudiante, id_habilidad) DO NOTHING;

INSERT INTO oferta
    (id_usuario_empresa, puesto, area, descripcion, numero_plazas,
     requisitos, ubicacion, fecha_publicacion, estado, estudios)
SELECT
    u.id_usuario,
    datos.puesto,
    datos.area,
    datos.descripcion,
    datos.numero_plazas,
    datos.requisitos,
    datos.ubicacion,
    CURRENT_TIMESTAMP - datos.antiguedad,
    'ACTIVA'::estado_oferta_enum,
    'DAM'::estudios_enum
FROM (
    VALUES
        (
            'indra@gmail.com',
            'Desarrollo backend con Java',
            'Desarrollo backend',
            'Colaboración en el desarrollo de servicios backend utilizando Java. El estudiante ayudará a implementar funcionalidades, corregir errores y realizar pruebas.',
            2,
            'Conocimientos básicos de Java, programación orientada a objetos y SQL.',
            'Sevilla - Parque Tecnológico',
            INTERVAL '2 days'
        ),
        (
            'indra@gmail.com',
            'Pruebas de software',
            'Calidad y testing',
            'Apoyo en la comprobación de aplicaciones, ejecución de pruebas funcionales y registro de errores para mejorar la calidad del software.',
            1,
            'Conocimientos básicos de programación y atención al detalle.',
            'Sevilla - Parque Tecnológico',
            INTERVAL '4 days'
        ),
        (
            'indra@gmail.com',
            'Gestión de bases de datos',
            'Bases de datos',
            'Colaboración en consultas SQL, organización de información y revisión de bases de datos utilizadas por las aplicaciones.',
            1,
            'Conocimientos de SQL y del modelo relacional.',
            'Sevilla - Parque Tecnológico',
            INTERVAL '6 days'
        ),
        (
            'ntt@gmail.com',
            'Desarrollo de aplicaciones Android',
            'Desarrollo móvil',
            'Participación en pequeñas tareas de desarrollo de aplicaciones Android, creación de pantallas y conexión con servicios web.',
            2,
            'Conocimientos de Kotlin o Java y manejo básico de Android Studio.',
            'Sevilla - Isla de la Cartuja',
            INTERVAL '1 day'
        ),
        (
            'ntt@gmail.com',
            'Desarrollo de servicios API REST',
            'Desarrollo backend',
            'Apoyo en la creación y mantenimiento de servicios API REST para comunicar aplicaciones con bases de datos.',
            2,
            'Conocimientos básicos de Java, Spring Boot y JSON.',
            'Sevilla - Isla de la Cartuja',
            INTERVAL '3 days'
        ),
        (
            'ntt@gmail.com',
            'Administración de bases de datos',
            'Bases de datos',
            'Colaboración en la consulta, actualización y comprobación de datos almacenados en bases de datos relacionales.',
            1,
            'Conocimientos de SQL y bases de datos PostgreSQL.',
            'Sevilla - Isla de la Cartuja',
            INTERVAL '5 days'
        ),
        (
            'ayesa@gmail.com',
            'Desarrollo web frontend',
            'Desarrollo web',
            'Participación en el diseño y desarrollo de páginas web, adaptando sus elementos visuales y mejorando su funcionamiento.',
            2,
            'Conocimientos de HTML, CSS y JavaScript.',
            'Sevilla - Cartuja',
            INTERVAL '2 days'
        ),
        (
            'ayesa@gmail.com',
            'Programación con Spring Boot',
            'Desarrollo backend',
            'Apoyo en el desarrollo de aplicaciones backend con Spring Boot, creación de endpoints y conexión con bases de datos.',
            2,
            'Conocimientos básicos de Java, SQL y programación orientada a objetos.',
            'Sevilla - Cartuja',
            INTERVAL '4 days'
        ),
        (
            'ayesa@gmail.com',
            'Soporte y mantenimiento de aplicaciones',
            'Soporte técnico',
            'Colaboración en la revisión de aplicaciones, resolución de incidencias sencillas y elaboración de documentación técnica.',
            1,
            'Conocimientos generales de informática y programación.',
            'Sevilla - Cartuja',
            INTERVAL '7 days'
        ),
        (
            'ayesa@gmail.com',
            'Diseño de interfaces',
            'Diseño de aplicaciones',
            'Apoyo en la creación y mejora de interfaces de usuario para aplicaciones móviles y web, cuidando la claridad y facilidad de uso.',
            1,
            'Conocimientos básicos de diseño de interfaces, XML o herramientas de prototipado.',
            'Sevilla - Cartuja',
            INTERVAL '8 days'
        )
) AS datos(email_empresa, puesto, area, descripcion, numero_plazas,
           requisitos, ubicacion, antiguedad)
JOIN usuario u ON LOWER(u.email) = LOWER(datos.email_empresa)
JOIN empresa em ON em.id_usuario = u.id_usuario;

INSERT INTO solicitud
    (id_usuario_estudiante, id_oferta, fecha_solicitud, estado_actual, resultado)
SELECT
    ue.id_usuario,
    o.id_oferta,
    CURRENT_TIMESTAMP - datos.antiguedad,
    datos.estado::estado_solicitud_enum,
    datos.resultado::resultado_solicitud_enum
FROM (
    VALUES
        (
            'saul@gmail.com',
            'indra@gmail.com',
            'Desarrollo backend con Java',
            INTERVAL '12 days',
            'RESUELTA',
            'ACEPTADA'
        ),
        (
            'saul@gmail.com',
            'ntt@gmail.com',
            'Desarrollo de aplicaciones Android',
            INTERVAL '8 days',
            'EN_REVISION',
            'PENDIENTE'
        ),
        (
            'sara@gmail.com',
            'ayesa@gmail.com',
            'Desarrollo web frontend',
            INTERVAL '10 days',
            'RESUELTA',
            'ACEPTADA'
        ),
        (
            'sara@gmail.com',
            'ntt@gmail.com',
            'Administración de bases de datos',
            INTERVAL '14 days',
            'RESUELTA',
            'RECHAZADA'
        ),
        (
            'sara@gmail.com',
            'indra@gmail.com',
            'Pruebas de software',
            INTERVAL '4 days',
            'ENVIADA',
            'PENDIENTE'
        ),
        (
            'iris@gmail.com',
            'ayesa@gmail.com',
            'Diseño de interfaces',
            INTERVAL '2 days',
            'EN_REVISION',
            'PENDIENTE'
        )
) AS datos(email_estudiante, email_empresa, puesto, antiguedad, estado, resultado)
JOIN usuario ue ON LOWER(ue.email) = LOWER(datos.email_estudiante)
JOIN estudiante e ON e.id_usuario = ue.id_usuario
JOIN usuario uem ON LOWER(uem.email) = LOWER(datos.email_empresa)
JOIN empresa em ON em.id_usuario = uem.id_usuario
JOIN oferta o
    ON o.id_usuario_empresa = em.id_usuario
   AND o.puesto = datos.puesto
ON CONFLICT (id_usuario_estudiante, id_oferta) DO NOTHING;

UPDATE practica p
SET
    fecha_inicio = CASE
        WHEN LOWER(u.email) = LOWER('saul@gmail.com')
            THEN CURRENT_DATE - 10
        ELSE CURRENT_DATE + 10
    END,
    fecha_fin = CASE
        WHEN LOWER(u.email) = LOWER('saul@gmail.com')
            THEN CURRENT_DATE + 80
        ELSE CURRENT_DATE + 100
    END,
    estado = CASE
        WHEN LOWER(u.email) = LOWER('saul@gmail.com')
            THEN 'EN_CURSO'::estado_practica_enum
        ELSE 'PENDIENTE'::estado_practica_enum
    END,
    progreso = CASE
        WHEN LOWER(u.email) = LOWER('saul@gmail.com') THEN 25.00
        ELSE 0.00
    END
FROM solicitud s
JOIN usuario u ON u.id_usuario = s.id_usuario_estudiante
WHERE p.id_solicitud = s.id_solicitud
  AND s.estado_actual = 'RESUELTA'
  AND s.resultado = 'ACEPTADA';

INSERT INTO actividad_seguimiento
    (id_practica, titulo, descripcion, fecha, estado)
SELECT
    p.id_practica,
    datos.titulo,
    datos.descripcion,
    CURRENT_TIMESTAMP + datos.desplazamiento,
    datos.estado::estado_actividad_enum
FROM (
    VALUES
        (
            'saul@gmail.com',
            'Desarrollo backend con Java',
            'Revisión inicial del proyecto',
            'Presentación del proyecto y configuración del entorno de desarrollo.',
            INTERVAL '-7 days',
            'COMPLETADA'
        ),
        (
            'saul@gmail.com',
            'Desarrollo backend con Java',
            'Desarrollo de la primera funcionalidad',
            'Implementación de la primera funcionalidad del servicio backend.',
            INTERVAL '-1 day',
            'EN_CURSO'
        ),
        (
            'sara@gmail.com',
            'Desarrollo web frontend',
            'Reunión inicial con la empresa',
            'Reunión con el tutor de empresa para organizar las tareas de prácticas.',
            INTERVAL '5 days',
            'PENDIENTE'
        ),
        (
            'sara@gmail.com',
            'Desarrollo web frontend',
            'Preparación del entorno de desarrollo',
            'Preparación del entorno y revisión de las herramientas de desarrollo.',
            INTERVAL '8 days',
            'PENDIENTE'
        )
) AS datos(email_estudiante, puesto, titulo, descripcion, desplazamiento, estado)
JOIN usuario u ON LOWER(u.email) = LOWER(datos.email_estudiante)
JOIN estudiante e ON e.id_usuario = u.id_usuario
JOIN solicitud s ON s.id_usuario_estudiante = e.id_usuario
JOIN oferta o ON o.id_oferta = s.id_oferta AND o.puesto = datos.puesto
JOIN practica p ON p.id_solicitud = s.id_solicitud
WHERE s.estado_actual = 'RESUELTA'
  AND s.resultado = 'ACEPTADA';

COMMIT;

SELECT
    u.email,
    u.tipo_cuenta,
    u.fecha_registro
FROM usuario u
WHERE LOWER(u.email) IN (
    LOWER('sara@gmail.com'),
    LOWER('iris@gmail.com'),
    LOWER('saul@gmail.com'),
    LOWER('indra@gmail.com'),
    LOWER('ntt@gmail.com'),
    LOWER('ayesa@gmail.com'),
    LOWER('safa.reyes@gmail.com')
)
ORDER BY u.tipo_cuenta, u.email;

SELECT
    c.nombre AS centro_educativo,
    c.ciudad,
    c.pais,
    ce.estudio
FROM centro_educativo c
JOIN usuario u ON u.id_usuario = c.id_usuario
LEFT JOIN centro_estudio ce ON ce.id_usuario_centro = c.id_usuario
WHERE LOWER(u.email) = LOWER('safa.reyes@gmail.com')
ORDER BY ce.estudio;

SELECT
    e.nombre,
    e.apellido1,
    e.apellido2,
    e.estudios,
    e.descripcion,
    COUNT(eh.id_habilidad) AS numero_habilidades
FROM estudiante e
JOIN usuario u ON u.id_usuario = e.id_usuario
LEFT JOIN estudiante_habilidad eh ON eh.id_usuario_estudiante = e.id_usuario
WHERE LOWER(u.email) IN (
    LOWER('sara@gmail.com'),
    LOWER('iris@gmail.com'),
    LOWER('saul@gmail.com')
)
GROUP BY e.id_usuario, e.nombre, e.apellido1, e.apellido2, e.estudios, e.descripcion
ORDER BY e.nombre;

SELECT
    em.nombre AS empresa,
    COUNT(o.id_oferta) AS numero_ofertas
FROM empresa em
JOIN usuario u ON u.id_usuario = em.id_usuario
LEFT JOIN oferta o ON o.id_usuario_empresa = em.id_usuario
WHERE LOWER(u.email) IN (
    LOWER('indra@gmail.com'),
    LOWER('ntt@gmail.com'),
    LOWER('ayesa@gmail.com')
)
GROUP BY em.id_usuario, em.nombre
ORDER BY em.nombre;

SELECT
    u.email AS estudiante,
    em.nombre AS empresa,
    o.puesto,
    s.fecha_solicitud,
    s.estado_actual,
    s.resultado
FROM solicitud s
JOIN estudiante e ON e.id_usuario = s.id_usuario_estudiante
JOIN usuario u ON u.id_usuario = e.id_usuario
JOIN oferta o ON o.id_oferta = s.id_oferta
JOIN empresa em ON em.id_usuario = o.id_usuario_empresa
WHERE LOWER(u.email) IN (
    LOWER('sara@gmail.com'),
    LOWER('iris@gmail.com'),
    LOWER('saul@gmail.com')
)
ORDER BY u.email, s.fecha_solicitud;

SELECT
    u.email AS estudiante,
    h.nombre AS habilidad
FROM estudiante_habilidad eh
JOIN estudiante e ON e.id_usuario = eh.id_usuario_estudiante
JOIN usuario u ON u.id_usuario = e.id_usuario
JOIN habilidad h ON h.id_habilidad = eh.id_habilidad
WHERE LOWER(u.email) IN (
    LOWER('sara@gmail.com'),
    LOWER('iris@gmail.com'),
    LOWER('saul@gmail.com')
)
ORDER BY u.email, h.nombre;

SELECT
    s.id_solicitud,
    u.email AS estudiante,
    hs.estado,
    hs.fecha_cambio,
    hs.observaciones
FROM historial_solicitud hs
JOIN solicitud s ON s.id_solicitud = hs.id_solicitud
JOIN estudiante e ON e.id_usuario = s.id_usuario_estudiante
JOIN usuario u ON u.id_usuario = e.id_usuario
WHERE LOWER(u.email) IN (
    LOWER('sara@gmail.com'),
    LOWER('iris@gmail.com'),
    LOWER('saul@gmail.com')
)
ORDER BY s.id_solicitud, hs.fecha_cambio;

SELECT
    p.id_practica,
    u.email AS estudiante,
    p.fecha_inicio,
    p.fecha_fin,
    p.estado,
    p.progreso
FROM practica p
JOIN solicitud s ON s.id_solicitud = p.id_solicitud
JOIN estudiante e ON e.id_usuario = s.id_usuario_estudiante
JOIN usuario u ON u.id_usuario = e.id_usuario
WHERE LOWER(u.email) IN (
    LOWER('sara@gmail.com'),
    LOWER('iris@gmail.com'),
    LOWER('saul@gmail.com')
)
ORDER BY u.email;

SELECT
    u.email AS estudiante,
    a.titulo,
    a.descripcion,
    a.fecha,
    a.estado
FROM actividad_seguimiento a
JOIN practica p ON p.id_practica = a.id_practica
JOIN solicitud s ON s.id_solicitud = p.id_solicitud
JOIN estudiante e ON e.id_usuario = s.id_usuario_estudiante
JOIN usuario u ON u.id_usuario = e.id_usuario
WHERE LOWER(u.email) IN (
    LOWER('sara@gmail.com'),
    LOWER('iris@gmail.com'),
    LOWER('saul@gmail.com')
)
ORDER BY u.email, a.fecha;