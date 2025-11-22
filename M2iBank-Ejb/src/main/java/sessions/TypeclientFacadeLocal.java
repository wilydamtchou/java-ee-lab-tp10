package sessions;

import java.util.List;

import jakarta.ejb.Local;
import entities.Typeclient;

@Local
public interface TypeclientFacadeLocal {
	
	void create(Typeclient typeclient);

	Typeclient edit(Typeclient typeclient);

	void remove(Typeclient typeclient);

	Typeclient find(Object id);

	List<Typeclient> findAll();

	List<Typeclient> findRange(int[] range);

	long count();
}
