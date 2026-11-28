package co.santahelena.his.config;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import co.santahelena.his.model.*;
import co.santahelena.his.repo.*;
import co.santahelena.his.service.ConfigService;
import co.santahelena.his.service.ConsecutivoService;
import co.santahelena.his.service.DolorService;
import co.santahelena.his.service.FacturacionService;
import co.santahelena.his.util.Hash;
import co.santahelena.his.util.Reglas;

/**
 * Población de demostración: lleva la clínica a 50 pacientes (hospitalizados, urgencias y consulta externa)
 * y crea una cuenta del portal para cada uno. Se ejecuta una sola vez: si ya hay 30 pacientes o más, no hace nada.
 */
@Component
public class PoblacionDemo {

    /** tipo, documento, nombres, apellidos, nacimiento, sexo, eps, régimen, municipio, alergia, escenario, usuario, dolor */
    static final String[][] DATOS = {
        {"CC", "25988000", "Hernando José", "Pabón Díaz", "1951-04-12", "M", "EPS005", "CONTRIBUTIVO", "Bucaramanga", "", "H|Medicina Interna|J44.1|EPOC con exacerbación aguda|Disnea progresiva y tos con expectoración purulenta|2|138|82|104|26|37.4|88|", "hernando.pabon", ""},
        {"CC", "52880483", "Gladys Esperanza", "Rueda Mora", "1946-08-03", "F", "EPSS41", "SUBSIDIADO", "Girón", "", "H|Medicina Interna|I50.0|Insuficiencia cardíaca congestiva|Edema en piernas y ahogo al acostarse|4|146|90|98|22|36.6|91|", "gladys.rueda", ""},
        {"CC", "77446522", "Álvaro Enrique", "Serrano Gómez", "1962-01-27", "M", "ESS024", "SUBSIDIADO", "Piedecuesta", "", "H|Medicina Interna|E11.9|Diabetes mellitus tipo 2 sin complicaciones|Hiperglucemia sostenida, poliuria y malestar general|1|132|80|96|20|36.9|96|312", "alvaro.serrano", ""},
        {"CC", "78695681", "Martha Lucía", "Vesga Ardila", "1958-11-19", "F", "EPS010", "CONTRIBUTIVO", "Floridablanca", "Sulfas", "H|Medicina Interna|N39.0|Infección de vías urinarias, sitio no especificado|Fiebre, escalofrío y ardor al orinar|2|118|72|102|20|38.3|95|", "martha.vesga", ""},
        {"CC", "23775684", "Pedro Pablo", "Jaimes Rincón", "1970-06-05", "M", "EPS037", "CONTRIBUTIVO", "Lebrija", "", "H|Medicina Interna|L03.1|Celulitis de otras partes de los miembros|Enrojecimiento, calor y dolor en pierna izquierda|3|128|78|90|18|37.9|97|", "pedro.jaimes", "PIERNA_I|5|Quemante|Zona roja y caliente."},
        {"CC", "39968745", "Blanca Inés", "Ortega de Plata", "1940-02-14", "F", "EPS037", "CONTRIBUTIVO", "Bucaramanga", "Penicilina", "H|Medicina Interna|J18.9|Neumonía, no especificada|Tos, fiebre y somnolencia de 4 días|5|112|66|100|24|38.1|90|", "blanca.ortega", ""},
        {"CC", "93414184", "Ramiro Antonio", "Duarte Suárez", "1955-09-30", "M", "EPS002", "CONTRIBUTIVO", "Girón", "", "H|Medicina Interna|N17.9|Insuficiencia renal aguda, no especificada|Disminución de la orina y náuseas|3|150|94|88|18|36.7|95|", "ramiro.duarte", ""},
        {"CC", "84700087", "Luz Marina", "Cáceres Pinto", "1966-12-08", "F", "EPS005", "CONTRIBUTIVO", "Floridablanca", "", "H|Medicina Interna|A90X|Fiebre del dengue (dengue clásico)|Fiebre alta, dolor detrás de los ojos y plaquetas bajas|2|104|64|108|20|38.6|97|", "luz.caceres", ""},
        {"CC", "1991290796", "Diego Alejandro", "Lizarazo Vera", "1994-03-22", "M", "EPS010", "CONTRIBUTIVO", "Bucaramanga", "", "H|Cirugía|K35.8|Apendicitis aguda, otras y las no especificadas|Postoperatorio de apendicectomía|1|122|76|86|16|37.2|98|", "diego.lizarazo", "FOSA_ILIACA_D|4|Punzante|Dolor en la herida quirúrgica."},
        {"CC", "86848884", "Claudia Patricia", "Sanabria León", "1981-07-16", "F", "EPS002", "CONTRIBUTIVO", "Piedecuesta", "", "H|Cirugía|K80.2|Cálculo de la vesícula biliar sin colecistitis|Cólico biliar recurrente, programada para colecistectomía|1|126|80|82|16|36.8|98|", "claudia.sanabria", "HIPOCONDRIO_D|6|Cólico|Empeora después de comer grasas."},
        {"CC", "1994705201", "Javier Mauricio", "Arenas Toloza", "1989-10-02", "M", "EPS037", "CONTRIBUTIVO", "Bucaramanga", "", "H|Cirugía|S52.5|Fractura de la epífisis inferior del radio|Caída de moto con deformidad en muñeca derecha|1|130|82|92|18|36.7|98|", "javier.arenas", "ANTEBRAZO_D|7|Punzante|Dolor en muñeca con deformidad."},
        {"CC", "75888073", "Yolanda", "Torres de Villamizar", "1953-05-11", "F", "POL001", "PREPAGADA", "Bucaramanga", "", "H|Cirugía|K80.2|Cálculo de la vesícula biliar sin colecistitis|Postoperatorio de colecistectomía laparoscópica|2|134|84|78|16|36.6|97|", "yolanda.torres", ""},
        {"CC", "1991840553", "Fabián Andrés", "Correa Galvis", "2000-01-25", "M", "EPS005", "CONTRIBUTIVO", "Girón", "", "H|Cirugía|S06.0|Concusión|Trauma craneal leve en accidente de tránsito, en observación|1|124|78|80|16|36.8|99|", "fabian.correa", ""},
        {"TI", "1094025425", "Valentina", "Ríos Benavides", "2014-04-09", "F", "EPS010", "CONTRIBUTIVO", "Bucaramanga", "", "H|Pediatría|J45.9|Asma, no especificada|Crisis asmática con sibilancias|1|108|66|118|28|37.0|92|", "valentina.rios", "CABEZA|4|Sordo|Golpe en la frente."},
        {"RC", "1090042527", "Samuel David", "Quintero Rojas", "2021-08-17", "M", "ESS024", "SUBSIDIADO", "Floridablanca", "", "H|Pediatría|A09X|Diarrea y gastroenteritis de presunto origen infeccioso|Diarrea y vómito con signos de deshidratación|1|96|58|132|30|37.8|97|", "samuel.quintero", ""},
        {"RC", "1091857850", "Isabella", "Moreno Archila", "2019-02-28", "F", "EPS002", "CONTRIBUTIVO", "Girón", "", "H|Pediatría|J18.9|Neumonía, no especificada|Fiebre y dificultad respiratoria|2|100|62|126|32|38.4|93|", "isabella.moreno", ""},
        {"CC", "23160265", "Gustavo Adolfo", "Prada Flórez", "1960-06-21", "M", "EPS037", "CONTRIBUTIVO", "Bucaramanga", "", "H|UCI Adultos|I21.9|Infarto agudo de miocardio, sin otra especificación|Dolor torácico opresivo irradiado a brazo izquierdo|1|98|60|112|22|36.5|93|", "gustavo.prada", "TORAX_I|8|Opresivo|Irradiado a brazo izquierdo."},
        {"CC", "70351650", "Carmen Rosa", "Delgado Niño", "1950-03-04", "F", "EPSS41", "SUBSIDIADO", "Lebrija", "", "H|UCI Adultos|I63.9|Infarto cerebral, no especificado|Pérdida de fuerza en lado derecho y dificultad para hablar|2|172|98|84|18|36.9|95|", "carmen.delgado", ""},
        {"CC", "11542004", "Óscar Iván", "Barrera Celis", "1972-11-13", "M", "EPS010", "CONTRIBUTIVO", "Piedecuesta", "", "H|UCI Adultos|K92.2|Hemorragia gastrointestinal, no especificada|Vómito con sangre y mareo|1|92|56|122|24|36.4|96|", "oscar.barrera", ""},
        {"CC", "75805171", "Ana Beatriz", "Gamboa Pedraza", "1944-09-18", "F", "EPS005", "CONTRIBUTIVO", "Bucaramanga", "", "H|UCI Adultos|J44.1|EPOC con exacerbación aguda|Falla respiratoria, requiere ventilación no invasiva|3|142|86|116|30|37.6|86|", "ana.gamboa", ""},
        {"CC", "52175656", "Wilson Fernando", "Becerra Mantilla", "1978-02-06", "M", "EPS037", "CONTRIBUTIVO", "Floridablanca", "", "P|Medicina Interna|R07.4 Dolor en el pecho, no especificado", "wilson.becerra", ""},
        {"CC", "1985643175", "Patricia Elena", "Villamizar Ruiz", "1985-12-20", "F", "EPS010", "CONTRIBUTIVO", "Bucaramanga", "", "P|Cirugía|R10.4 Dolor abdominal en estudio", "patricia.villamizar", ""},
        {"CC", "1990662723", "Leidy Johana", "Castro Peña", "1996-05-27", "F", "ESS024", "SUBSIDIADO", "Girón", "", "U|EN_ESPERA_TRIAJE||Fiebre alta y dolor en las articulaciones desde hace 2 días|9||||||", "leidy.castro", ""},
        {"CC", "1986751503", "Andrés Felipe", "Mendoza Ariza", "1990-08-14", "M", "EPS002", "CONTRIBUTIVO", "Bucaramanga", "", "U|EN_ESPERA_TRIAJE||Herida cortante en la mano izquierda con vidrio|5||||||", "andres.mendoza", ""},
        {"CC", "56661846", "Nubia Stella", "Hernández Bueno", "1963-10-31", "F", "EPSS41", "SUBSIDIADO", "Piedecuesta", "", "U|TRIADO|2|Dolor torácico opresivo y sudoración|35|168|100|110|22|36.7|94", "nubia.hernandez", "TORAX_I|7|Opresivo|Se acompaña de sudoración."},
        {"TI", "1095983360", "Kevin Santiago", "Rojas Cárdenas", "2010-07-03", "M", "EPS005", "CONTRIBUTIVO", "Floridablanca", "", "U|TRIADO|4|Trauma en tobillo derecho jugando fútbol|70|118|72|88|18|36.6|99", "kevin.rojas", "PIE_D|6|Punzante|Inflamación del tobillo, no apoya."},
        {"CC", "60512102", "Esperanza", "Gómez de Durán", "1938-01-15", "F", "EPS037", "CONTRIBUTIVO", "Bucaramanga", "", "U|TRIADO|3|Desorientación y fiebre desde la mañana|50|104|62|102|22|38.5|93", "esperanza.gomez", ""},
        {"CC", "1993786510", "Juan Camilo", "Ortiz Peralta", "1999-04-24", "M", "EPS010", "CONTRIBUTIVO", "Girón", "", "U|TRIADO|3|Dolor abdominal en epigastrio y vómito|42|126|80|96|18|37.3|98", "juan.ortiz", "EPIGASTRIO|7|Quemante|Se acompaña de vómito."},
        {"CC", "1997118597", "Diana Carolina", "Silva Pardo", "1987-02-10", "F", "EPS002", "CONTRIBUTIVO", "Bucaramanga", "", "U|TRIADO|3|Cefalea intensa que no mejora con analgésicos|28|142|92|84|18|36.8|98", "diana.silva", "CABEZA|8|Pulsátil|Le molesta la luz."},
        {"CC", "1982048696", "Brayan Stiven", "Acevedo León", "2003-11-22", "M", "ESS024", "SUBSIDIADO", "Floridablanca", "", "U|TRIADO|4|Palpitaciones y sensación de ahogo por ansiedad|20|134|84|112|24|36.6|99", "brayan.acevedo", ""},
        {"CC", "55686986", "Mónica Andrea", "Plata Serrano", "1984-06-29", "F", "EPS037", "CONTRIBUTIVO", "Bucaramanga", "", "C|med|Control|0|10:20", "monica.plata", ""},
        {"CC", "84819744", "Sergio Augusto", "Benítez Calderón", "1976-03-17", "M", "EPS005", "CONTRIBUTIVO", "Floridablanca", "", "C|med|Control|0|10:40", "sergio.benitez", ""},
        {"CC", "1994443564", "Lina Marcela", "Gualdrón Ochoa", "1993-09-05", "F", "EPS010", "CONTRIBUTIVO", "Girón", "", "C|med|Primera vez|0|11:00", "lina.gualdron", ""},
        {"CC", "49207934", "Hugo Alberto", "Niño Vargas", "1968-12-12", "M", "POL001", "PREPAGADA", "Bucaramanga", "", "C|med|Primera vez|0|11:20", "hugo.nino", ""},
        {"CC", "1987720255", "Paula Andrea", "Martínez Lozano", "2001-01-30", "F", "EPS002", "CONTRIBUTIVO", "Bucaramanga", "", "C|med|Primera vez|1|07:40", "paula.martinez", ""},
        {"CC", "71397604", "Edgar Mauricio", "Rangel Cruz", "1959-07-08", "M", "ESS024", "SUBSIDIADO", "Lebrija", "", "C|med|Control|1|08:00", "edgar.rangel", ""},
        {"CC", "1983781942", "Natalia Sofía", "Cárdenas Prieto", "1998-10-21", "F", "EPS037", "CONTRIBUTIVO", "Piedecuesta", "", "C|med|Resultados|1|08:40", "natalia.cardenas", ""},
        {"CC", "96542925", "Fernando José", "Ardila Méndez", "1983-05-03", "M", "EPS010", "CONTRIBUTIVO", "Bucaramanga", "", "C|med|Control|1|09:20", "fernando.ardila", ""},
        {"CC", "87500451", "Adriana Milena", "Pérez Gélvez", "1979-08-26", "F", "EPSS41", "SUBSIDIADO", "Girón", "", "C|esp|Primera vez|2|08:00", "adriana.perez", ""},
        {"CC", "1988294620", "Camilo Ernesto", "Reyes Sierra", "1995-02-19", "M", "EPS005", "CONTRIBUTIVO", "Floridablanca", "", "C|esp|Control|2|08:30", "camilo.reyes", ""},
        {"CC", "1980664090", "Gabriela Alejandra", "Torres Uribe", "2006-04-14", "F", "EPS002", "CONTRIBUTIVO", "Bucaramanga", "", "C|esp|Primera vez|2|09:00", "gabriela.torres", ""},
        {"CC", "59505484", "Ricardo León", "Montañez Pico", "1948-11-01", "M", "EPS037", "CONTRIBUTIVO", "Bucaramanga", "", "C|esp|Control|2|09:30", "ricardo.montanez", ""},
    };

