package sessions;

import java.util.List;

import jakarta.ejb.Local;
import entities.Statutcomptebancaire;

@Local
public interface StatutcomptebancaireFacadeLocal {
	
	void create(Statutcomptebancaire statutcomptebancaire);

	Statutcomptebancaire edit(Statutcomptebancaire statutcomptebancaire);

    void remove(Statutcomptebancaire statutcomptebancaire);

    Statutcomptebancaire find(Object id);

    List<Statutcomptebancaire> findAll();

    List<Statutcomptebancaire> findRange(int[] range);

    long count();
}
