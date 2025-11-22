package sessions;

import java.util.List;

import jakarta.ejb.Local;
import entities.Comptebancaire;

@Local
public interface ComptebancaireFacadeLocal {
	
	void create(Comptebancaire comptebancaire);

	Comptebancaire edit(Comptebancaire comptebancaire);

    void remove(Comptebancaire comptebancaire);

    Comptebancaire find(Object id);

    List<Comptebancaire> findAll();

    List<Comptebancaire> findRange(int[] range);

    long count();
    
    List<Comptebancaire> findByNumero(String numero);
}
