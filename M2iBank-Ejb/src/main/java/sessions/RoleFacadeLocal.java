package sessions;

import java.util.List;

import jakarta.ejb.Local;
import entities.Role;

@Local
public interface RoleFacadeLocal {
	
	void create(Role role);

	Role edit(Role role);

    void remove(Role role);

    Role find(Object id);

    List<Role> findAll();

    List<Role> findRange(int[] range);

    long count();
}
