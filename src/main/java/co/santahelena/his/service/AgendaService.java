package co.santahelena.his.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;

import co.santahelena.his.model.Agenda;
import co.santahelena.his.model.Cita;
import co.santahelena.his.model.Paciente;
import co.santahelena.his.repo.AgendaRepo;
import co.santahelena.his.repo.CitaRepo;
import co.santahelena.his.util.ReglaException;
import co.santahelena.his.util.Reglas;

@Service
public class AgendaService {
    private final AgendaRepo agendas;
    private final CitaRepo citas;
    private final PacienteService pacientes;
    private final AuditoriaService auditoria;
    private final SesionService sesion;

    public AgendaService(AgendaRepo agendas, CitaRepo citas, PacienteService pacientes, AuditoriaService auditoria, SesionService sesion) {
        this.agendas = agendas;
        this.citas = citas;
        this.pacientes = pacientes;
        this.auditoria = auditoria;
        this.sesion = sesion;
    }

    public Agenda agenda(String id) {
        return agendas.findById(id).orElseThrow(() -> new ReglaException("La agenda no existe."));
    }

    private void bloque(List<LocalDateTime> r, LocalDate fecha, String ini, String fin, int dur) {
        if (ini == null || fin == null || ini.isBlank() || fin.isBlank()) {
            return;
        }
        LocalTime t = LocalTime.parse(ini);
        LocalTime f = LocalTime.parse(fin);
        while (!t.plusMinutes(dur).isAfter(f)) {
            r.add(fecha.atTime(t));
            t = t.plusMinutes(dur);
        }
    }

    /** Franjas libres de una agenda para una fecha (excluye ocupadas y horas pasadas). */
    public List<LocalDateTime> franjasLibres(Agenda a, LocalDate fecha) {
        List<LocalDateTime> r = new ArrayList<>();
        if (fecha == null || !a.dias.contains(fecha.getDayOfWeek().getValue())) {
            return r;
        }
        bloque(r, fecha, a.mananaInicio, a.mananaFin, a.duracionMinutos);
        bloque(r, fecha, a.tardeInicio, a.tardeFin, a.duracionMinutos);
        Set<LocalDateTime> ocupadas = new HashSet<>();
        for (Cita c : citas.findByProfesionalIdAndFechaHoraBetween(a.profesionalId, fecha.atStartOfDay(), fecha.plusDays(1).atStartOfDay())) {
            if (!"CANCELADA".equals(c.estado)) {
                ocupadas.add(c.fechaHora);
            }
        }
        LocalDateTime ahora = LocalDateTime.now();
        r.removeIf(t -> ocupadas.contains(t) || t.isBefore(ahora));
        return r;
    }

    public Cita asignar(String pacienteId, String agendaId, LocalDateTime fechaHora, String canal, String tipo) {
        Paciente p = pacientes.obtener(pacienteId);
        Agenda a = agenda(agendaId);
        if (fechaHora == null) {
            throw new ReglaException("Seleccione la franja horaria.");
        }
        if (!franjasLibres(a, fechaHora.toLocalDate()).contains(fechaHora)) {
            throw new ReglaException("La franja seleccionada ya no está disponible. Elija otra.");
        }
        for (Cita c : citas.findByPacienteIdAndFechaHoraBetween(p.id, fechaHora.minusMinutes(1), fechaHora.plusMinutes(a.duracionMinutos))) {
            if (!"CANCELADA".equals(c.estado)) {
                throw new ReglaException("El paciente ya tiene otra cita a esa hora con " + c.profesionalNombre + ".");
            }
        }
        Cita c = new Cita();
        c.pacienteId = p.id;
        c.pacienteNombre = p.nombreCompleto();
        c.pacienteDocumento = p.documentoTexto();
        c.profesionalId = a.profesionalId;
        c.profesionalNombre = a.profesionalNombre;
        c.especialidad = a.especialidad;
        c.sede = a.sede;
        c.consultorio = a.consultorio;
        c.fechaHora = fechaHora;
        c.canal = canal;
        c.tipo = tipo == null ? "Primera vez" : tipo;
        c.creadaPor = sesion.nombre();
        c = citas.save(c);
        auditoria.registrar("CITA_ASIGNADA", canal, p, a.profesionalNombre + " " + fechaHora);
        return c;
    }

    public Cita cita(String id) {
        return citas.findById(id).orElseThrow(() -> new ReglaException("La cita no existe."));
    }

