package co.santahelena.his.repo;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import co.santahelena.his.model.RegistroDolor;

public interface DolorRepo extends MongoRepository<RegistroDolor, String> {
    List<RegistroDolor> findByPacienteIdOrderByFechaDesc(String pacienteId);

    List<RegistroDolor> findByPacienteIdAndActivoTrueOrderByIntensidadDesc(String pacienteId);
}
