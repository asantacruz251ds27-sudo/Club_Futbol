package com.club.futbol.data;

import android.content.ContentValues;
import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.res.Resources;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import com.club.futbol.R;
import com.club.futbol.data.DbContract.CampeonatoT;
import com.club.futbol.data.DbContract.EquipoT;
import com.club.futbol.data.DbContract.InscripcionT;
import com.club.futbol.data.DbContract.PersonaT;
import com.club.futbol.data.DbContract.UsuarioT;
import com.club.futbol.model.Rol;
import com.club.futbol.util.PasswordUtils;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.LocalDate;

/** Crea y versiona la base de datos SQLite (patrón Singleton). */
public class DbHelper extends SQLiteOpenHelper {

    private static final boolean CARGAR_DATOS_DE_PRUEBA = true;
    public static final String ADMIN_EMAIL = "admin@clubfutbol.pe";
    private static final String TAG = "ClubFutbol";
    private static final SecureRandom RANDOM = new SecureRandom();

    private static final String CLAVE_ADMIN_PRUEBA = "Admin2026";
    private static final String CLAVE_DELEGADO_PRUEBA = "Delegado2026";
    private static final String CLAVE_JUGADOR_PRUEBA = "Jugador2026";

    private static volatile DbHelper instancia;
    private final boolean depuracion;
    private final Context contexto;

    public static DbHelper get(Context context) {
        if (instancia == null) {
            synchronized (DbHelper.class) {
                if (instancia == null) {
                    instancia = new DbHelper(context.getApplicationContext());
                }
            }
        }
        return instancia;
    }

    private DbHelper(Context context) {
        super(context, DbContract.DB_NOMBRE, null, DbContract.DB_VERSION);
        this.contexto = context;
        this.depuracion = (context.getApplicationInfo().flags & ApplicationInfo.FLAG_DEBUGGABLE) != 0;
    }

    private String claveInicial(String claveDePrueba) {
        return depuracion ? claveDePrueba : generarClaveInicial();
    }

    static String generarClaveInicial() {
        String letras = "ABCDEFGHJKMNPQRSTUVWXYZabcdefghjkmnpqrstuvwxyz";
        String digitos = "23456789";
        String todas = letras + digitos;
        StringBuilder sb = new StringBuilder(10);
        sb.append(letras.charAt(RANDOM.nextInt(letras.length())));
        sb.append(digitos.charAt(RANDOM.nextInt(digitos.length())));
        for (int i = 0; i < 8; i++) sb.append(todas.charAt(RANDOM.nextInt(todas.length())));
        return sb.toString();
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(DbContract.SQL_CREAR_PERSONA);
        db.execSQL(DbContract.SQL_CREAR_USUARIO);
        db.execSQL(DbContract.SQL_INDICE_PERSONA_NOMBRE);
        crearModuloCampeonato(db);

        StringBuilder cuentas = new StringBuilder();
        long adminId = registrarCuenta(db, ADMIN_EMAIL, CLAVE_ADMIN_PRUEBA, Rol.ADMIN, null, cuentas);

        if (CARGAR_DATOS_DE_PRUEBA) {
            cargarDatosDePrueba(db, adminId, cuentas);
        }

        if (depuracion) {
            Log.w(TAG, "Cuentas iniciales:\n" + cuentas);
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) crearModuloCampeonato(db);
        else if (oldVersion < 3) crearPlantilla(db);
    }

    private void crearModuloCampeonato(SQLiteDatabase db) {
        db.execSQL(DbContract.SQL_CREAR_CAMPEONATO);
        db.execSQL(DbContract.SQL_CREAR_EQUIPO);
        db.execSQL(DbContract.SQL_CREAR_INSCRIPCION);
        db.execSQL(DbContract.SQL_INDICE_INSCRIPCION_EQUIPO);
        crearPlantilla(db);
    }

    private void crearPlantilla(SQLiteDatabase db) {
        db.execSQL(DbContract.SQL_CREAR_PLANTILLA);
        db.execSQL(DbContract.SQL_INDICE_PLANTILLA_PERSONA);
    }

    private void ejecutarDatosDePrueba(SQLiteDatabase db) {
        StringBuilder sql = new StringBuilder();
        try (InputStream in = contexto.getResources().openRawResource(R.raw.datos_prueba);
             BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String linea;
            while ((linea = r.readLine()) != null) {
                if (!linea.trim().startsWith("--")) sql.append(linea).append('\n');
            }
        } catch (IOException | Resources.NotFoundException e) {
            Log.e(TAG, "No se pudo leer datos_prueba.sql", e);
            return;
        }
        for (String sentencia : sql.toString().split(";")) {
            String s = sentencia.trim();
            if (s.isEmpty()) continue;
            try {
                db.execSQL(s);
            } catch (SQLException e) {
                Log.e(TAG, "Dato de prueba omitido: " + s, e);
            }
        }
    }

    // ---------------------------------------------------------------- datos iniciales

