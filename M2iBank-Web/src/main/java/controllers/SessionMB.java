package controllers;

import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.ExternalContext;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpSession;
import sessions.ClientFacadeLocal;
import sessions.ComptebancaireFacadeLocal;
import sessions.JournalutilisateurFacadeLocal;
import sessions.TransactionsbancaireFacadeLocal;
import sessions.UtilisateurFacadeLocal;
import utils.Routine;

import java.io.Serializable;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Optional;

import entities.Journalutilisateur;
import entities.Utilisateur;

@Named("sessionMB")
@SessionScoped
public class SessionMB implements Serializable {
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private String langue = "fr";
	private Utilisateur user = new Utilisateur();
	private ExternalContext extCtx;
	@EJB
	private UtilisateurFacadeLocal utilisateurFacade;
	@EJB
	private JournalutilisateurFacadeLocal journalutilisateurFacade;
	@EJB
	private ClientFacadeLocal clientFacade;
	@EJB
	private ComptebancaireFacadeLocal comptebancaireFacade;
	@EJB
	private TransactionsbancaireFacadeLocal transactionsbancaireFacade;
	private static Long totalUser = 0L;
	private static Long totalClient = 0L;
	private static Long totalBankAccount = 0L;
	private static Long totalTransation = 0L;
	private static Long totalJournal = 0L;
	private static Double soldeBank = 0D;
	private static Double gainBank = 0D;

	@PostConstruct
	public void init() {
		try {
			extCtx = FacesContext.getCurrentInstance().getExternalContext();
			tableauDeBord();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	private void tableauDeBord() {
		totalUser = utilisateurFacade.count();
		totalClient = clientFacade.count();
		totalBankAccount = comptebancaireFacade.count();
		totalTransation = transactionsbancaireFacade.count();
		totalJournal = journalutilisateurFacade.count();
		Optional<Double> sumSoldeOptional = Optional
				.of(comptebancaireFacade.findAll().stream().mapToDouble(n -> n.getSolde()).sum());
		soldeBank = sumSoldeOptional.orElse(0D);
		Optional<Double> sumGainOptional = Optional
				.of(transactionsbancaireFacade.findAll().stream().mapToDouble(n -> n.getCharge()).sum());
		gainBank = sumGainOptional.orElse(0D);
	}

	public String authentification() {
		try {
			extCtx.getFlash().setKeepMessages(true);
			Utilisateur result = utilisateurFacade.findByLoginMdp(user.getLogin(), new Routine().MD5(user.getMdp()));
			if (result != null) {
				user = utilisateurFacade.find(result.getIdutilisateur());
				FacesContext.getCurrentInstance().getExternalContext().getSessionMap().putIfAbsent("user", user);
				journalutilisateurFacade.create(
						new Journalutilisateur("Connection sur M2iBank", Timestamp.valueOf(LocalDateTime.now()), user));
				FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO,
						"Success !", ("Bienvenu(e) " + user.getLogin() + ".")));
				tableauDeBord();
				return "index.xhtml?faces-redirect=true";
			} else {
				FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
						"Echec : ", "Nom d'utilisateur ou Mot de passe incorrect."));
				return "login.xhtml?faces-redirect=true";
			}
		} catch (Exception e) {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_FATAL, "Erreur : ", e.getMessage()));
			return "login.xhtml?faces-redirect=true";
		}
	}

	public String deconnexion() {
		try {
			extCtx.getFlash().setKeepMessages(true);
			FacesContext.getCurrentInstance().getExternalContext().getSessionMap().clear();
			((HttpSession) FacesContext.getCurrentInstance().getExternalContext().getSession(false)).invalidate();
			journalutilisateurFacade.create(
					new Journalutilisateur("Déconnection de M2iBank", Timestamp.valueOf(LocalDateTime.now()), user));
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_INFO, "Success !", ("À bientôt " + user.getLogin() + ".")));
			return "index.xhtml?faces-redirect=true";
		} catch (Exception e) {
			e.printStackTrace();
			return "index.xhtml?faces-redirect=true";
		}
	}

	public void accessControl() {
		try {
			if (!FacesContext.getCurrentInstance().getExternalContext().getSessionMap().containsKey("user")) {
				FacesContext.getCurrentInstance().getExternalContext().redirect("login.xhtml?faces-redirect=true");
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public String anglais() {
		langue = "en";
		return (FacesContext.getCurrentInstance().getExternalContext().getRequestServletPath()
				+ "?faces-redirect=true");
	}

	public String francais() {
		langue = "fr";
		return (FacesContext.getCurrentInstance().getExternalContext().getRequestServletPath()
				+ "?faces-redirect=true");
	}

	public String login() {
		user = new Utilisateur();
		return "login.xhtml?faces-redirect=true";
	}

	public String index() {
		tableauDeBord();
		return "index.xhtml?faces-redirect=true";
	}
	
	public String utilisateurREST() {
		tableauDeBord();
		return "utilisateurREST.xhtml?faces-redirect=true";
	}

	public Utilisateur getUser() {
		return user;
	}

	public void setUser(Utilisateur user) {
		this.user = user;
	}

	public String getLangue() {
		return langue;
	}

	public void setLangue(String langue) {
		this.langue = langue;
	}

	public Long getTotalUser() {
		return totalUser;
	}

	public Long getTotalClient() {
		return totalClient;
	}

	public Long getTotalBankAccount() {
		return totalBankAccount;
	}

	public Long getTotalTransation() {
		return totalTransation;
	}

	public Long getTotalJournal() {
		return totalJournal;
	}

	public Double getSoldeBank() {
		return soldeBank;
	}

	public Double getGainBank() {
		return gainBank;
	}
}
