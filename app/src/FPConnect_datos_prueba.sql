BEGIN;

CREATE SCHEMA IF NOT EXISTS fpconnect;
SET search_path TO fpconnect, public;

INSERT INTO usuario (email, contrasena_hash, tipo_cuenta)
VALUES
    ('centro.demo@fpconnect.test',       'HASH_DEMO_NO_VALIDO', 'CENTRO_EDUCATIVO'),
    ('estudiante.demo@fpconnect.test',  'HASH_DEMO_NO_VALIDO', 'ESTUDIANTE'),

    ('empresa.nttdata@fpconnect.test',   'HASH_DEMO_NO_VALIDO', 'EMPRESA'),
    ('empresa.indra@fpconnect.test',    'HASH_DEMO_NO_VALIDO', 'EMPRESA'),
    ('empresa.ayesa@fpconnect.test',    'HASH_DEMO_NO_VALIDO', 'EMPRESA'),
    ('empresa.accenture@fpconnect.test','HASH_DEMO_NO_VALIDO', 'EMPRESA'),
    ('empresa.sopra@fpconnect.test',    'HASH_DEMO_NO_VALIDO', 'EMPRESA'),
    ('empresa.guadaltel@fpconnect.test','HASH_DEMO_NO_VALIDO', 'EMPRESA'),
    ('empresa.isotrol@fpconnect.test',  'HASH_DEMO_NO_VALIDO', 'EMPRESA'),
    ('empresa.soltel@fpconnect.test',   'HASH_DEMO_NO_VALIDO', 'EMPRESA'),
    ('empresa.gmv@fpconnect.test',      'HASH_DEMO_NO_VALIDO', 'EMPRESA'),
    -- Usuarios de prueba del centro educativo
    ('jesus.navas.demo@fpconnect.test', 'HASH_DEMO_NO_VALIDO', 'ESTUDIANTE'),
    ('choquito.jr.demo@fpconnect.test', 'HASH_DEMO_NO_VALIDO', 'ESTUDIANTE')
ON CONFLICT (LOWER(email)) DO NOTHING;

INSERT INTO centro_educativo (id_usuario, nombre, ciudad, pais)
SELECT id_usuario, 'Centro FP de Pruebas', 'Sevilla', 'España'
FROM usuario
WHERE LOWER(email) = LOWER('centro.demo@fpconnect.test')
ON CONFLICT (id_usuario) DO NOTHING;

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
        ('empresa.nttdata@fpconnect.test',
         'NTT DATA', 'Calle Américo Vespucio', '5 - 2C',
         '+34 954 98 97 10'),

        ('empresa.indra@fpconnect.test',
         'Indra', 'Avenida de la Innovación - Edificio Renta Sevilla',
         's/n', '+34 954 36 96 00'),

        ('empresa.ayesa@fpconnect.test',
         'Ayesa', 'Calle Marie Curie', '2',
         '+34 954 46 70 46'),

        ('empresa.accenture@fpconnect.test',
         'Accenture', 'Calle Isaac Newton', '3',
         '+34 954 46 81 50'),

        ('empresa.sopra@fpconnect.test',
         'Sopra Steria', 'Calle Charles Darwin', 's/n',
         '+34 854 50 01 80'),

        ('empresa.guadaltel@fpconnect.test',
         'Guadaltel', 'Calle Pastor y Landero', '19',
         '+34 954 56 25 40'),

        ('empresa.isotrol@fpconnect.test',
         'Isotrol', 'Calle Isaac Newton', '3',
         NULL),

        ('empresa.soltel@fpconnect.test',
         'Soltel', 'Calle Leonardo da Vinci', '13',
         '+34 955 08 73 00'),

        ('empresa.gmv@fpconnect.test',
         'GMV', 'Calle Albert Einstein - Edificio Insur Cartuja',
         's/n',
         '+34 954 08 80 60')
) AS datos(email, nombre, calle, numero_calle, telefono)
JOIN usuario u
    ON LOWER(u.email) = LOWER(datos.email)
ON CONFLICT (id_usuario) DO NOTHING;


INSERT INTO estudiante
    (id_usuario, nombre, apellido1, apellido2, ciudad, pais,
     id_usuario_centro, estudios, descripcion)
SELECT
    u.id_usuario,
    'Saul',
    'Delgado',
    'Maya',
    'Sevilla',
    'España',
    c.id_usuario,
    'DAM',
    'Estudiante de segundo curso de Desarrollo de Aplicaciones Multiplataforma. Interesado en el desarrollo de aplicaciones, bases de datos y programación.'
FROM usuario u
CROSS JOIN centro_educativo c
JOIN usuario uc
    ON uc.id_usuario = c.id_usuario