    /** Pacientes de la carga inicial que también reciben cuenta del portal: tipo, documento, usuario. */
    static final String[][] EXISTENTES = {
        {"CC", "91234567", "luis.gomez"},
        {"CC", "63456781", "maria.ortiz"},
        {"CC", "13789012", "jorge.castillo"},
        {"TI", "1095123456", "sofia.martinez"},
        {"CC", "1102345670", "carlos.pena"},
        {"CC", "37845619", "rosa.quintero"},
        {"RC", "1096000123", "mateo.ruiz"},
    };

    private final PacienteRepo pacientes;
    private final UsuarioRepo usuarios;
    private final EpsRepo eps;
    private final CamaRepo camas;
    private final AdmisionRepo admisiones;
    private final AtencionRepo atenciones;
    private final SignosRepo signos;
    private final TriajeRepo triajes;
    private final AgendaRepo agendas;
    private final CitaRepo citas;
    private final AlertaRepo alertas;
    private final DolorRepo dolores;
    private final ConfigService config;
    private final ConsecutivoService consecutivos;
    private final FacturacionService facturacion;
    private final PasswordEncoder encoder;

    public PoblacionDemo(PacienteRepo pacientes, UsuarioRepo usuarios, EpsRepo eps, CamaRepo camas, AdmisionRepo admisiones,
                         AtencionRepo atenciones, SignosRepo signos, TriajeRepo triajes, AgendaRepo agendas, CitaRepo citas,
                         AlertaRepo alertas, DolorRepo dolores, ConfigService config, ConsecutivoService consecutivos,
                         FacturacionService facturacion, PasswordEncoder encoder) {
        this.pacientes = pacientes;
        this.usuarios = usuarios;
        this.eps = eps;
        this.camas = camas;
        this.admisiones = admisiones;
        this.atenciones = atenciones;
        this.signos = signos;
        this.triajes = triajes;
        this.agendas = agendas;
        this.citas = citas;
        this.alertas = alertas;
        this.dolores = dolores;
        this.config = config;
        this.consecutivos = consecutivos;
        this.facturacion = facturacion;
        this.encoder = encoder;
    }

