package controllers;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import jakarta.ejb.EJB;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.ExternalContext;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import jakarta.transaction.UserTransaction;
import sessions.ComptebancaireFacadeLocal;
import sessions.JournalutilisateurFacadeLocal;
import sessions.TransactionsbancaireFacadeLocal;
import sessions.TypetransactionsbancaireFacadeLocal;

import java.io.Serializable;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import entities.Comptebancaire;
import entities.Journalutilisateur;
import entities.Transactionsbancaire;
import entities.Typetransactionsbancaire;
import entities.Utilisateur;

@Named("transactionsbancaireMB")
@SessionScoped
public class TransactionsbancaireMB implements Serializable {
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private ExternalContext extCtx;
	@Resource
	private UserTransaction ut;
	@EJB
	private ComptebancaireFacadeLocal comptebancaireFacade;
	@EJB
	private JournalutilisateurFacadeLocal journalutilisateurFacade;
	@EJB
	private TransactionsbancaireFacadeLocal transactionsbancaireFacade;
	@EJB
	private TypetransactionsbancaireFacadeLocal typetransactionsbancaireFacade;
	private Utilisateur user = new Utilisateur();
	private List<Comptebancaire> listComptebancaire1 = new ArrayList<Comptebancaire>();
	private List<Comptebancaire> listComptebancaire2 = new ArrayList<Comptebancaire>();
	private Long selectedComptebancaire1;
	private Long selectedComptebancaire2;
	private List<Transactionsbancaire> listTransactionsbancaire = new ArrayList<Transactionsbancaire>();
	private Transactionsbancaire transactionsbancaire = new Transactionsbancaire();
	private List<Typetransactionsbancaire> listTypetransactionsbancaire = new ArrayList<Typetransactionsbancaire>();
	private Integer selectedTypetransactionsbancaire;
	private String action = "add";
	private String codeTransactionRecherche = "";

	@PostConstruct
	public void init() {
		try {
			extCtx = FacesContext.getCurrentInstance().getExternalContext();
			user = (Utilisateur) extCtx.getSessionMap().get("user");
			loadListTransactionsbancaire();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public String filterTransactionsbancaireByCode() {
		try {
			extCtx.getFlash().setKeepMessages(true);
			listTransactionsbancaire = transactionsbancaireFacade.findByCode(codeTransactionRecherche);
			return "listTransactionsbancaire.xhtml?faces-redirect=true";
		} catch (Exception e) {
			e.printStackTrace();
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_FATAL, "Erreur : ", e.getMessage()));
			return "listTransactionsbancaire.xhtml?faces-redirect=true";
		}
	}

	public void loadListTransactionsbancaire() {
		try {
			listTransactionsbancaire = transactionsbancaireFacade.findAll();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public String listTransactionsbancaire() {
		try {
			extCtx.getFlash().setKeepMessages(true);
			loadListTransactionsbancaire();
			return "listTransactionsbancaire.xhtml?faces-redirect=true";
		} catch (Exception e) {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_FATAL, "Erreur : ", e.getMessage()));
			return "listTransactionsbancaire.xhtml?faces-redirect=true";
		}
	}

