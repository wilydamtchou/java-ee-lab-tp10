package sessions;

import java.util.List;

import jakarta.ejb.Local;
import entities.Journalutilisateur;

@Local
public interface JournalutilisateurFacadeLocal {
	
	void create(Journalutilisateur journalutilisateur);

	Journalutilisateur edit(Journalutilisateur journalutilisateur);

    void remove(Journalutilisateur journalutilisateur);

    Journalutilisateur find(Object id);

    List<Journalutilisateur> findAll();

    List<Journalutilisateur> findRange(int[] range);

    long count();
}