    public void cargar() {
        if (pacientes.count() >= 30) {
            return;
        }
        System.out.println(">> Cargando población de demostración (50 pacientes)...");
        camasExtra();
        String clave = encoder.encode(DatosDemo.CLAVE_DEMO);
        Usuario esp = usuarios.findByUsername("especialista").orElse(null);
        Usuario med = usuarios.findByUsername("medico").orElse(null);
        Usuario enf = usuarios.findByUsername("enfermeria").orElse(null);
        String enfermera = enf == null ? "Enfermería" : enf.nombre;
        Agenda agMed = med == null ? null : agendaDe(med.id);
        Agenda agEsp = esp == null ? null : agendaDe(esp.id);
        int n = 0;
        for (String[] x : DATOS) {
            if (pacientes.findByTipoDocumentoAndNumeroDocumento(x[0], x[1]).isPresent()) {
                continue;
            }
            Paciente p = paciente(x);
            String[] e = x[10].split("\\|", -1);
            switch (e[0]) {
                case "H" -> hospitalizar(p, e, x[12], "Pediatría".equals(e[1]) ? med : esp, enfermera, n);
                case "P" -> pendienteCama(p, e[1], e[2], med);
                case "U" -> urgencias(p, e, x[12], enfermera);
                case "C" -> cita(p, "esp".equals(e[1]) ? agEsp : agMed, e[2], Integer.parseInt(e[3]), e[4]);
                default -> { }
            }
            cuenta(p, x[11], clave);
            n++;
        }
        for (String[] x : EXISTENTES) {
            pacientes.findByTipoDocumentoAndNumeroDocumento(x[0], x[1]).ifPresent(p -> cuenta(p, x[2], clave));
        }
        System.out.println(">> Población lista: " + pacientes.count() + " pacientes. Portal: usuario nombre.apellido, clave " + DatosDemo.CLAVE_DEMO);
    }

