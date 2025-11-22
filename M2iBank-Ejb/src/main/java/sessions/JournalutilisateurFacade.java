package sessions;

import jakarta.ejb.LocalBean;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import entities.Journalutilisateur;
import utils.AbstractFacade;

/**
 * Session Bean implementation class ClientFacade
 */
@Stateless
@LocalBean
public class JournalutilisateurFacade extends AbstractFacade<Journalutilisateur> implements JournalutilisateurFacadeLocal {
	@PersistenceContext(unitName = "M2iBank-PU")
    private EntityManager em;

    /**
     * Default constructor. 
     */
    public JournalutilisateurFacade() {
    	super(Journalutilisateur.class);
    }
       
    /**
     * @see AbstractFacade#AbstractFacade(Class<T>)
     */
    public JournalutilisateurFacade(Class<Journalutilisateur> entityClass) {
        super(entityClass);
    }
    
    @Override
	protected EntityManager getEntityManager() {
		return em;
	}

}