WHERE LOWER(u.email) = LOWER('estudiante.demo@fpconnect.test')
  AND LOWER(uc.email) = LOWER('centro.demo@fpconnect.test')
ON CONFLICT (id_usuario) DO NOTHING;

-- Perfiles de Jesús Navas y Choquito JR (mismo centro que Saul)
INSERT INTO estudiante
    (id_usuario, nombre, apellido1, apellido2,
     ciudad, pais, id_usuario_centro, estudios)
SELECT
    u.id_usuario,
    datos.nombre,
    datos.apellido1,
    datos.apellido2,
    'Sevilla',
    'España',
    c.id_usuario,
    datos.estudios::fpconnect.estudios_enum
FROM (
    VALUES
        ('jesus.navas.demo@fpconnect.test', 'Jesús', 'Navas', '', 'DAM'),
        ('choquito.jr.demo@fpconnect.test', 'Choquito', 'JR', '', 'DAM')
) AS datos(email, nombre, apellido1, apellido2, estudios)
JOIN usuario u ON LOWER(u.email) = LOWER(datos.email)
CROSS JOIN centro_educativo c
JOIN usuario uc ON uc.id_usuario = c.id_usuario
WHERE LOWER(uc.email) = LOWER('centro.demo@fpconnect.test')
ON CONFLICT (id_usuario) DO NOTHING;

INSERT INTO habilidad (nombre)
VALUES
    ('Java'),
    ('Kotlin'),
    ('SQL'),
    ('HTML'),
    ('CSS'),
    ('Git'),
    ('Android'),
    ('Spring Boot'),
    ('Bases de datos'),
    ('Angular'),
    ('Redes'),
    ('Montaje de equipos'),
    ('Mantenimiento de equipos'),
    ('JavaScript')
ON CONFLICT (nombre) DO NOTHING;

INSERT INTO estudiante_habilidad (id_usuario_estudiante, id_habilidad)
SELECT e.id_usuario, h.id_habilidad
FROM estudiante e
JOIN usuario u
    ON u.id_usuario = e.id_usuario
JOIN habilidad h
    ON h.nombre IN (
        'Java', 'Kotlin', 'SQL', 'HTML',
        'CSS', 'Git', 'Android', 'Spring Boot'
    )
WHERE LOWER(u.email) = LOWER('estudiante.demo@fpconnect.test')
ON CONFLICT (id_usuario_estudiante, id_habilidad) DO NOTHING;

INSERT INTO oferta
    (id_usuario_empresa, puesto, area, descripcion, numero_plazas,
     requisitos, ubicacion, estado, estudios)
SELECT
    u.id_usuario,
    datos.puesto,
    datos.area,
    datos.descripcion,
    datos.numero_plazas,
    datos.requisitos,
    datos.ubicacion,
    'ACTIVA',
    'DAM'