    // ------------------------------------------------------------------ piezas

    private void camasExtra() {
        String[][] c = {
            {"MI-205", "Medicina Interna", "2", "205", "M", "0"}, {"MI-206", "Medicina Interna", "2", "206", "F", "0"},
            {"MI-207", "Medicina Interna", "2", "207", "M", "0"}, {"MI-208", "Medicina Interna", "2", "208", "F", "0"},
            {"MI-209", "Medicina Interna", "2", "209", "", "0"}, {"MI-210", "Medicina Interna", "2", "210", "F", "0"},
            {"MI-211", "Medicina Interna", "2", "211", "M", "0"}, {"MI-212", "Medicina Interna", "2", "212", "", "1"},
            {"CX-304", "Cirugía", "3", "304", "M", "0"}, {"CX-305", "Cirugía", "3", "305", "F", "0"},
            {"CX-306", "Cirugía", "3", "306", "M", "0"}, {"CX-307", "Cirugía", "3", "307", "F", "0"},
            {"CX-308", "Cirugía", "3", "308", "", "0"},
            {"PED-403", "Pediatría", "4", "403", "", "0"}, {"PED-404", "Pediatría", "4", "404", "", "0"},
            {"PED-405", "Pediatría", "4", "405", "", "0"},
            {"UCI-05", "UCI Adultos", "5", "UCI", "", "0"}, {"UCI-06", "UCI Adultos", "5", "UCI", "", "0"}
        };
        for (String[] x : c) {
            if (camas.findByCodigo(x[0]).isPresent()) {
                continue;
            }
            Cama k = new Cama();
            k.codigo = x[0];
            k.servicio = x[1];
            k.piso = x[2];
            k.habitacion = x[3];
            k.sexoPermitido = x[4].isEmpty() ? null : x[4];
            k.aislamiento = "1".equals(x[5]);
            k.estado = "LIBRE";
            k.desde = LocalDateTime.now().minusHours(6);
            camas.save(k);
        }
    }

