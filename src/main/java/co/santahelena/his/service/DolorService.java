package co.santahelena.his.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import co.santahelena.his.model.Paciente;
import co.santahelena.his.model.RegistroDolor;
import co.santahelena.his.repo.DolorRepo;
import co.santahelena.his.util.ReglaException;

/** Mapa corporal del dolor: zonas anatómicas y registro de dolor por paciente. */
@Service
public class DolorService {

    public static class Zona {
        public final String codigo;
        public final String nombre;
        public final String vista;
        public final int x;
        public final int y;
        public final int r;

        Zona(String codigo, String nombre, String vista, int x, int y, int r) {
            this.codigo = codigo;
            this.nombre = nombre;
            this.vista = vista;
            this.x = x;
            this.y = y;
            this.r = r;
        }
    }

    /**
     * Coordenadas sobre una figura de 200 x 420. En la vista anterior el lado derecho del paciente
     * queda a la izquierda de quien mira; en la posterior, a la derecha.
     */
    public static final List<Zona> ZONAS = new ArrayList<>();

    private static void z(String c, String n, String v, int x, int y, int r) {
        ZONAS.add(new Zona(c, n, v, x, y, r));
    }

    static {
        z("CABEZA", "Cabeza", "ANTERIOR", 100, 34, 20);
        z("CUELLO", "Cuello", "ANTERIOR", 100, 74, 10);
        z("HOMBRO_D", "Hombro derecho", "ANTERIOR", 62, 98, 12);
        z("HOMBRO_I", "Hombro izquierdo", "ANTERIOR", 138, 98, 12);
        z("TORAX_D", "Tórax derecho", "ANTERIOR", 82, 120, 15);
        z("TORAX_I", "Tórax izquierdo (precordio)", "ANTERIOR", 118, 120, 15);
        z("HIPOCONDRIO_D", "Hipocondrio derecho", "ANTERIOR", 80, 152, 11);
        z("EPIGASTRIO", "Epigastrio", "ANTERIOR", 100, 150, 10);
        z("HIPOCONDRIO_I", "Hipocondrio izquierdo", "ANTERIOR", 120, 152, 11);
        z("MESOGASTRIO", "Mesogastrio (periumbilical)", "ANTERIOR", 100, 176, 11);
        z("FOSA_ILIACA_D", "Fosa ilíaca derecha", "ANTERIOR", 80, 198, 11);
        z("HIPOGASTRIO", "Hipogastrio", "ANTERIOR", 100, 204, 10);
        z("FOSA_ILIACA_I", "Fosa ilíaca izquierda", "ANTERIOR", 120, 198, 11);
        z("BRAZO_D", "Brazo derecho", "ANTERIOR", 48, 140, 11);
        z("BRAZO_I", "Brazo izquierdo", "ANTERIOR", 152, 140, 11);
        z("ANTEBRAZO_D", "Antebrazo derecho", "ANTERIOR", 40, 198, 10);
        z("ANTEBRAZO_I", "Antebrazo izquierdo", "ANTERIOR", 160, 198, 10);
        z("MANO_D", "Mano derecha", "ANTERIOR", 36, 244, 10);
        z("MANO_I", "Mano izquierda", "ANTERIOR", 164, 244, 10);
        z("MUSLO_D", "Muslo derecho", "ANTERIOR", 84, 262, 14);
        z("MUSLO_I", "Muslo izquierdo", "ANTERIOR", 116, 262, 14);
        z("RODILLA_D", "Rodilla derecha", "ANTERIOR", 84, 314, 10);
        z("RODILLA_I", "Rodilla izquierda", "ANTERIOR", 116, 314, 10);
        z("PIERNA_D", "Pierna derecha", "ANTERIOR", 84, 352, 11);
        z("PIERNA_I", "Pierna izquierda", "ANTERIOR", 116, 352, 11);
        z("PIE_D", "Pie derecho", "ANTERIOR", 82, 400, 9);
        z("PIE_I", "Pie izquierdo", "ANTERIOR", 118, 400, 9);

        z("NUCA", "Nuca", "POSTERIOR", 100, 74, 10);
        z("DORSAL", "Región dorsal (espalda alta)", "POSTERIOR", 100, 125, 18);
        z("LUMBAR_I", "Región lumbar izquierda", "POSTERIOR", 84, 178, 12);
        z("LUMBAR_D", "Región lumbar derecha", "POSTERIOR", 116, 178, 12);
        z("SACRO", "Región sacra", "POSTERIOR", 100, 204, 10);
        z("GLUTEO_I", "Glúteo izquierdo", "POSTERIOR", 84, 226, 12);
        z("GLUTEO_D", "Glúteo derecho", "POSTERIOR", 116, 226, 12);
        z("PANTORRILLA_I", "Pantorrilla izquierda", "POSTERIOR", 84, 352, 11);
        z("PANTORRILLA_D", "Pantorrilla derecha", "POSTERIOR", 116, 352, 11);
    }

