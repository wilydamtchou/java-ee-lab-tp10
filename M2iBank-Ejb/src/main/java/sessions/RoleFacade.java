package sessions;

import jakarta.ejb.LocalBean;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import entities.Role;
import utils.AbstractFacade;

/**
 * Session Bean implementation class ClientFacade
 */
@Stateless
@LocalBean
public class RoleFacade extends AbstractFacade<Role> implements RoleFacadeLocal {
	@PersistenceContext(unitName = "M2iBank-PU")
    private EntityManager em;

    /**
     * Default constructor. 
     */
    public RoleFacade() {
    	super(Role.class);
    }
       
    /**
     * @see AbstractFacade#AbstractFacade(Class<T>)
     */
    public RoleFacade(Class<Role> entityClass) {
        super(entityClass);
    }
    
    @Override
	protected EntityManager getEntityManager() {
		return em;
	}

}