    private Paciente paciente(String[] x) {
        Paciente p = new Paciente();
        p.numeroHistoria = consecutivos.formato("historia", "HC-", 6);
        p.tipoDocumento = x[0];
        p.numeroDocumento = x[1];
        p.nombres = x[2];
        p.apellidos = x[3];
        p.fechaNacimiento = LocalDate.parse(x[4]);
        p.sexo = x[5];
        eps.findByCodigo(x[6]).ifPresent(e -> {
            p.epsId = e.id;
            p.epsNombre = e.nombre;
        });
        p.regimen = x[7];
        p.nivel = "SUBSIDIADO".equals(x[7]) ? "Nivel 1" : "Categoría A";
        p.municipio = x[8];
        p.telefono = "3" + (x[1] + "000000000").substring(0, 9);
        p.direccion = "Carrera " + (12 + x[1].charAt(2) % 30) + " # " + (20 + x[1].charAt(3) % 60) + "-" + x[1].substring(x[1].length() - 2);
        p.email = x[11] + "@correo.demo";
        if (!x[9].isEmpty()) {
            p.alergias.add(x[9]);
        }
        if (!"CC".equals(x[0])) {
            p.acompananteNombre = "Acudiente de " + x[2].split(" ")[0];
            p.acompananteParentesco = "Madre";
            p.acompananteTelefono = p.telefono;
        }
        p.consentimientoDatos = LocalDateTime.now().minusMonths(3);
        p.derechosEstado = "ACTIVO";
        p.derechosFecha = LocalDateTime.now().minusDays(1);
        p.creadoPor = "Carga inicial";
        p.actualizarBusqueda();
        return pacientes.save(p);
    }