    public void cancelar(String citaId, String motivo, String pacienteIdPortal) {
        Cita c = cita(citaId);
        if (pacienteIdPortal != null) {
            if (!pacienteIdPortal.equals(c.pacienteId)) {
                throw new ReglaException("La cita no pertenece a su usuario.");
            }
            if (!Reglas.puedeCancelarPorPortal(c.fechaHora, LocalDateTime.now())) {
                throw new ReglaException("Por el portal solo puede cancelar con mínimo 24 horas de anticipación. Comuníquese con la clínica.");
            }
        }
        if (!"ASIGNADA".equals(c.estado)) {
            throw new ReglaException("Solo se pueden cancelar citas asignadas.");
        }
        c.estado = "CANCELADA";
        c.canceladaEn = LocalDateTime.now();
        c.motivoCancelacion = motivo == null ? "Sin motivo" : motivo;
        citas.save(c);
        auditoria.registrar("CITA_CANCELADA", pacienteIdPortal != null ? "PORTAL" : "VENTANILLA", c.pacienteId, c.pacienteNombre, c.motivoCancelacion);
    }

    /** Agenda activa del profesional de una cita. */
    public Agenda agendaDe(String profesionalId) {
        for (Agenda a : agendas.findAllByOrderByProfesionalNombreAsc()) {
            if (profesionalId != null && profesionalId.equals(a.profesionalId)) {
                return a;
            }
        }
        throw new ReglaException("El profesional de esta cita no tiene agenda activa.");
    }

    /**
     * Cita que se va a reprogramar, validada: debe estar asignada y ser futura. Desde el portal además debe ser del
     * paciente y faltar 24 horas o más (misma regla que cancelar).
     */
    public Cita paraReprogramar(String citaId, String pacienteIdPortal) {
        Cita c = cita(citaId);
        if (pacienteIdPortal != null) {
            if (!pacienteIdPortal.equals(c.pacienteId)) {
                throw new ReglaException("La cita no pertenece a su usuario.");
            }
            if (!Reglas.puedeCancelarPorPortal(c.fechaHora, LocalDateTime.now())) {
                throw new ReglaException("Por el portal solo puede reprogramar con mínimo 24 horas de anticipación. Comuníquese con la clínica.");
            }
        }
        if (!"ASIGNADA".equals(c.estado)) {
            throw new ReglaException("Solo se pueden reprogramar citas asignadas.");
        }
        if (c.fechaHora.isBefore(LocalDateTime.now())) {
            throw new ReglaException("La cita ya pasó; asigne una nueva.");
        }
        return c;
    }

    /**
     * Mueve la cita a otra franja del mismo profesional en un solo paso. Primero valida la nueva hora; solo si está
     * libre se libera la anterior y se crea la nueva, para que el paciente nunca quede sin cita por un error.
     */
    public Cita reprogramar(String citaId, LocalDateTime nueva, String pacienteIdPortal) {
        Cita c = paraReprogramar(citaId, pacienteIdPortal);
        Agenda a = agendaDe(c.profesionalId);
        if (nueva == null) {
            throw new ReglaException("Seleccione la nueva hora.");
        }
        if (nueva.equals(c.fechaHora)) {
            throw new ReglaException("Escoja una hora distinta a la actual.");
        }
        if (!franjasLibres(a, nueva.toLocalDate()).contains(nueva)) {
            throw new ReglaException("La franja seleccionada ya no está disponible. Elija otra.");
        }
        for (Cita o : citas.findByPacienteIdAndFechaHoraBetween(c.pacienteId, nueva.minusMinutes(1), nueva.plusMinutes(a.duracionMinutos))) {
            if (!"CANCELADA".equals(o.estado) && !o.id.equals(c.id)) {
                throw new ReglaException("El paciente ya tiene otra cita a esa hora con " + o.profesionalNombre + ".");
            }
        }
        String canal = pacienteIdPortal != null ? "PORTAL" : "VENTANILLA";
        LocalDateTime anterior = c.fechaHora;
        c.estado = "CANCELADA";
        c.canceladaEn = LocalDateTime.now();
        c.motivoCancelacion = "Reprogramada para el " + nueva.toLocalDate() + " a las " + nueva.toLocalTime();
        citas.save(c);
        Cita n = asignar(c.pacienteId, a.id, nueva, canal, c.tipo);
        auditoria.registrar("CITA_REPROGRAMADA", canal, c.pacienteId, c.pacienteNombre,
            a.profesionalNombre + ": " + anterior + " -> " + nueva);
        return n;
    }
}
