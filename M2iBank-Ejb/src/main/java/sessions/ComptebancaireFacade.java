package sessions;

import jakarta.ejb.LocalBean;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;

import java.util.List;

import entities.Comptebancaire;
import utils.AbstractFacade;

/**
 * Session Bean implementation class ClientFacade
 */
@Stateless
@LocalBean
public class ComptebancaireFacade extends AbstractFacade<Comptebancaire> implements ComptebancaireFacadeLocal {
	@PersistenceContext(unitName = "M2iBank-PU")
    private EntityManager em;

    /**
     * Default constructor. 
     */
    public ComptebancaireFacade() {
    	super(Comptebancaire.class);
    }
       
    /**
     * @see AbstractFacade#AbstractFacade(Class<T>)
     */
    public ComptebancaireFacade(Class<Comptebancaire> entityClass) {
        super(entityClass);
    }
    
    @Override
	protected EntityManager getEntityManager() {
		return em;
	}
    
    @Override
	public List<Comptebancaire> findByNumero(String numero) {
		try {
			TypedQuery<Comptebancaire> query = em.createNamedQuery("Comptebancaire.findByNumero", Comptebancaire.class);
			query.setParameter("numero", numero);
			return query.getResultList();
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}
	}

}
