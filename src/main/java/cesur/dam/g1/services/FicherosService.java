package cesur.dam.g1.services;

import cesur.dam.g1.models.MascotaRecord;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.File;
import java.io.IOException;
import java.util.List;

/**
 * Servicio de ficheros de la clínica.
 */
public class FicherosService {

    /**
     * H1. Carga las mascotas del fichero JSON.
     *
     * @param ruta ruta del fichero JSON
     * @return lista de mascotas con sus visitas
     */
    public List<MascotaRecord> leerMascotas(String ruta) {
        if (ruta == null || ruta.isBlank()) {
            throw new IllegalArgumentException("La ruta no puede estar vacía");
        }

        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());

        try {
            return mapper.readValue(new File(ruta), new TypeReference<List<MascotaRecord>>() {});
        } catch (IOException e) {
            throw new RuntimeException("Error al leer el fichero " + ruta, e);
        }
    }
}
