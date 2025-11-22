package sessions;

import java.util.List;

import jakarta.ejb.Local;
import entities.Transactionsbancaire;

@Local
public interface TransactionsbancaireFacadeLocal {
	
	void create(Transactionsbancaire transactionsbancaire);

	Transactionsbancaire edit(Transactionsbancaire transactionsbancaire);

    void remove(Transactionsbancaire transactionsbancaire);

    Transactionsbancaire find(Object id);

    List<Transactionsbancaire> findAll();

    List<Transactionsbancaire> findRange(int[] range);

    long count();
    
    List<Transactionsbancaire> findByCode(String code);
    
    Long findMaxId();
}
