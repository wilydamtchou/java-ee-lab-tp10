package controllers;

import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.ExternalContext;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import sessions.JournalutilisateurFacadeLocal;
import sessions.RoleFacadeLocal;
import sessions.UtilisateurFacadeLocal;
import utils.Routine;

import java.io.Serializable;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import entities.Journalutilisateur;
import entities.Role;
import entities.Utilisateur;

@Named("utilisateurMB")
@SessionScoped
public class UtilisateurMB implements Serializable {
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private ExternalContext extCtx;
	@EJB
	private UtilisateurFacadeLocal utilisateurFacade;
	@EJB
	private JournalutilisateurFacadeLocal journalutilisateurFacade;
	@EJB
	private RoleFacadeLocal roleFacade;
	private Utilisateur user = new Utilisateur();
	private List<Utilisateur> listUtilisateur = new ArrayList<Utilisateur>();
	private Utilisateur utilisateur = new Utilisateur();
	private List<Role> listRole = new ArrayList<Role>();
	private Integer selectedRole;
	private String action = "add";

	@PostConstruct
	public void init() {
		try {
			extCtx = FacesContext.getCurrentInstance().getExternalContext();
			user = (Utilisateur) extCtx.getSessionMap().get("user");
			loadListUtilisateur();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public void loadListUtilisateur() {
		try {
			listUtilisateur = utilisateurFacade.findAll();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public String listUtilisateur() {
		try {
			extCtx.getFlash().setKeepMessages(true);
			loadListUtilisateur();
			return "listUtilisateur.xhtml?faces-redirect=true";
		} catch (Exception e) {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_FATAL, "Erreur : ", e.getMessage()));
			return "listUtilisateur.xhtml?faces-redirect=true";
		}
	}

	public String addUtilisateur() {
		try {
			extCtx.getFlash().setKeepMessages(true);
			action = "add";
			selectedRole = null;
			listRole = roleFacade.findAll();
			this.utilisateur = new Utilisateur();
			return "addEditUtilisateur.xhtml?faces-redirect=true";
		} catch (Exception e) {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_FATAL, "Erreur : ", e.getMessage()));
			return "addEditUtilisateur.xhtml?faces-redirect=true";
		}
	}
	
	public String editUtilisateurProfil() {
		try {
			extCtx.getFlash().setKeepMessages(true);
			action = "modify";
			selectedRole = user.getRole().getIdroles();
			listRole = roleFacade.findAll();
			this.utilisateur = user;
			this.utilisateur.setMdp("");
			return "addEditUtilisateur.xhtml?faces-redirect=true";
		} catch (Exception e) {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_FATAL, "Erreur : ", e.getMessage()));
			return "addEditUtilisateur.xhtml?faces-redirect=true";
		}
	}

	public String editUtilisateur(Utilisateur utilisateur) {
		try {
			extCtx.getFlash().setKeepMessages(true);
			action = "modify";
			this.utilisateur = utilisateurFacade.find(utilisateur.getIdutilisateur());
			selectedRole = this.utilisateur.getRole().getIdroles();
			listRole = roleFacade.findAll();
			this.utilisateur.setMdp("");
			return "addEditUtilisateur.xhtml?faces-redirect=true";
		} catch (Exception e) {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_FATAL, "Erreur : ", e.getMessage()));
			return "addEditUtilisateur.xhtml?faces-redirect=true";
		}
	}

	public String delete(Utilisateur utilisateur) {
		try {
			extCtx.getFlash().setKeepMessages(true);
			if (!utilisateur.getIdutilisateur().equals(1L)) {
				utilisateurFacade.remove(utilisateur);
				journalutilisateurFacade.create(
						new Journalutilisateur("Supprimer un utilisateur", Timestamp.valueOf(LocalDateTime.now()), user));
				loadListUtilisateur();
				FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO,
						"Succès ! ", "Suppression effectuée avec succès."));
			} else {
				FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
						"Echec : ", "Impossible de Supprimer le Super Administrateur."));
			}
			return "listUtilisateur.xhtml?faces-redirect=true";
		} catch (Exception e) {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_FATAL, "Erreur : ", e.getMessage()));
			return "listUtilisateur.xhtml?faces-redirect=true";
		}
	}

	public String save() {
		try {
			extCtx.getFlash().setKeepMessages(true);
			utilisateur.setMdp(new Routine().MD5(utilisateur.getMdp()));
			utilisateur.setRole(roleFacade.find(selectedRole));
			switch (action) {
			case "add":
				if (utilisateurFacade.findByLogin(utilisateur.getLogin()).isEmpty()) {
					utilisateurFacade.create(utilisateur);
					journalutilisateurFacade.create(
							new Journalutilisateur("Créer un utilisateur", Timestamp.valueOf(LocalDateTime.now()), user));
					FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO,
							"Succès ! ", "Création effectuée avec succès."));
				} else {
					FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
							"Echec : ", "Nom d'utilisateur déjà existant."));
				}
				break;
			case "modify":
				utilisateurFacade.edit(utilisateur);
				journalutilisateurFacade
						.create(new Journalutilisateur("Modifier un utilisateur", Timestamp.valueOf(LocalDateTime.now()), user));
				FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO,
						"Succès ! ", "Modification effectuée avec succès."));
				break;
			default:
				FacesContext.getCurrentInstance().addMessage(null,
						new FacesMessage(FacesMessage.SEVERITY_ERROR, "Echec : ", "Opération inconnue."));
			}
			loadListUtilisateur();
			return "listUtilisateur.xhtml?faces-redirect=true";
		} catch (Exception e) {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_FATAL, "Erreur : ", e.getMessage()));
			return "listUtilisateur.xhtml?faces-redirect=true";
		}
	}

	public Utilisateur getUtilisateur() {
		return utilisateur;
	}

	public void setUtilisateur(Utilisateur utilisateur) {
		this.utilisateur = utilisateur;
	}

	public List<Utilisateur> getListUtilisateur() {
		return listUtilisateur;
	}

	public Integer getSelectedRole() {
		return selectedRole;
	}

	public void setSelectedRole(Integer selectedRole) {
		this.selectedRole = selectedRole;
	}

	public List<Role> getListRole() {
		return listRole;
	}

	public String getAction() {
		return action;
	}
}
