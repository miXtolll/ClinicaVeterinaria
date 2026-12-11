package cesur.dam.g1.services;

import cesur.dam.g1.models.MascotaRecord;
import cesur.dam.g1.models.VisitaRecord;
import com.mysql.cj.jdbc.MysqlDataSource;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Servicio JDBC de la clínica.
 */
public class JdbcService {

    /** URL de conexión a la base de datos. */
    private static final String URL = "jdbc:mysql://localhost:3306/veterinaria";

    /** Usuario de la base de datos. */
    private static final String USUARIO = "root";

    /** Contraseña de la base de datos. */
    private static final String CONTRASENA = "pwd";

    /** Origen de datos del que se obtienen las conexiones. */
    private final DataSource ds;

    /**
     * Crea el servicio y configura su conexión a la base de datos.
     */
    public JdbcService() {
        MysqlDataSource mysqlDataSource = new MysqlDataSource();
        mysqlDataSource.setURL(URL);
        mysqlDataSource.setUser(USUARIO);
        mysqlDataSource.setPassword(CONTRASENA);
        this.ds = mysqlDataSource;
    }

    /**
     * H3. Importa las mascotas a la base de datos, con sus visitas, insertando solo
     * las que no existan (mismo nombre y mismo dueño).
     *
     * @param mascotas mascotas leídas del JSON
     * @return número de mascotas insertadas
     */
    public int importarMascotas(List<MascotaRecord> mascotas) {
        if (mascotas == null) {
            throw new IllegalArgumentException("La lista de mascotas es obligatoria");
        }

        String sqlExiste = "select count(*) from mascota where nombre = ? and nombre_dueno = ?";
        String sqlMascota = "insert into mascota (nombre, especie, fecha_nacimiento, nombre_dueno, " +
                "telefono_dueno, ultima_visita) values (?, ?, ?, ?, ?, ?)";
        String sqlVisita = "insert into visita (fecha, motivo, importe, mascota_id) values (?, ?, ?, ?)";

        int insertadas = 0;

        try (Connection conn = ds.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement pstExiste = conn.prepareStatement(sqlExiste);
                 PreparedStatement pstMascota = conn.prepareStatement(sqlMascota, Statement.RETURN_GENERATED_KEYS);
                 PreparedStatement pstVisita = conn.prepareStatement(sqlVisita)) {

                for (MascotaRecord mascota : mascotas) {
                    pstExiste.setString(1, mascota.nombre());
                    pstExiste.setString(2, mascota.nombreDueno());
                    try (ResultSet rs = pstExiste.executeQuery()) {
                        rs.next();
                        if (rs.getInt(1) > 0) {
                            continue;
                        }
                    }

                    pstMascota.setString(1, mascota.nombre());
                    pstMascota.setString(2, mascota.especie());
                    if (mascota.fechaNacimiento() == null) {
                        pstMascota.setObject(3, null);
                    } else {
                        pstMascota.setDate(3, Date.valueOf(mascota.fechaNacimiento()));
                    }
                    pstMascota.setString(4, mascota.nombreDueno());
                    pstMascota.setString(5, mascota.telefonoDueno());
                    if (mascota.ultimaVisita() == null) {
                        pstMascota.setObject(6, null);
                    } else {
                        pstMascota.setDate(6, Date.valueOf(mascota.ultimaVisita()));
                    }
                    pstMascota.executeUpdate();

                    int idMascota;
                    try (ResultSet rs = pstMascota.getGeneratedKeys()) {
                        rs.next();
                        idMascota = rs.getInt(1);
                    }

                    for (VisitaRecord visita : mascota.visitas()) {
                        pstVisita.setDate(1, Date.valueOf(visita.fecha()));
                        pstVisita.setString(2, visita.motivo());
                        pstVisita.setBigDecimal(3, visita.importe());
                        pstVisita.setInt(4, idMascota);
                        pstVisita.executeUpdate();
                    }

                    insertadas++;
                }

                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw new RuntimeException(e);
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return insertadas;
    }

    /**
     * H4. Registra una visita para una mascota existente y actualiza su última visita.
     * Se hacen las dos operaciones o ninguna.
     *
     * @param idMascota id de la mascota
     * @param fecha     fecha de la visita
     * @param motivo    motivo de la visita
     * @param importe   importe de la visita
     * @return true si se registró la visita, false si la mascota no existe
     */
    public boolean registrarVisita(int idMascota, LocalDate fecha, String motivo, BigDecimal importe) {
        if (fecha == null || importe == null) {
            throw new IllegalArgumentException("La fecha y el importe son obligatorios");
        }

        String sqlActualizar = "update mascota set ultima_visita = ? where id = ?";
        String sqlVisita = "insert into visita (fecha, motivo, importe, mascota_id) values (?, ?, ?, ?)";

        try (Connection conn = ds.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement pstActualizar = conn.prepareStatement(sqlActualizar);
                 PreparedStatement pstVisita = conn.prepareStatement(sqlVisita)) {

                pstActualizar.setDate(1, Date.valueOf(fecha));
                pstActualizar.setInt(2, idMascota);
                if (pstActualizar.executeUpdate() == 0) {
                    conn.rollback();
                    return false;
                }

                pstVisita.setDate(1, Date.valueOf(fecha));
                pstVisita.setString(2, motivo);
                pstVisita.setBigDecimal(3, importe);
                pstVisita.setInt(4, idMascota);
                pstVisita.executeUpdate();

                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                throw new RuntimeException(e);
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * H5. Calcula el importe total facturado por cada mascota, identificada por su id.
     *
     * @return mapa con el id de cada mascota y su importe total
     */
    public Map<Integer, BigDecimal> facturacionPorMascota() {
        String sql = "select m.id, sum(v.importe) as total " +
                "from mascota m left join visita v on v.mascota_id = m.id " +
                "group by m.id order by m.id";

        Map<Integer, BigDecimal> facturacion = new LinkedHashMap<>();

        try (Connection conn = ds.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {
            while (rs.next()) {
                BigDecimal total = rs.getBigDecimal("total");
                if (total == null) {
                    total = BigDecimal.ZERO;
                }
                facturacion.put(rs.getInt("id"), total);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return facturacion;
    }
}
