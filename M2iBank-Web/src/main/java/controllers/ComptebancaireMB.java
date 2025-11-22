package controllers;

import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.ExternalContext;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import sessions.ClientFacadeLocal;
import sessions.ComptebancaireFacadeLocal;
import sessions.JournalutilisateurFacadeLocal;
import sessions.StatutcomptebancaireFacadeLocal;
import sessions.TypecomptebancaireFacadeLocal;

import java.io.Serializable;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import entities.Client;
import entities.Comptebancaire;
import entities.Journalutilisateur;
import entities.Statutcomptebancaire;
import entities.Typecomptebancaire;
import entities.Utilisateur;

@Named("comptebancaireMB")
@SessionScoped
public class ComptebancaireMB implements Serializable {
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private ExternalContext extCtx;
	@EJB
	private ComptebancaireFacadeLocal comptebancaireFacade;
	@EJB
	private JournalutilisateurFacadeLocal journalutilisateurFacade;
	@EJB
	private ClientFacadeLocal clientFacade;
	@EJB
	private StatutcomptebancaireFacadeLocal statutcomptebancaireFacade;
	@EJB
	private TypecomptebancaireFacadeLocal typecomptebancaireFacade;
	private Utilisateur user = new Utilisateur();
	private List<Comptebancaire> listComptebancaire = new ArrayList<Comptebancaire>();
	private Comptebancaire comptebancaire = new Comptebancaire();
	private List<Client> listClient = new ArrayList<Client>();
	private Long selectedClient;
	private List<Statutcomptebancaire> listStatutcomptebancaire = new ArrayList<Statutcomptebancaire>();
	private Integer selectedStatutcomptebancaire;
	private List<Typecomptebancaire> listTypecomptebancaire = new ArrayList<Typecomptebancaire>();
	private Integer selectedTypecomptebancaire;
	private String action = "add";

	@PostConstruct
	public void init() {
		try {
			extCtx = FacesContext.getCurrentInstance().getExternalContext();
			user = (Utilisateur) extCtx.getSessionMap().get("user");
			loadListComptebancaire();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public void loadListComptebancaire() {
		try {
			listComptebancaire = comptebancaireFacade.findAll();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public String listComptebancaire() {
		try {
			extCtx.getFlash().setKeepMessages(true);
			loadListComptebancaire();
			return "listComptebancaire.xhtml?faces-redirect=true";
		} catch (Exception e) {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_FATAL, "Erreur : ", e.getMessage()));
			return "listComptebancaire.xhtml?faces-redirect=true";
		}
	}

	public String addComptebancaire() {
		try {
			extCtx.getFlash().setKeepMessages(true);
			action = "add";
			selectedClient = null;
			listClient = clientFacade.findAll();
			listStatutcomptebancaire = statutcomptebancaireFacade.findAll();
			selectedStatutcomptebancaire = listStatutcomptebancaire.stream()
					.filter(n -> n.getNom().equalsIgnoreCase("Actif")).findFirst().orElseGet(null)
					.getIdstatutcomptebancaire();
			listTypecomptebancaire = typecomptebancaireFacade.findAll();
			selectedTypecomptebancaire = null;
			this.comptebancaire = new Comptebancaire();
			this.comptebancaire.setSolde(0D);
			genererNumeroCompte();
			return "addEditComptebancaire.xhtml?faces-redirect=true";
		} catch (Exception e) {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_FATAL, "Erreur : ", e.getMessage()));
			return "addEditComptebancaire.xhtml?faces-redirect=true";
		}
	}

