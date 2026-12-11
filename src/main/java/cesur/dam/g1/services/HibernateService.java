package cesur.dam.g1.services;

import cesur.dam.g1.models.Mascota;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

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
}
