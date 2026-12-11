package cesur.dam.g1.services;

import cesur.dam.g1.models.MascotaRecord;
import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.io.BufferedWriter;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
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

        try {
            return mapper.readValue(new FileReader(ruta), new TypeReference<List<MascotaRecord>>() {});
        } catch (FileNotFoundException e) {
            throw new RuntimeException("El fichero no existe: " + ruta, e);
        } catch (JacksonException e) {
            throw new RuntimeException("Error al leer el fichero JSON " + ruta, e);
        }
    }

    /**
     * H2. Guarda en un fichero de texto la agenda de un día: las visitas de esa fecha,
     * ordenadas por nombre de mascota, con el nombre de la mascota y el motivo.
     *
     * @param mascotas mascotas con sus visitas
     * @param dia      día de la agenda
     * @return ruta del fichero generado
     */
    public String generarAgenda(List<MascotaRecord> mascotas, LocalDate dia) {
        if (mascotas == null || dia == null) {
            throw new IllegalArgumentException("Las mascotas y el día son obligatorios");
        }

        List<String> lineas = new ArrayList<>();
        mascotas.forEach(mascota -> mascota.visitas().stream()
                .filter(visita -> visita.fecha().equals(dia))
                .forEach(visita -> lineas.add(mascota.nombre() + " - " + visita.motivo())));
        lineas.sort(Comparator.naturalOrder());

        String ruta = "agenda_" + dia + ".txt";

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(ruta))) {
            writer.write("AGENDA DEL " + dia);
            writer.newLine();
            writer.write("=".repeat(20));
            writer.newLine();

            if (lineas.isEmpty()) {
                writer.write("No hay visitas este día");
                writer.newLine();
            } else {
                for (String linea : lineas) {
                    writer.write(linea);
                    writer.newLine();
                }
            }

            writer.newLine();
            writer.write("Total de visitas: " + lineas.size());
            writer.newLine();
        } catch (IOException e) {
            throw new RuntimeException("Error al escribir el fichero " + ruta, e);
        }

        return ruta;
    }
}
