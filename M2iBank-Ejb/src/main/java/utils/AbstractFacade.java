package utils;

import java.util.List;
import jakarta.persistence.EntityManager;

public abstract class AbstractFacade<T> {
	
	private final Class<T> entityClass;

    public AbstractFacade(Class<T> entityClass) {
        this.entityClass = entityClass;
    }

    // Les sous-classes concrètes doivent implémenter ceci pour fournir l'EntityManager
    protected abstract EntityManager getEntityManager();

    // Méthode pour créer une nouvelle entité
    public void create(T entity) {
        getEntityManager().persist(entity);
    }

    // Méthode pour éditer une entité existante
    public T edit(T entity) {
        return getEntityManager().merge(entity);
    }

    // Méthode pour supprimer une entité
    public void remove(T entity) {
        getEntityManager().remove(getEntityManager().contains(entity) ? entity : getEntityManager().merge(entity));
    }

    // Méthode pour trouver une entité par sa clé primaire
    public T find(Object id) {
        return getEntityManager().find(entityClass, id);
    }

    // Méthode pour obtenir toutes les entités d'un type spécifique
    public List<T> findAll() {
    	jakarta.persistence.criteria.CriteriaQuery<T> cq = getEntityManager().getCriteriaBuilder().createQuery(entityClass);
        cq.select(cq.from(entityClass));
        return getEntityManager().createQuery(cq).getResultList();
    }

    // Méthode pour obtenir une plage d'entités
    public List<T> findRange(int[] range) {
    	jakarta.persistence.criteria.CriteriaQuery<T> cq = getEntityManager().getCriteriaBuilder().createQuery(entityClass);
        cq.select(cq.from(entityClass));

        jakarta.persistence.criteria.CriteriaQuery<Long> countQuery = getEntityManager().getCriteriaBuilder().createQuery(Long.class);
        countQuery.select(getEntityManager().getCriteriaBuilder().count(countQuery.from(entityClass)));
        
        jakarta.persistence.TypedQuery<Long> count = getEntityManager().createQuery(countQuery);
        long countVal = count.getSingleResult();

        if (range[0] > countVal || (range[0] + range[1] > countVal)) {
            throw new IllegalArgumentException("Invalid range");
        }

        return getEntityManager().createQuery(cq).setFirstResult(range[0]).setMaxResults(range[1]).getResultList();
    }

    // Méthode pour obtenir le nombre total d'entités
    public long count() {
    	jakarta.persistence.criteria.CriteriaQuery<Long> cq = getEntityManager().getCriteriaBuilder().createQuery(Long.class);
    	jakarta.persistence.criteria.Root<T> rt = cq.from(entityClass);
        cq.select(getEntityManager().getCriteriaBuilder().count(rt));
        jakarta.persistence.TypedQuery<Long> query = getEntityManager().createQuery(cq);
        return query.getSingleResult();
    }
}
