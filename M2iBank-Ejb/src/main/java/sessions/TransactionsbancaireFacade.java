package sessions;

import jakarta.ejb.LocalBean;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;

import java.util.List;

import entities.Transactionsbancaire;
import utils.AbstractFacade;

/**
 * Session Bean implementation class ClientFacade
 */
@Stateless
@LocalBean
public class TransactionsbancaireFacade extends AbstractFacade<Transactionsbancaire>
		implements TransactionsbancaireFacadeLocal {
	@PersistenceContext(unitName = "M2iBank-PU")
	private EntityManager em;

	/**
	 * Default constructor.
	 */
	public TransactionsbancaireFacade() {
		super(Transactionsbancaire.class);
	}

	/**
	 * @see AbstractFacade#AbstractFacade(Class<T>)
	 */
	public TransactionsbancaireFacade(Class<Transactionsbancaire> entityClass) {
		super(entityClass);
	}

	@Override
	protected EntityManager getEntityManager() {
		return em;
	}

	@Override
	public List<Transactionsbancaire> findByCode(String code) {
		try {
			TypedQuery<Transactionsbancaire> query = em.createNamedQuery("Transactionsbancaire.findByCode",
					Transactionsbancaire.class);
			query.setParameter("code", code);
			return query.getResultList();
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}
	}

	@Override
	public Long findMaxId() {
		try {
			TypedQuery<Long> query = em.createNamedQuery("Transactionsbancaire.findMaxId", Long.class);
			return query.getResultList().get(0);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return 0L;
	}

}
