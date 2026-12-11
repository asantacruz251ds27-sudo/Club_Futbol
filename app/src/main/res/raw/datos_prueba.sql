-- =====================================================================
-- Datos de prueba: Club Futbol (versión reducida y personalizada)
-- Cada sentencia termina en ';'. No incluir ';' dentro de los textos.
-- =====================================================================

-- Delegados y jugadores esenciales
INSERT OR IGNORE INTO persona (dni,nombre,apellidos,fecha_nacimiento,activo,es_jugador,es_delegado,telefono,correo,consentimiento_adulto) VALUES ('43218765','María','Lozano Ccama','1980-04-10',1,0,1,'987654321','maria.lozano@correo.pe',0);
INSERT OR IGNORE INTO persona (dni,nombre,apellidos,fecha_nacimiento,activo,es_jugador,es_delegado,telefono,correo,consentimiento_adulto) VALUES ('44556677','Javier','Torres Huamán','1975-09-21',1,0,1,'912345678','javier.torres@correo.pe',0);

INSERT OR IGNORE INTO persona (dni,nombre,apellidos,fecha_nacimiento,activo,es_jugador,es_delegado,posicion,consentimiento_adulto) VALUES ('70111001','Renzo','Castro Vilca','2001-03-12',1,1,0,'DELANTERO',0);
INSERT OR IGNORE INTO persona (dni,nombre,apellidos,fecha_nacimiento,activo,es_jugador,es_delegado,posicion,consentimiento_adulto) VALUES ('70111002','Kevin','Ramos Ticona','2000-08-05',1,1,0,'MEDIOCAMPISTA',0);
INSERT OR IGNORE INTO persona (dni,nombre,apellidos,fecha_nacimiento,activo,es_jugador,es_delegado,posicion,consentimiento_adulto) VALUES ('70111003','Anthony','Flores Chávez','1999-12-19',1,1,0,'DEFENSA',0);
INSERT OR IGNORE INTO persona (dni,nombre,apellidos,fecha_nacimiento,activo,es_jugador,es_delegado,posicion,consentimiento_adulto) VALUES ('70111004','Bryan','Mamani Quispe','2002-06-30',1,1,0,'PORTERO',0);
INSERT OR IGNORE INTO persona (dni,nombre,apellidos,fecha_nacimiento,activo,es_jugador,es_delegado,posicion,consentimiento_adulto) VALUES ('70111005','Jhonatan','Cárdenas Silva','1998-04-22',1,1,0,'DELANTERO',0);
INSERT OR IGNORE INTO persona (dni,nombre,apellidos,fecha_nacimiento,activo,es_jugador,es_delegado,posicion,consentimiento_adulto) VALUES ('70111011','Marco','Lazo Gutiérrez','2002-02-25',1,1,0,'PORTERO',0);

-- Equipos nuevos con nombres distintos
INSERT OR IGNORE INTO equipo (dni_delegado,nombre,estado) VALUES ('43218765','Inti Raymi FC','ACTIVO');
INSERT OR IGNORE INTO equipo (dni_delegado,nombre,estado) VALUES ('44556677','Atlético Sacsayhuamán','ACTIVO');

-- Campeonato adicional en estado PLANIFICADO
INSERT INTO campeonato (denominacion,temporada,anio,fecha_inicio,fecha_fin,puntos_victoria,puntos_empate,estado) SELECT 'Copa Clausura 2026','Clausura',2026,'2026-07-01','2026-12-31',3,1,'PLANIFICADO' WHERE NOT EXISTS (SELECT 1 FROM campeonato WHERE denominacion='Copa Clausura 2026' AND anio=2026);

