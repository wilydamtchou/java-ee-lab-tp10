package sessions;

import java.util.List;

import jakarta.ejb.Local;
import entities.Typecomptebancaire;

@Local
public interface TypecomptebancaireFacadeLocal {
	
	void create(Typecomptebancaire typecomptebancaire);

	Typecomptebancaire edit(Typecomptebancaire typecomptebancaire);

    void remove(Typecomptebancaire typecomptebancaire);

    Typecomptebancaire find(Object id);

    List<Typecomptebancaire> findAll();

    List<Typecomptebancaire> findRange(int[] range);

    long count();
}