    private void hospitalizar(Paciente p, String[] e, String dolor, Usuario prof, String enfermera, int orden) {
        String servicio = e[1];
        Cama cama = camaLibre(servicio, p.sexo);
        if (cama == null) {
            pendienteCama(p, servicio, e[2] + " " + e[3], prof);
            return;
        }
        int dias = Integer.parseInt(e[5]);
        LocalDateTime ingreso = LocalDateTime.now().minusDays(dias).minusHours(2 + orden % 7);
        Admision a = new Admision();
        a.pacienteId = p.id;
        a.pacienteNombre = p.nombreCompleto();
        a.pacienteDocumento = p.documentoTexto();
        a.pacienteSexo = p.sexo;
        a.tipo = "HOSPITALIZACION";
        a.estado = "EN_CAMA";
        a.servicio = servicio;
        a.motivo = e[2] + " " + e[3];
        a.ordenadoPor = prof == null ? "Médico tratante" : prof.nombre;
        a.epsNombre = p.epsNombre;
        a.derechosEstado = p.derechosEstado;
        a.fechaIngreso = ingreso;
        a.inicioEstancia = ingreso.plusHours(1);
        a.creadoPor = a.ordenadoPor;
        a.camaId = cama.id;
        a.camaCodigo = cama.codigo;
        a = admisiones.save(a);
        cama.estado = "OCUPADA";
        cama.pacienteId = p.id;
        cama.pacienteNombre = p.nombreCompleto();
        cama.admisionId = a.id;
        cama.desde = a.inicioEstancia;
        camas.save(cama);

        Atencion at = new Atencion();
        at.pacienteId = p.id;
        at.pacienteNombre = p.nombreCompleto();
        at.admisionId = a.id;
        if (prof != null) {
            at.profesionalId = prof.id;
            at.profesionalNombre = prof.nombre;
            at.profesionalRegistro = prof.registroMedico;
            at.especialidad = prof.especialidad;
        }
        at.tipo = "ESPECIALIDAD";
        at.fecha = ingreso.plusMinutes(30);
        at.motivoConsulta = e[4];
        at.enfermedadActual = "Paciente que consulta por " + e[4].toLowerCase() + ".";
        at.antecedentes = p.alergias.isEmpty() ? "Sin alergias conocidas." : "Alergia a " + String.join(", ", p.alergias) + ".";
        at.examenFisico = "TA " + e[6] + "/" + e[7] + " mmHg, FC " + e[8] + " lpm, FR " + e[9] + " rpm, T " + e[10] + " °C, SatO2 " + e[11] + " %.";
        at.analisis = "Cuadro compatible con " + e[3].toLowerCase() + ". Requiere manejo intrahospitalario en " + servicio + ".";
        at.plan = "Hospitalizar en " + servicio + ", control de signos vitales cada 6 horas, laboratorios de control y manejo según evolución.";
        Atencion.Diagnostico d = new Atencion.Diagnostico();
        d.codigo = e[2];
        d.descripcion = e[3];
        d.tipo = "Principal";
        at.diagnosticos.add(d);
        at.ordenHospitalizacion = true;
        at.servicioHospitalizacion = servicio;
        at.firmada = true;
        at.fechaFirma = at.fecha.plusMinutes(20);
        at.hashFirma = Hash.sha256("demo|" + p.id + at.fechaFirma);
        at = atenciones.save(at);
        facturacion.cargar(p.id, "890202", "Consulta de primera vez por medicina especializada", 1, 85000, "CONSULTA", "ATN-" + at.id);

        Integer gl = e[12].isEmpty() ? null : Integer.valueOf(e[12]);
        int sis = Integer.parseInt(e[6]), dia = Integer.parseInt(e[7]), fc = Integer.parseInt(e[8]), fr = Integer.parseInt(e[9]);
        double t = Double.parseDouble(e[10]);
        int sat = Integer.parseInt(e[11]);
        signos(p, a.id, LocalDateTime.now().minusHours(12), sis + 4, dia + 2, fc + 6, fr + 2, t + 0.3, Math.max(80, sat - 1), gl, enfermera);
        signos(p, a.id, LocalDateTime.now().minusHours(2 + orden % 4), sis, dia, fc, fr, t, sat, gl, enfermera);
        dolor(p, dolor, enfermera);
        if ("UCI Adultos".equals(servicio)) {
            alertas.save(alerta("ENFERMERIA", "PACIENTE_CRITICO", "ALTA", p, "Paciente en UCI con " + e[3].toLowerCase() + ": control estricto de signos vitales.", "/enfermeria/pacientes"));
        }
    }

