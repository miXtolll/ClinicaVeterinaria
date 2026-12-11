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
}
