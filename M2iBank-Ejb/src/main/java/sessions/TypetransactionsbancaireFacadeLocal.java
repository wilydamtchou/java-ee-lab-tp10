package sessions;

import java.util.List;

import jakarta.ejb.Local;
import entities.Typetransactionsbancaire;

@Local
public interface TypetransactionsbancaireFacadeLocal {
	
	void create(Typetransactionsbancaire typetransactionsbancaire);

	Typetransactionsbancaire edit(Typetransactionsbancaire typetransactionsbancaire);

    void remove(Typetransactionsbancaire typetransactionsbancaire);

    Typetransactionsbancaire find(Object id);

    List<Typetransactionsbancaire> findAll();

    List<Typetransactionsbancaire> findRange(int[] range);

    long count();
}
