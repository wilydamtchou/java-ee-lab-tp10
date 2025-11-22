package sessions;

import java.util.List;

import jakarta.ejb.Local;
import entities.Utilisateur;

@Local
public interface UtilisateurFacadeLocal {

    void create(Utilisateur utilisateur);

    Utilisateur edit(Utilisateur utilisateur);

    void remove(Utilisateur utilisateur);

    Utilisateur find(Object id);

    List<Utilisateur> findAll();

    List<Utilisateur> findRange(int[] range);

    long count();
    
    Utilisateur findByLoginMdp(String login, String mdp);
    
    List<Utilisateur> findByLogin(String login);

}
