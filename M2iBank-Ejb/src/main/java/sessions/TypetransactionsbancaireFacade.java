package sessions;

import jakarta.ejb.LocalBean;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import entities.Typetransactionsbancaire;
import utils.AbstractFacade;

/**
 * Session Bean implementation class ClientFacade
 */
@Stateless
@LocalBean
public class TypetransactionsbancaireFacade extends AbstractFacade<Typetransactionsbancaire> implements TypetransactionsbancaireFacadeLocal {
	@PersistenceContext(unitName = "M2iBank-PU")
    private EntityManager em;

    /**
     * Default constructor. 
     */
    public TypetransactionsbancaireFacade() {
    	super(Typetransactionsbancaire.class);
    }
       
    /**
     * @see AbstractFacade#AbstractFacade(Class<T>)
     */
    public TypetransactionsbancaireFacade(Class<Typetransactionsbancaire> entityClass) {
        super(entityClass);
    }
    
    @Override
	protected EntityManager getEntityManager() {
		return em;
	}

}
