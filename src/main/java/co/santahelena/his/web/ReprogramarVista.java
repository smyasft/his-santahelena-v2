package co.santahelena.his.web;

import java.time.LocalDate;

import org.springframework.ui.Model;

import co.santahelena.his.model.Agenda;
import co.santahelena.his.model.Cita;
import co.santahelena.his.service.AgendaService;

/** Arma el modelo de la pantalla "Reprogramar cita", compartida por el portal y por admisiones. */
final class ReprogramarVista {

    private ReprogramarVista() {
    }

    static void llenar(Model model, Cita c, AgendaService agendaService, LocalDate fecha, String accion, String volver) {
        Agenda a = agendaService.agendaDe(c.profesionalId);
        LocalDate hoy = LocalDate.now();
        LocalDate dia = fecha != null ? fecha : c.fechaHora.toLocalDate();
        if (dia.isBefore(hoy)) {
            dia = hoy;
        }
        model.addAttribute("cita", c);
        model.addAttribute("agenda", a);
        model.addAttribute("fecha", dia);
        model.addAttribute("hoy", hoy);
        model.addAttribute("franjas", agendaService.franjasLibres(a, dia));
        model.addAttribute("accion", accion);
        model.addAttribute("volver", volver);
    }
}