FROM (
    VALUES
        ('empresa.nttdata@fpconnect.test',
         'Desarrollo de aplicaciones Java',
         'Desarrollo de software',
         'Participación en el desarrollo y mantenimiento de aplicaciones empresariales utilizando Java. El estudiante colaborará con el equipo técnico en tareas de programación y pruebas.',
         2,
         'Conocimientos básicos de Java, programación orientada a objetos y bases de datos.',
         'Sevilla - Isla de la Cartuja'),

        ('empresa.nttdata@fpconnect.test',
         'Pruebas y calidad de software',
         'QA y testing',
         'Apoyo al equipo de calidad en la realización de pruebas, detección de errores y documentación de incidencias en aplicaciones.',
         1,
         'Conocimientos de programación, atención al detalle y ganas de aprender.',
         'Sevilla - Isla de la Cartuja'),

        ('empresa.indra@fpconnect.test',
         'Desarrollo de aplicaciones empresariales',
         'Desarrollo de software',
         'Colaboración en el desarrollo de aplicaciones para proyectos tecnológicos. Se trabajará con código, bases de datos y control de versiones.',
         2,
         'Conocimientos de Java, SQL y Git.',
         'Sevilla - Avenida de la Innovación'),

        ('empresa.indra@fpconnect.test',
         'Programación y mantenimiento de sistemas',
         'Mantenimiento de aplicaciones',
         'Apoyo en la revisión, corrección y mantenimiento de aplicaciones informáticas utilizadas en proyectos de la empresa.',
         1,
         'Fundamentos de programación y bases de datos relacionales.',
         'Sevilla - Avenida de la Innovación'),

        ('empresa.ayesa@fpconnect.test',
         'Desarrollo backend con Spring Boot',
         'Backend',
         'Participación en el desarrollo de servicios backend y API REST. El estudiante colaborará en pequeñas tareas de programación y pruebas.',
         2,
         'Java, orientación a objetos y conocimientos básicos de SQL.',
         'Sevilla - Parque Científico y Tecnológico Cartuja'),

        ('empresa.ayesa@fpconnect.test',
         'Desarrollo de aplicaciones web',
         'Desarrollo web',
         'Apoyo en la creación y mantenimiento de aplicaciones web, trabajando tanto con la parte visual como con la lógica de la aplicación.',
         1,
         'HTML, CSS, JavaScript y fundamentos de programación.',
         'Sevilla - Parque Científico y Tecnológico Cartuja'),

        ('empresa.accenture@fpconnect.test',
         'Desarrollo de aplicaciones Android',
         'Desarrollo móvil',
         'Colaboración en el desarrollo de aplicaciones móviles Android y en la mejora de funcionalidades de proyectos existentes.',
         2,
         'Kotlin o Java, Android Studio y conocimientos básicos de interfaces.',
         'Sevilla - Parque Científico y Tecnológico Cartuja'),

        ('empresa.accenture@fpconnect.test',
         'Automatización de pruebas',
         'QA y testing',
         'Apoyo en la preparación y ejecución de pruebas de software para comprobar el correcto funcionamiento de aplicaciones.',
         1,
         'Conocimientos básicos de programación y capacidad para documentar errores.',
         'Sevilla - Parque Científico y Tecnológico Cartuja'),

        ('empresa.sopra@fpconnect.test',
         'Programación Java',
         'Desarrollo de software',
         'Participación en tareas de desarrollo de software, corrección de errores y mantenimiento de aplicaciones utilizadas en proyectos reales.',
         2,
         'Java, SQL y programación orientada a objetos.',
         'Sevilla - Isla de la Cartuja'),

        ('empresa.sopra@fpconnect.test',
         'Análisis y soporte de aplicaciones',
         'Soporte técnico',
         'Colaboración en la resolución de incidencias, comprobación de aplicaciones y elaboración de documentación técnica.',
         1,
         'Conocimientos de sistemas, bases de datos y programación.',
         'Sevilla - Isla de la Cartuja'),

        ('empresa.guadaltel@fpconnect.test',
         'Desarrollo de soluciones web',
         'Desarrollo web',
         'Apoyo en el desarrollo y mantenimiento de soluciones web y aplicaciones destinadas a la gestión de información.',
         2,
         'HTML, CSS, JavaScript y conocimientos de programación backend.',
         'Sevilla - Centro'),

        ('empresa.guadaltel@fpconnect.test',
         'Gestión de bases de datos',
         'Bases de datos',
         'Colaboración en consultas SQL, revisión de datos y mantenimiento de bases de datos utilizadas por distintas aplicaciones.',
         1,
         'SQL, modelo relacional y conocimientos básicos de PostgreSQL.',
         'Sevilla - Centro'),

        ('empresa.isotrol@fpconnect.test',
         'Desarrollo de software para energía',
         'Desarrollo de software',
         'Participación en el desarrollo y mantenimiento de herramientas informáticas relacionadas con la gestión y monitorización de sistemas energéticos.',
         2,
         'Java, SQL y fundamentos de programación.',
         'Sevilla - Parque Científico y Tecnológico Cartuja'),

        ('empresa.isotrol@fpconnect.test',
         'Aplicaciones de monitorización',
         'Desarrollo de aplicaciones',
         'Apoyo en la creación de funcionalidades para aplicaciones de monitorización y visualización de información.',
         1,
         'Programación, bases de datos y conocimientos básicos de interfaces.',
         'Sevilla - Parque Científico y Tecnológico Cartuja'),

        ('empresa.soltel@fpconnect.test',
         'Programación Java y SQL',
         'Desarrollo de software',
         'Colaboración en proyectos de desarrollo de aplicaciones, realizando tareas de programación, consultas a bases de datos y pruebas.',
         2,
         'Java, SQL y Git.',
         'Sevilla - Parque Científico y Tecnológico Cartuja'),

        ('empresa.soltel@fpconnect.test',
         'Desarrollo de servicios web',
         'Desarrollo web',
         'Apoyo en la creación y mantenimiento de servicios web y funcionalidades para aplicaciones empresariales.',
         1,
         'Java, HTML, CSS y conocimientos básicos de API REST.',
         'Sevilla - Parque Científico y Tecnológico Cartuja'),

        ('empresa.gmv@fpconnect.test',
         'Desarrollo de herramientas internas',
         'Desarrollo de software',
         'Participación en el desarrollo de herramientas internas y utilidades para apoyar los proyectos tecnológicos de la empresa.',
         2,
         'Java, bases de datos y programación orientada a objetos.',
         'Sevilla - Isla de la Cartuja'),

        ('empresa.gmv@fpconnect.test',
         'Pruebas de software',
         'QA y testing',
         'Apoyo en la validación de aplicaciones, ejecución de pruebas y documentación de resultados.',
         1,
         'Fundamentos de programación, pruebas y documentación técnica.',
         'Sevilla - Isla de la Cartuja')
) AS datos(email, puesto, area, descripcion, numero_plazas,
           requisitos, ubicacion)
