package sessions;

import jakarta.ejb.LocalBean;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import entities.Client;
import utils.AbstractFacade;

/**
 * Session Bean implementation class ClientFacade
 */
@Stateless
@LocalBean
public class ClientFacade extends AbstractFacade<Client> implements ClientFacadeLocal {
	@PersistenceContext(unitName = "M2iBank-PU")
    private EntityManager em;

    /**
     * Default constructor. 
     */
    public ClientFacade() {
    	super(Client.class);
    }
       
    /**
     * @see AbstractFacade#AbstractFacade(Class<T>)
     */
    public ClientFacade(Class<Client> entityClass) {
        super(entityClass);
    }
    
    @Override
	protected EntityManager getEntityManager() {
		return em;
	}

}
