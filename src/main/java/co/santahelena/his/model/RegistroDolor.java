package co.santahelena.his.model;

import java.time.LocalDateTime;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

/** Dolor localizado en el mapa corporal del paciente (escala visual análoga EVA 1–10). */
@Document(collection = "dolores")
public class RegistroDolor {
    @Id
    public String id;
    @Indexed
    public String pacienteId;
    public String pacienteNombre;
    public String zona;
    public String zonaNombre;
    /** ANTERIOR o POSTERIOR. */
    public String vista;
    public int x;
    public int y;
    public int intensidad;
    public String tipo;
    public String inicio;
    public String descripcion;
    public LocalDateTime fecha = LocalDateTime.now();
    public String registradoPor;
    public boolean activo = true;
    public LocalDateTime resueltoEn;
    public String resueltoPor;

    /** leve 1–3, moderado 4–6, severo 7–10. */
    public String nivel() {
        return intensidad >= 7 ? "severo" : (intensidad >= 4 ? "moderado" : "leve");
    }
}
