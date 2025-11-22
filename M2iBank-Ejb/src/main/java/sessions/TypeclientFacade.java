package sessions;

import jakarta.ejb.LocalBean;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import entities.Typeclient;
import utils.AbstractFacade;

/**
 * Session Bean implementation class ClientFacade
 */
@Stateless
@LocalBean
public class TypeclientFacade extends AbstractFacade<Typeclient> implements TypeclientFacadeLocal {
	@PersistenceContext(unitName = "M2iBank-PU")
    private EntityManager em;

    /**
     * Default constructor. 
     */
    public TypeclientFacade() {
    	super(Typeclient.class);
    }
       
    /**
     * @see AbstractFacade#AbstractFacade(Class<T>)
     */
    public TypeclientFacade(Class<Typeclient> entityClass) {
        super(entityClass);
    }
    
    @Override
	protected EntityManager getEntityManager() {
		return em;
	}

}
