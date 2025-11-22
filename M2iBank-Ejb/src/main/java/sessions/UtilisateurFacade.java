package sessions;

import jakarta.ejb.LocalBean;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;

import java.util.List;

import entities.Utilisateur;
import utils.AbstractFacade;

/**
 * Session Bean implementation class UtilisateurFacade
 */
@Stateless
@LocalBean
public class UtilisateurFacade extends AbstractFacade<Utilisateur> implements UtilisateurFacadeLocal {
	@PersistenceContext(unitName = "M2iBank-PU")
	private EntityManager em;

	/**
	 * Default constructor.
	 */
	public UtilisateurFacade() {
		super(Utilisateur.class);
	}

	/**
	 * @see AbstractFacade#AbstractFacade(Class<T>)
	 */
	public UtilisateurFacade(Class<Utilisateur> entityClass) {
		super(entityClass);
	}

	@Override
	protected EntityManager getEntityManager() {
		return em;
	}

	@Override
	public Utilisateur findByLoginMdp(String login, String mdp) {
		try {
			TypedQuery<Utilisateur> query = em.createNamedQuery("Utilisateur.findByLoginMdp", Utilisateur.class);
			query.setParameter("login", login).setParameter("mdp", mdp);
			return (query.getResultList().isEmpty() ? null : query.getResultList().get(0));
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}
	}

	@Override
	public List<Utilisateur> findByLogin(String login) {
		try {
			TypedQuery<Utilisateur> query = em.createNamedQuery("Utilisateur.findByLogin", Utilisateur.class);
			query.setParameter("login", login);
			return query.getResultList();
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}
	}

}