	public String editComptebancaire(Comptebancaire comptebancaire) {
		try {
			extCtx.getFlash().setKeepMessages(true);
			action = "modify";
			this.comptebancaire = comptebancaireFacade.find(comptebancaire.getIdcomptebancaire());
			listClient.clear();
			listClient.add(this.comptebancaire.getClient());
			selectedClient = this.comptebancaire.getClient().getIdclient();
			listStatutcomptebancaire = statutcomptebancaireFacade.findAll();
			selectedStatutcomptebancaire = this.comptebancaire.getStatutcomptebancaire().getIdstatutcomptebancaire();
			listTypecomptebancaire.clear();
			listTypecomptebancaire.add(this.comptebancaire.getTypecomptebancaire());
			selectedTypecomptebancaire = this.comptebancaire.getTypecomptebancaire().getIdtypecomptebancaire();
			return "addEditComptebancaire.xhtml?faces-redirect=true";
		} catch (Exception e) {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_FATAL, "Erreur : ", e.getMessage()));
			return "addEditComptebancaire.xhtml?faces-redirect=true";
		}
	}

	public String delete(Comptebancaire comptebancaire) {
		try {
			extCtx.getFlash().setKeepMessages(true);
			if (comptebancaire.getTransactionsbancaires1().isEmpty()
					&& comptebancaire.getTransactionsbancaires2().isEmpty()) {
				comptebancaireFacade.remove(comptebancaire);
				journalutilisateurFacade.create(
						new Journalutilisateur("Supprimer un compte bancaire", Timestamp.valueOf(LocalDateTime.now()), user));
				loadListComptebancaire();
				FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO,
						"Succès ! ", "Suppression effectuée avec succès."));
			} else {
				FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
						"Echec : ", "Impossible de Supprimer compte bancaire ayant une transaction."));
			}
			return "listComptebancaire.xhtml?faces-redirect=true";
		} catch (Exception e) {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_FATAL, "Erreur : ", e.getMessage()));
			return "listComptebancaire.xhtml?faces-redirect=true";
		}
	}

	public String save() {
		try {
			extCtx.getFlash().setKeepMessages(true);
			comptebancaire.setClient(clientFacade.find(selectedClient));
			comptebancaire.setStatutcomptebancaire(statutcomptebancaireFacade.find(selectedStatutcomptebancaire));
			comptebancaire.setTypecomptebancaire(typecomptebancaireFacade.find(selectedTypecomptebancaire));
			switch (action) {
			case "add":
				if (comptebancaireFacade.findByNumero(comptebancaire.getNumero()).isEmpty()) {
					comptebancaireFacade.create(comptebancaire);
					journalutilisateurFacade.create(
							new Journalutilisateur("Créer un compte bancaire", Timestamp.valueOf(LocalDateTime.now()), user));
					FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO,
							"Succès ! ", "Création effectuée avec succès."));
				} else {
					FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
							"Echec : ", "Numero de compte déjà existant."));
				}
				break;
			case "modify":
				comptebancaireFacade.edit(comptebancaire);
				journalutilisateurFacade.create(
						new Journalutilisateur("Modifier un compte bancaire", Timestamp.valueOf(LocalDateTime.now()), user));
				FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO,
						"Succès ! ", "Modification effectuée avec succès."));
				break;
			default:
				FacesContext.getCurrentInstance().addMessage(null,
						new FacesMessage(FacesMessage.SEVERITY_ERROR, "Echec : ", "Opération inconnue."));
			}
			loadListComptebancaire();
			return "listComptebancaire.xhtml?faces-redirect=true";
		} catch (Exception e) {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_FATAL, "Erreur : ", e.getMessage()));
			return "listComptebancaire.xhtml?faces-redirect=true";
		}
	}

	public void genererNumeroCompte() {
		try {
			long numero = (long) (Math.random() * ((999999999999L - 100000000000L) + 1L) + 100000000000L);
			while (!comptebancaireFacade.findByNumero(String.valueOf(numero)).isEmpty()) {
				numero = (long) (Math.random() * ((999999999999L - 100000000000L) + 1L) + 100000000000L);
			}
			comptebancaire.setNumero(String.valueOf(numero));
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public Comptebancaire getComptebancaire() {
		return comptebancaire;
	}

	public void setComptebancaire(Comptebancaire comptebancaire) {
		this.comptebancaire = comptebancaire;
	}

	public Long getSelectedClient() {
		return selectedClient;
	}

	public void setSelectedClient(Long selectedClient) {
		this.selectedClient = selectedClient;
	}

	public List<Comptebancaire> getListComptebancaire() {
		return listComptebancaire;
	}

	public List<Client> getListClient() {
		return listClient;
	}

	public Integer getSelectedStatutcomptebancaire() {
		return selectedStatutcomptebancaire;
	}

	public void setSelectedStatutcomptebancaire(Integer selectedStatutcomptebancaire) {
		this.selectedStatutcomptebancaire = selectedStatutcomptebancaire;
	}

	public Integer getSelectedTypecomptebancaire() {
		return selectedTypecomptebancaire;
	}

	public void setSelectedTypecomptebancaire(Integer selectedTypecomptebancaire) {
		this.selectedTypecomptebancaire = selectedTypecomptebancaire;
	}

	public List<Statutcomptebancaire> getListStatutcomptebancaire() {
		return listStatutcomptebancaire;
	}

	public List<Typecomptebancaire> getListTypecomptebancaire() {
		return listTypecomptebancaire;
	}

	public String getAction() {
		return action;
	}
}