-- Inscripciones de los nuevos equipos a los campeonatos
INSERT OR IGNORE INTO inscripcion_equipo (id_campeonato,id_equipo,registrado_por) SELECT c.id_campeonato, e.id_equipo, (SELECT id FROM usuario WHERE email='admin@clubfutbol.pe') FROM campeonato c, equipo e WHERE c.denominacion='Copa Apertura 2026' AND e.nombre='Inti Raymi FC';
INSERT OR IGNORE INTO inscripcion_equipo (id_campeonato,id_equipo,registrado_por) SELECT c.id_campeonato, e.id_equipo, (SELECT id FROM usuario WHERE email='admin@clubfutbol.pe') FROM campeonato c, equipo e WHERE c.denominacion='Copa Apertura 2026' AND e.nombre='Atlético Sacsayhuamán';
INSERT OR IGNORE INTO inscripcion_equipo (id_campeonato,id_equipo,registrado_por) SELECT c.id_campeonato, e.id_equipo, (SELECT id FROM usuario WHERE email='admin@clubfutbol.pe') FROM campeonato c, equipo e WHERE c.denominacion='Copa Clausura 2026' AND e.nombre='Inti Raymi FC';
INSERT OR IGNORE INTO inscripcion_equipo (id_campeonato,id_equipo,registrado_por) SELECT c.id_campeonato, e.id_equipo, (SELECT id FROM usuario WHERE email='admin@clubfutbol.pe') FROM campeonato c, equipo e WHERE c.denominacion='Copa Clausura 2026' AND e.nombre='Atlético Sacsayhuamán';

-- Plantillas vinculadas a los nuevos equipos
INSERT OR IGNORE INTO plantilla (id_campeonato,id_equipo,id_persona,dorsal) SELECT ic.id_campeonato, ic.id_equipo, p.id, 1 FROM inscripcion_equipo ic JOIN campeonato c ON c.id_campeonato=ic.id_campeonato JOIN equipo e ON e.id_equipo=ic.id_equipo, persona p WHERE c.denominacion='Copa Apertura 2026' AND e.nombre='Inti Raymi FC' AND p.dni='70111004';
INSERT OR IGNORE INTO plantilla (id_campeonato,id_equipo,id_persona,dorsal) SELECT ic.id_campeonato, ic.id_equipo, p.id, 4 FROM inscripcion_equipo ic JOIN campeonato c ON c.id_campeonato=ic.id_campeonato JOIN equipo e ON e.id_equipo=ic.id_equipo, persona p WHERE c.denominacion='Copa Apertura 2026' AND e.nombre='Inti Raymi FC' AND p.dni='70111003';
INSERT OR IGNORE INTO plantilla (id_campeonato,id_equipo,id_persona,dorsal) SELECT ic.id_campeonato, ic.id_equipo, p.id, 8 FROM inscripcion_equipo ic JOIN campeonato c ON c.id_campeonato=ic.id_campeonato JOIN equipo e ON e.id_equipo=ic.id_equipo, persona p WHERE c.denominacion='Copa Apertura 2026' AND e.nombre='Inti Raymi FC' AND p.dni='70111002';
INSERT OR IGNORE INTO plantilla (id_campeonato,id_equipo,id_persona,dorsal) SELECT ic.id_campeonato, ic.id_equipo, p.id, 9 FROM inscripcion_equipo ic JOIN campeonato c ON c.id_campeonato=ic.id_campeonato JOIN equipo e ON e.id_equipo=ic.id_equipo, persona p WHERE c.denominacion='Copa Apertura 2026' AND e.nombre='Inti Raymi FC' AND p.dni='70111001';

INSERT OR IGNORE INTO plantilla (id_campeonato,id_equipo,id_persona,dorsal) SELECT ic.id_campeonato, ic.id_equipo, p.id, 1 FROM inscripcion_equipo ic JOIN campeonato c ON c.id_campeonato=ic.id_campeonato JOIN equipo e ON e.id_equipo=ic.id_equipo, persona p WHERE c.denominacion='Copa Apertura 2026' AND e.nombre='Atlético Sacsayhuamán' AND p.dni='70111011';
INSERT OR IGNORE INTO plantilla (id_campeonato,id_equipo,id_persona,dorsal) SELECT ic.id_campeonato, ic.id_equipo, p.id, 7 FROM inscripcion_equipo ic JOIN campeonato c ON c.id_campeonato=ic.id_campeonato JOIN equipo e ON e.id_equipo=ic.id_equipo, persona p WHERE c.denominacion='Copa Apertura 2026' AND e.nombre='Atlético Sacsayhuamán' AND p.dni='70111005';