    private void cargarDatosDePrueba(SQLiteDatabase db, long adminId, StringBuilder cuentas) {
        // Jugadores y delegados renovados
        long p1 = insertarPersona(db, "46102030", "Mateo", "Quispe Cárdenas", "1999-04-18", true, true, false, "PORTERO", null, null, false);
        insertarPersona(db, "47203040", "Sebastián", "Huamán Condori", "2001-08-11", true, true, false, "DEFENSA", null, null, false);
        String fechaMenor = LocalDate.now().minusYears(15).minusMonths(3).toString();
        insertarPersona(db, "73102030", "Thiago", "Apaza Mamani", fechaMenor, true, true, false, "DELANTERO", null, null, true);
        long p4 = insertarPersona(db, "42102030", "Valeria", "Sánchez Ortega", "1987-06-20", true, false, true, null, "984112233", "valeria.sanchez@correo.pe", false);
        insertarPersona(db, "43102030", "Rodrigo", "Chávez Bendezú", "1984-02-14", true, true, true, "MEDIOCAMPISTA", "984445566", "rodrigo.chavez@correo.pe", false);
        insertarPersona(db, "48102030", "Fernando", "Puma Ttito", "1996-11-02", false, true, false, "DELANTERO", null, null, false);

        // Cuentas de prueba (delegado y jugador)
        registrarCuenta(db, "delegado@clubfutbol.pe", CLAVE_DELEGADO_PRUEBA, Rol.DELEGADO, p4, cuentas);
        registrarCuenta(db, "jugador@clubfutbol.pe", CLAVE_JUGADOR_PRUEBA, Rol.JUGADOR, p1, cuentas);

        // Campeonatos y equipos propios
        long copaApertura = insertarCampeonato(db, "Copa Apertura 2026", "Apertura", 2026, "2026-03-01", "2026-06-30", 3, 1, "EN_CURSO");
        insertarCampeonato(db, "Torneo Clausura 2025", "Clausura", 2025, "2025-08-01", "2025-11-30", 3, 1, "FINALIZADO");

        long equipoA = insertarEquipo(db, "Real Cusco FC", "42102030", "ACTIVO");
        long equipoB = insertarEquipo(db, "Sport Wanchaq", "43102030", "ACTIVO");

        insertarInscripcion(db, copaApertura, equipoA, adminId);
        insertarInscripcion(db, copaApertura, equipoB, adminId);

        // Carga el resto desde res/raw/datos_prueba.sql
        ejecutarDatosDePrueba(db);
    }

    private long registrarCuenta(SQLiteDatabase db, String email, String clavePrueba, String rol, Long personaId, StringBuilder cuentas) {
        String clave = claveInicial(clavePrueba);
        cuentas.append(email).append("  ").append(clave).append('\n');
        return insertarUsuario(db, email, clave, rol, personaId, true);
    }

    private long insertarCampeonato(SQLiteDatabase db, String denominacion, String temporada, int anio,
                                    String inicio, String fin, int victoria, int empate, String estado) {
        ContentValues v = new ContentValues();
        v.put(CampeonatoT.DENOMINACION, denominacion);
        v.put(CampeonatoT.TEMPORADA, temporada);
        v.put(CampeonatoT.ANIO, anio);
        v.put(CampeonatoT.FECHA_INICIO, inicio);
        v.put(CampeonatoT.FECHA_FIN, fin);
        v.put(CampeonatoT.PUNTOS_VICTORIA, victoria);
        v.put(CampeonatoT.PUNTOS_EMPATE, empate);
        v.put(CampeonatoT.ESTADO, estado);
        return db.insertOrThrow(CampeonatoT.TABLA, null, v);
    }

    private long insertarEquipo(SQLiteDatabase db, String nombre, String dniDelegado, String estado) {
        ContentValues v = new ContentValues();
        v.put(EquipoT.NOMBRE, nombre);
        v.put(EquipoT.DNI_DELEGADO, dniDelegado);
        v.put(EquipoT.ESTADO, estado);
        return db.insertOrThrow(EquipoT.TABLA, null, v);
    }

    private void insertarInscripcion(SQLiteDatabase db, long campeonatoId, long equipoId, long usuarioId) {
        ContentValues v = new ContentValues();
        v.put(InscripcionT.ID_CAMPEONATO, campeonatoId);
        v.put(InscripcionT.ID_EQUIPO, equipoId);
        v.put(InscripcionT.REGISTRADO_POR, usuarioId);
        db.insertOrThrow(InscripcionT.TABLA, null, v);
    }

    private long insertarPersona(SQLiteDatabase db, String dni, String nombre, String apellidos,
                                 String fechaNac, boolean activo, boolean jugador, boolean delegado,
                                 String posicion, String telefono, String correo, boolean consentimiento) {
        ContentValues v = new ContentValues();
        v.put(PersonaT.DNI, dni);
        v.put(PersonaT.NOMBRE, nombre);
        v.put(PersonaT.APELLIDOS, apellidos);
        v.put(PersonaT.FECHA_NACIMIENTO, fechaNac);
        v.put(PersonaT.ACTIVO, activo ? 1 : 0);
        v.put(PersonaT.ES_JUGADOR, jugador ? 1 : 0);
        v.put(PersonaT.ES_DELEGADO, delegado ? 1 : 0);
        v.put(PersonaT.POSICION, posicion);
        v.put(PersonaT.TELEFONO, telefono);
        v.put(PersonaT.CORREO, correo);
        v.put(PersonaT.CONSENTIMIENTO, consentimiento ? 1 : 0);
        return db.insertOrThrow(PersonaT.TABLA, null, v);
    }

    private long insertarUsuario(SQLiteDatabase db, String email, String clave, String rol,
                                 Long personaId, boolean debeCambiar) {
        String salt = PasswordUtils.generarSalt();
        ContentValues v = new ContentValues();
        v.put(UsuarioT.EMAIL, email);
        v.put(UsuarioT.PASSWORD_SALT, salt);
        v.put(UsuarioT.PASSWORD_HASH, PasswordUtils.hash(clave, salt));
        v.put(UsuarioT.ROL, rol);
        v.put(UsuarioT.DEBE_CAMBIAR_CLAVE, debeCambiar ? 1 : 0);
        if (personaId == null) v.putNull(UsuarioT.PERSONA_ID);
        else v.put(UsuarioT.PERSONA_ID, personaId);
        return db.insertOrThrow(UsuarioT.TABLA, null, v);
    }
}