    public static final List<String> TIPOS = List.of("Punzante", "Opresivo", "Quemante", "Cólico", "Sordo", "Pulsátil", "Irradiado", "Eléctrico");

    public static Zona zona(String codigo) {
        for (Zona z : ZONAS) {
            if (z.codigo.equals(codigo)) {
                return z;
            }
        }
        return null;
    }

    private final DolorRepo repo;
    private final AuditoriaService auditoria;
    private final SesionService sesion;

    public DolorService(DolorRepo repo, AuditoriaService auditoria, SesionService sesion) {
        this.repo = repo;
        this.auditoria = auditoria;
        this.sesion = sesion;
    }

    public List<RegistroDolor> activos(String pacienteId) {
        return repo.findByPacienteIdAndActivoTrueOrderByIntensidadDesc(pacienteId);
    }

    public List<RegistroDolor> historial(String pacienteId) {
        return repo.findByPacienteIdOrderByFechaDesc(pacienteId);
    }

    public static RegistroDolor nuevo(Paciente p, Zona z, int intensidad, String tipo, String inicio, String descripcion, String quien) {
        RegistroDolor d = new RegistroDolor();
        d.pacienteId = p.id;
        d.pacienteNombre = p.nombreCompleto();
        d.zona = z.codigo;
        d.zonaNombre = z.nombre;
        d.vista = z.vista;
        d.x = z.x;
        d.y = z.y;
        d.intensidad = intensidad;
        d.tipo = tipo;
        d.inicio = inicio;
        d.descripcion = descripcion;
        d.registradoPor = quien;
        return d;
    }

    public RegistroDolor registrar(Paciente p, String zona, Integer intensidad, String tipo, String inicio, String descripcion) {
        Zona z = zona(zona);
        if (z == null) {
            throw new ReglaException("Seleccione la zona del dolor tocando la figura o en la lista.");
        }
        if (intensidad == null || intensidad < 1 || intensidad > 10) {
            throw new ReglaException("La intensidad debe estar entre 1 y 10 (escala EVA).");
        }
        for (RegistroDolor d : activos(p.id)) {
            if (d.zona.equals(z.codigo)) {
                throw new ReglaException("Ya hay un dolor activo en " + z.nombre + ". Márquelo como resuelto antes de registrar uno nuevo.");
            }
        }
        RegistroDolor d = repo.save(nuevo(p, z, intensidad, tipo, inicio, descripcion, sesion.nombre()));
        auditoria.registrar("DOLOR_REGISTRADO", "mapa corporal", p, z.nombre + " EVA " + intensidad + "/10");
        return d;
    }

    public RegistroDolor resolver(String id) {
        RegistroDolor d = repo.findById(id).orElseThrow(() -> new ReglaException("Registro de dolor no encontrado."));
        if (!d.activo) {
            throw new ReglaException("Ese dolor ya estaba marcado como resuelto.");
        }
        d.activo = false;
        d.resueltoEn = LocalDateTime.now();
        d.resueltoPor = sesion.nombre();
        repo.save(d);
        auditoria.registrar("DOLOR_RESUELTO", "mapa corporal", d.pacienteId, d.pacienteNombre, d.zonaNombre);
        return d;
    }
}