	public String addTransactionsbancaire() {
		try {
			extCtx.getFlash().setKeepMessages(true);
			action = "add";
			listComptebancaire1 = comptebancaireFacade.findAll();
			selectedComptebancaire1 = null;
			listComptebancaire2 = comptebancaireFacade.findAll();
			selectedComptebancaire2 = null;
			listTypetransactionsbancaire = typetransactionsbancaireFacade.findAll();
			selectedTypetransactionsbancaire = null;
			this.transactionsbancaire = new Transactionsbancaire();
			this.transactionsbancaire.setMontant(0D);
			this.transactionsbancaire.setCharge(0D);
			this.transactionsbancaire.setMontantTotal(0D);
			return "addEditTransactionsbancaire.xhtml?faces-redirect=true";
		} catch (Exception e) {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_FATAL, "Erreur : ", e.getMessage()));
			return "addEditTransactionsbancaire.xhtml?faces-redirect=true";
		}
	}

	public String delete(Transactionsbancaire transactionsbancaire) {
		try {
			extCtx.getFlash().setKeepMessages(true);
			transactionsbancaireFacade.remove(transactionsbancaire);
			journalutilisateurFacade.create(new Journalutilisateur("Supprimer une transaction bancaire",
					Timestamp.valueOf(LocalDateTime.now()), user));
			loadListTransactionsbancaire();
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_INFO, "Succès ! ", "Suppression effectuée avec succès."));
			return "listTransactionsbancaire.xhtml?faces-redirect=true";
		} catch (Exception e) {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_FATAL, "Erreur : ", e.getMessage()));
			return "listTransactionsbancaire.xhtml?faces-redirect=true";
		}
	}

	public String save() {
		try {
			extCtx.getFlash().setKeepMessages(true);
			evalueMontantTotalTransaction();
			// Controle du montant
			if (transactionsbancaire.getMontantTotal() <= 0D) {
				FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
						"Echec : ", "Le montant d'une transaction doit être supérieur à 0."));
				return null;
			} else if (transactionsbancaire.getMontantTotal() > 100000D) {
				FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
						"Echec : ", "Le montant d'une transaction ne doit pas être supérieur à 100 000 €."));
				return null;
			}
			// Controle du solde du compte
			if (transactionsbancaire.getTypetransactionsbancaire().getNom().equalsIgnoreCase("Virement")
					|| transactionsbancaire.getTypetransactionsbancaire().getNom().equalsIgnoreCase("Retrait")) {
				Comptebancaire cb = comptebancaireFacade.find(selectedComptebancaire1);
				if ((cb.getSolde() + cb.getClient().getTypeclient().getMaxdecouvert())
						- transactionsbancaire.getMontantTotal() < 0D) {
					FacesContext.getCurrentInstance().addMessage(null,
							new FacesMessage(FacesMessage.SEVERITY_ERROR, "Echec : ", "Solde du compte insuffisant."));
					return null;
				}
			}
			transactionsbancaire.setComptebancaire1(comptebancaireFacade.find(selectedComptebancaire1));
			transactionsbancaire.setComptebancaire2(
					selectedComptebancaire2 != null ? comptebancaireFacade.find(selectedComptebancaire2) : null);
			transactionsbancaire.setDateheure(Timestamp.valueOf(LocalDateTime.now()));
			transactionsbancaire.setUtilisateur(user);
			switch (action) {
			case "add":
				genererCodeTransaction();
				// Utiliser une transaction pour préserver la cohérence de la BD
				ut.begin();
				try {
					if (transactionsbancaire.getTypetransactionsbancaire().getNom().equalsIgnoreCase("Virement")) {
						Comptebancaire cb1 = comptebancaireFacade.find(selectedComptebancaire1);
						cb1.setSolde(cb1.getSolde() - transactionsbancaire.getMontantTotal());
						comptebancaireFacade.edit(cb1);
						Comptebancaire cb2 = comptebancaireFacade.find(selectedComptebancaire2);
						cb2.setSolde(cb2.getSolde() + transactionsbancaire.getMontant());
						comptebancaireFacade.edit(cb2);
					} else if (transactionsbancaire.getTypetransactionsbancaire().getNom()
							.equalsIgnoreCase("Retrait")) {
						Comptebancaire cb1 = comptebancaireFacade.find(selectedComptebancaire1);
						cb1.setSolde(cb1.getSolde() - transactionsbancaire.getMontantTotal());
						comptebancaireFacade.edit(cb1);
					} else {
						Comptebancaire cb1 = comptebancaireFacade.find(selectedComptebancaire1);
						cb1.setSolde(cb1.getSolde() + transactionsbancaire.getMontant());
						comptebancaireFacade.edit(cb1);
					}
					transactionsbancaireFacade.create(transactionsbancaire);
					// Confirmer tous les opérations
					ut.commit();
				} catch (Exception e) {
					e.printStackTrace();
					// Annuler tous les opérations
					ut.rollback();
				}
				journalutilisateurFacade.create(new Journalutilisateur("Créer une transaction bancaire",
						Timestamp.valueOf(LocalDateTime.now()), user));
				FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO,
						"Succès ! ", "Transaction effectuée avec succès."));
				break;
			default:
				FacesContext.getCurrentInstance().addMessage(null,
						new FacesMessage(FacesMessage.SEVERITY_ERROR, "Echec : ", "Opération inconnue."));
			}
			loadListTransactionsbancaire();
			return "listTransactionsbancaire.xhtml?faces-redirect=true";
		} catch (

		Exception e) {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_FATAL, "Erreur : ", e.getMessage()));
			return "listTransactionsbancaire.xhtml?faces-redirect=true";
		}
	}

	public void evalueMontantTotalTransaction() {
		try {
			transactionsbancaire.setMontantTotal(transactionsbancaire.getMontant() + calculChargeTransaction());
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public Double calculChargeTransaction() {
		double charges = 0D;
		try {
			if (transactionsbancaire.getTypetransactionsbancaire() != null) {
				if (transactionsbancaire.getTypetransactionsbancaire().getTauxcharge() > 0F) {
					charges = ((transactionsbancaire.getMontant()
							* transactionsbancaire.getTypetransactionsbancaire().getTauxcharge()) / 100D);
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		transactionsbancaire.setCharge(charges);
		return charges;
	}

	public void genererCodeTransaction() {
		try {
			String code = "TS." + System.currentTimeMillis();
			while (!transactionsbancaireFacade.findByCode(code).isEmpty()) {
				code = "TS." + System.currentTimeMillis();
			}
			transactionsbancaire.setCode(String.valueOf(code));
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public void selectTypetransaction() {
		try {
			listComptebancaire1.clear();
			selectedComptebancaire1 = null;
			listComptebancaire2.clear();
			selectedComptebancaire2 = null;
			if (selectedTypetransactionsbancaire != null) {
				transactionsbancaire.setTypetransactionsbancaire(
						typetransactionsbancaireFacade.find(selectedTypetransactionsbancaire));
				listComptebancaire1.addAll(comptebancaireFacade.findAll().stream()
						.filter(n -> n.getStatutcomptebancaire().getNom().equalsIgnoreCase("Actif"))
						.collect(Collectors.toList()));
				evalueMontantTotalTransaction();
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public void selectCompte() {
		try {
			listComptebancaire2.clear();
			selectedComptebancaire2 = null;
			if (selectedTypetransactionsbancaire != null && selectedComptebancaire1 != null) {
				if (transactionsbancaire.getTypetransactionsbancaire().getNom().equalsIgnoreCase("Virement")) {
					listComptebancaire2.addAll(listComptebancaire1.stream()
							.filter(n -> !n.getIdcomptebancaire().equals(selectedComptebancaire1))
							.collect(Collectors.toList()));
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public Long getSelectedComptebancaire1() {
		return selectedComptebancaire1;
	}

	public void setSelectedComptebancaire1(Long selectedComptebancaire1) {
		this.selectedComptebancaire1 = selectedComptebancaire1;
	}

	public Long getSelectedComptebancaire2() {
		return selectedComptebancaire2;
	}

	public void setSelectedComptebancaire2(Long selectedComptebancaire2) {
		this.selectedComptebancaire2 = selectedComptebancaire2;
	}

	public Transactionsbancaire getTransactionsbancaire() {
		return transactionsbancaire;
	}

	public void setTransactionsbancaire(Transactionsbancaire transactionsbancaire) {
		this.transactionsbancaire = transactionsbancaire;
	}

	public Integer getSelectedTypetransactionsbancaire() {
		return selectedTypetransactionsbancaire;
	}

	public void setSelectedTypetransactionsbancaire(Integer selectedTypetransactionsbancaire) {
		this.selectedTypetransactionsbancaire = selectedTypetransactionsbancaire;
	}

	public List<Comptebancaire> getListComptebancaire1() {
		return listComptebancaire1;
	}

	public List<Comptebancaire> getListComptebancaire2() {
		return listComptebancaire2;
	}

	public List<Transactionsbancaire> getListTransactionsbancaire() {
		return listTransactionsbancaire;
	}

	public List<Typetransactionsbancaire> getListTypetransactionsbancaire() {
		return listTypetransactionsbancaire;
	}

	public String getCodeTransactionRecherche() {
		return codeTransactionRecherche;
	}

	public void setCodeTransactionRecherche(String codeTransactionRecherche) {
		this.codeTransactionRecherche = codeTransactionRecherche;
	}

	public String getAction() {
		return action;
	}
}