JOIN usuario u
    ON LOWER(u.email) = LOWER(datos.email)
JOIN empresa em
    ON em.id_usuario = u.id_usuario
WHERE NOT EXISTS (
    SELECT 1
    FROM oferta o
    WHERE o.id_usuario_empresa = u.id_usuario
      AND o.puesto = datos.puesto
);

INSERT INTO solicitud
    (id_usuario_estudiante, id_oferta, estado_actual, resultado)
SELECT
    e.id_usuario,
    o.id_oferta,
    datos.estado,
    datos.resultado
FROM (
    VALUES
        ('empresa.nttdata@fpconnect.test',
         'Desarrollo de aplicaciones Java',
         'ENVIADA'::estado_solicitud_enum,
         'PENDIENTE'::resultado_solicitud_enum),

        ('empresa.indra@fpconnect.test',
         'Desarrollo de aplicaciones empresariales',
         'EN_REVISION'::estado_solicitud_enum,
         'PENDIENTE'::resultado_solicitud_enum),

        ('empresa.ayesa@fpconnect.test',
         'Desarrollo backend con Spring Boot',
         'RESUELTA'::estado_solicitud_enum,
         'ACEPTADA'::resultado_solicitud_enum),

        ('empresa.accenture@fpconnect.test',
         'Desarrollo de aplicaciones Android',
         'RESUELTA'::estado_solicitud_enum,
         'RECHAZADA'::resultado_solicitud_enum)
) AS datos(email_empresa, puesto, estado, resultado)
JOIN usuario ue
    ON LOWER(ue.email) = LOWER(datos.email_empresa)
JOIN oferta o
    ON o.id_usuario_empresa = ue.id_usuario
   AND o.puesto = datos.puesto
JOIN usuario us
    ON LOWER(us.email) = LOWER('estudiante.demo@fpconnect.test')
JOIN estudiante e
    ON e.id_usuario = us.id_usuario
ON CONFLICT (id_usuario_estudiante, id_oferta) DO NOTHING;


COMMIT;

SELECT
    em.nombre AS empresa,
    em.ciudad,
    COUNT(o.id_oferta) AS numero_ofertas
FROM empresa em
LEFT JOIN oferta o
    ON o.id_usuario_empresa = em.id_usuario
GROUP BY em.id_usuario, em.nombre, em.ciudad
ORDER BY em.nombre;


SELECT
    o.id_oferta,
    em.nombre AS empresa,
    o.puesto,
    o.area,
    o.estudios,
    o.estado
FROM oferta o
JOIN empresa em
    ON em.id_usuario = o.id_usuario_empresa
ORDER BY em.nombre, o.puesto;


SELECT
    s.id_solicitud,
    em.nombre AS empresa,
    o.puesto,
    s.estado_actual,
    s.resultado
FROM solicitud s
JOIN oferta o
    ON o.id_oferta = s.id_oferta
JOIN empresa em
    ON em.id_usuario = o.id_usuario_empresa
JOIN estudiante e
    ON e.id_usuario = s.id_usuario_estudiante
JOIN usuario u
    ON u.id_usuario = e.id_usuario
WHERE LOWER(u.email) = LOWER('estudiante.demo@fpconnect.test')
ORDER BY s.id_solicitud;

SELECT
    h.nombre AS habilidad
FROM estudiante_habilidad eh
JOIN habilidad h
    ON h.id_habilidad = eh.id_habilidad
JOIN estudiante e
    ON e.id_usuario = eh.id_usuario_estudiante
JOIN usuario u
    ON u.id_usuario = e.id_usuario
WHERE LOWER(u.email) = LOWER('estudiante.demo@fpconnect.test')
ORDER BY h.nombre;

-- Comprobar los alumnos vinculados al Centro FP de Pruebas
SELECT
    e.nombre,
    e.apellido1,
    e.apellido2,
    e.estudios,
    c.nombre AS centro_educativo
FROM estudiante e
JOIN centro_educativo c ON c.id_usuario = e.id_usuario_centro
JOIN usuario uc ON uc.id_usuario = c.id_usuario
WHERE LOWER(uc.email) = LOWER('centro.demo@fpconnect.test')
ORDER BY e.id_usuario;
