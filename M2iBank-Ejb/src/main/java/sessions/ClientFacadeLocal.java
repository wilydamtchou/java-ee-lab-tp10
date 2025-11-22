package sessions;

import java.util.List;

import jakarta.ejb.Local;
import entities.Client;

@Local
public interface ClientFacadeLocal {
	
	void create(Client client);

    Client edit(Client client);

    void remove(Client client);

    Client find(Object id);

    List<Client> findAll();

    List<Client> findRange(int[] range);

    long count();
}