    private void pendienteCama(Paciente p, String servicio, String motivo, Usuario prof) {
        Admision a = new Admision();
        a.pacienteId = p.id;
        a.pacienteNombre = p.nombreCompleto();
        a.pacienteDocumento = p.documentoTexto();
        a.pacienteSexo = p.sexo;
        a.tipo = "HOSPITALIZACION";
        a.estado = "PENDIENTE_CAMA";
        a.servicio = servicio;
        a.motivo = motivo;
        a.ordenadoPor = prof == null ? "Médico tratante" : prof.nombre;
        a.epsNombre = p.epsNombre;
        a.derechosEstado = p.derechosEstado;
        a.fechaIngreso = LocalDateTime.now().minusMinutes(25 + p.numeroDocumento.charAt(4) % 40);
        a.creadoPor = a.ordenadoPor;
        admisiones.save(a);
        alertas.save(alerta("CAMAS", "SOLICITUD_CAMA", "MEDIA", p, "Orden de hospitalización en " + servicio + ".", "/camas/pendientes"));
    }

    private void urgencias(Paciente p, String[] e, String dolor, String enfermera) {
        Admision a = new Admision();
        a.pacienteId = p.id;
        a.pacienteNombre = p.nombreCompleto();
        a.pacienteDocumento = p.documentoTexto();
        a.pacienteSexo = p.sexo;
        a.tipo = "URGENCIAS";
        a.estado = e[1];
        a.motivo = e[3];
        a.epsNombre = p.epsNombre;
        a.derechosEstado = p.derechosEstado;
        a.fechaIngreso = LocalDateTime.now().minusMinutes(Integer.parseInt(e[4]));
        a.creadoPor = "Diana Marcela Pinzón Reyes";
        if (!e[2].isEmpty()) {
            int nivel = Integer.parseInt(e[2]);
            a.triajeNivel = nivel;
            a.triajeFecha = a.fechaIngreso.plusMinutes(7);
        }
        a = admisiones.save(a);
        if (a.triajeNivel == null) {
            return;
        }
        SignosVitales s = signos(p, a.id, a.triajeFecha, Integer.parseInt(e[5]), Integer.parseInt(e[6]), Integer.parseInt(e[7]),
            Integer.parseInt(e[8]), Double.parseDouble(e[9]), Integer.parseInt(e[10]), null, enfermera);
        Triaje t = new Triaje();
        t.admisionId = a.id;
        t.pacienteId = p.id;
        t.pacienteNombre = p.nombreCompleto();
        t.nivel = a.triajeNivel;
        t.nivelSugerido = a.triajeNivel;
        t.motivo = a.motivo;
        t.signosId = s.id;
        t.resumenSignos = "TA " + s.ta() + " FC " + s.fc + " FR " + s.fr + " T " + s.temperatura + " SatO2 " + s.saturacion;
        t.enfermero = enfermera;
        t.fecha = a.triajeFecha;
        triajes.save(t);
        if (a.triajeNivel <= 2) {
            alertas.save(alerta("MEDICO", "TRIAJE", "ALTA", p, "Paciente clasificado TRIAJE II en urgencias: atención en máximo 30 minutos.", "/hce"));
        }
        dolor(p, dolor, enfermera);
    }

