package cesur.dam.g1.services;

import cesur.dam.g1.models.Mascota;
import cesur.dam.g1.models.Visita;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

import java.math.BigDecimal;
import java.util.List;

/**
 * Servicio Hibernate de la clínica.
 * Crea su propia SessionFactory a partir de hibernate.cfg.xml
 * y cada método hace su trabajo dentro de una transacción.
 */
public class HibernateService {

    private final SessionFactory sf;

    /**
     * Crea la SessionFactory leyendo la configuración de hibernate.cfg.xml.
     */
    public HibernateService() {
        var cfg = new Configuration().configure();
        this.sf = cfg.buildSessionFactory();
    }

    /**
     * H6. Guarda una mascota nueva junto con sus visitas en una sola operación.
     * Como visitas tiene cascade PERSIST, con hacer persist de la mascota se guardan también sus visitas.
     *
     * @param mascota mascota con sus visitas ya añadidas con addVisita
     * @return la mascota guardada, ya con su id
     */
    public Mascota guardarMascotaConVisitas(Mascota mascota) {
        if (mascota == null) {
            throw new IllegalArgumentException("La mascota es obligatoria");
        }

        sf.inTransaction((session) -> {
            session.persist(mascota);
        });
        return mascota;
    }

    /**
     * H7. Busca la ficha completa de una mascota con todas sus visitas.
     * Con LEFT JOIN FETCH se traen la mascota y sus visitas en una sola consulta,
     * y si no tiene visitas sale igualmente.
     *
     * @param idMascota id de la mascota
     * @return la mascota con sus visitas, o null si no existe
     */
    public Mascota buscarFichaCompleta(Integer idMascota) {
        return sf.fromTransaction((session) -> {
            return session.createQuery(
                            "FROM Mascota m LEFT JOIN FETCH m.visitas WHERE m.id = :id",
                            Mascota.class)
                    .setParameter("id", idMascota)
                    .uniqueResult();
        });
    }

    /**
     * H8. Pasa una visita de su mascota a otra mascota.
     * La visita conserva su fecha, motivo e importe; solo cambia de mascota.
     * Si la visita o la mascota de destino no existen, no se cambia nada.
     * No hace falta guardar a mano: al hacer commit Hibernate ve el cambio y hace el UPDATE.
     *
     * @param idVisita id de la visita que se mueve
     * @param idMascotaDestino id de la mascota que recibe la visita
     */
    public void moverVisita(Integer idVisita, Integer idMascotaDestino) {
        sf.inTransaction((session) -> {
            Visita visita = session.find(Visita.class, idVisita);
            Mascota destino = session.find(Mascota.class, idMascotaDestino);

            if (visita == null || destino == null) { return; }

            visita.getMascota().removeVisita(visita);
            destino.addVisita(visita);
        });
    }

    /**
     * H9. Lista las visitas con un importe mayor que el que se pasa,
     * ordenadas de mayor a menor importe.
     * Cada visita trae su mascota (la relación es EAGER), así que se puede
     * mostrar el nombre de la mascota y el del dueño.
     *
     * @param importeMinimo importe a partir del cual se muestran las visitas
     * @return lista de visitas, vacía si no hay ninguna
     */
    public List<Visita> visitasCaras(BigDecimal importeMinimo) {
        return sf.fromTransaction((session) -> {
            return session.createQuery(
                            "FROM Visita v WHERE v.importe > :importe ORDER BY v.importe DESC",
                            Visita.class)
                    .setParameter("importe", importeMinimo)
                    .getResultList();
        });
    }
}