    private void cita(Paciente p, Agenda ag, String tipo, int offset, String hora) {
        if (ag == null) {
            return;
        }
        LocalDate d = LocalDate.now();
        int buscados = 0;
        while (buscados <= offset) {
            if (ag.dias.contains(d.getDayOfWeek().getValue())) {
                if (buscados == offset) {
                    break;
                }
                buscados++;
            }
            d = d.plusDays(1);
        }
        LocalDateTime fh = d.atTime(LocalTime.parse(hora));
        if (fh.isBefore(LocalDateTime.now())) {
            fh = siguienteDia(ag, d.plusDays(1)).atTime(LocalTime.parse(hora));
        }
        LocalDateTime desde = fh.minusMinutes(1), hasta = fh.plusMinutes(1);
        while (!citas.findByProfesionalIdAndFechaHoraBetween(ag.profesionalId, desde, hasta).isEmpty()) {
            fh = fh.plusMinutes(ag.duracionMinutos);
            desde = fh.minusMinutes(1);
            hasta = fh.plusMinutes(1);
        }
        Cita c = new Cita();
        c.pacienteId = p.id;
        c.pacienteNombre = p.nombreCompleto();
        c.pacienteDocumento = p.documentoTexto();
        c.profesionalId = ag.profesionalId;
        c.profesionalNombre = ag.profesionalNombre;
        c.especialidad = ag.especialidad;
        c.sede = ag.sede;
        c.consultorio = ag.consultorio;
        c.fechaHora = fh;
        c.estado = "ASIGNADA";
        c.tipo = tipo;
        c.canal = p.numeroDocumento.charAt(3) % 2 == 0 ? "PORTAL" : "VENTANILLA";
        c.creadaPor = "Carga inicial";
        citas.save(c);
    }

    private LocalDate siguienteDia(Agenda ag, LocalDate d) {
        for (int i = 0; i < 14; i++) {
            if (ag.dias.contains(d.getDayOfWeek().getValue())) {
                return d;
            }
            d = d.plusDays(1);
        }
        return d;
    }

    private void cuenta(Paciente p, String username, String clave) {
        if (usuarios.findByPacienteId(p.id).isPresent() || usuarios.findByUsername(username).isPresent()
            || usuarios.findByDocumento(p.numeroDocumento).isPresent()) {
            return;
        }
        Usuario u = new Usuario();
        u.username = username;
        u.nombre = p.nombreCompleto();
        u.documento = p.numeroDocumento;
        u.email = username + "@santahelena.demo";
        u.roles.add("PACIENTE");
        u.passwordHash = clave;
        u.pacienteId = p.id;
        usuarios.save(u);
    }

    private SignosVitales signos(Paciente p, String admisionId, LocalDateTime f, int sis, int dia, int fc, int fr, double t, int sat, Integer gl, String quien) {
        SignosVitales s = new SignosVitales();
        s.pacienteId = p.id;
        s.admisionId = admisionId;
        s.fecha = f;
        s.taSistolica = sis;
        s.taDiastolica = dia;
        s.fc = fc;
        s.fr = fr;
        s.temperatura = Math.round(t * 10) / 10.0;
        s.saturacion = Math.min(100, sat);
        s.glucometria = gl;
        s.usuario = quien;
        s.alertas = Reglas.alertasSignos(s, config.get());
        return signos.save(s);
    }

    private void dolor(Paciente p, String dato, String quien) {
        if (dato == null || dato.isEmpty()) {
            return;
        }
        String[] d = dato.split("\\|");
        DolorService.Zona z = DolorService.zona(d[0]);
        if (z == null) {
            return;
        }
        RegistroDolor r = DolorService.nuevo(p, z, Integer.parseInt(d[1]), d[2], "Desde el ingreso", d[3], quien);
        r.fecha = LocalDateTime.now().minusHours(1);
        dolores.save(r);
    }

    private Cama camaLibre(String servicio, String sexo) {
        Cama mejor = null;
        for (Cama c : camas.findByEstado("LIBRE")) {
            if (!servicio.equals(c.servicio) || (c.sexoPermitido != null && !c.sexoPermitido.equals(sexo))) {
                continue;
            }
            if (mejor == null || (mejor.aislamiento && !c.aislamiento)
                || (mejor.aislamiento == c.aislamiento && c.codigo.compareTo(mejor.codigo) < 0)) {
                mejor = c;
            }
        }
        return mejor;
    }

    private Agenda agendaDe(String profesionalId) {
        for (Agenda a : agendas.findAllByOrderByProfesionalNombreAsc()) {
            if (profesionalId.equals(a.profesionalId)) {
                return a;
            }
        }
        return null;
    }

    private Alerta alerta(String rol, String tipo, String sev, Paciente p, String msg, String enlace) {
        Alerta a = new Alerta();
        a.rolDestino = rol;
        a.tipo = tipo;
        a.severidad = sev;
        a.pacienteId = p.id;
        a.pacienteNombre = p.nombreCompleto();
        a.mensaje = msg;
        a.enlace = enlace;
        return a;
    }
}
