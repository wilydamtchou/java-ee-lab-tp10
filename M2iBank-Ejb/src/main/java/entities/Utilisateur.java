package entities;

import java.io.Serializable;

import jakarta.json.bind.annotation.JsonbTransient;
import jakarta.persistence.*;
import java.util.List;

/**
 * The persistent class for the utilisateur database table.
 * 
 */
@Entity
@Table(name = "utilisateur")
@NamedQueries({ @NamedQuery(name = "Utilisateur.findAll", query = "SELECT u FROM Utilisateur u"),
		@NamedQuery(name = "Utilisateur.findByLoginMdp", query = "SELECT u FROM Utilisateur u WHERE u.login = :login AND u.mdp = :mdp"),
		@NamedQuery(name = "Utilisateur.findByLogin", query = "SELECT u FROM Utilisateur u WHERE u.login = :login") })
public class Utilisateur implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "idutilisateur", unique = true, nullable = false)
	private Long idutilisateur;

	@Column(name = "login", length = 254)
	private String login;

	@Column(name = "mdp", length = 254)
	private String mdp;

	// bi-directional many-to-one association to Journalutilisateur
	@OneToMany(mappedBy = "utilisateur")
	private List<Journalutilisateur> journalutilisateurs;

	// bi-directional many-to-one association to Transactionsbancaire
	@OneToMany(mappedBy = "utilisateur")
	private List<Transactionsbancaire> transactionsbancaires;

	// bi-directional many-to-one association to Client
	@ManyToOne
	@JoinColumn(name = "idclient")
	private Client client;

	// bi-directional many-to-one association to Role
	@ManyToOne
	@JoinColumn(name = "idroles")
	private Role role;

	
	public Utilisateur(Long idutilisateur) {
		super();
		this.idutilisateur = idutilisateur;
	}

	public Utilisateur() {
	}

	public Long getIdutilisateur() {
		return this.idutilisateur;
	}

	public void setIdutilisateur(Long idutilisateur) {
		this.idutilisateur = idutilisateur;
	}

	public String getLogin() {
		return this.login;
	}

	public void setLogin(String login) {
		this.login = login;
	}

	public String getMdp() {
		return this.mdp;
	}

	public void setMdp(String mdp) {
		this.mdp = mdp;
	}

	@JsonbTransient
	public List<Journalutilisateur> getJournalutilisateurs() {
		return this.journalutilisateurs;
	}

	public void setJournalutilisateurs(List<Journalutilisateur> journalutilisateurs) {
		this.journalutilisateurs = journalutilisateurs;
	}

	public Journalutilisateur addJournalutilisateur(Journalutilisateur journalutilisateur) {
		getJournalutilisateurs().add(journalutilisateur);
		journalutilisateur.setUtilisateur(this);

		return journalutilisateur;
	}

	public Journalutilisateur removeJournalutilisateur(Journalutilisateur journalutilisateur) {
		getJournalutilisateurs().remove(journalutilisateur);
		journalutilisateur.setUtilisateur(null);

		return journalutilisateur;
	}

	@JsonbTransient
	public List<Transactionsbancaire> getTransactionsbancaires() {
		return this.transactionsbancaires;
	}

	public void setTransactionsbancaires(List<Transactionsbancaire> transactionsbancaires) {
		this.transactionsbancaires = transactionsbancaires;
	}

	public Transactionsbancaire addTransactionsbancaire(Transactionsbancaire transactionsbancaire) {
		getTransactionsbancaires().add(transactionsbancaire);
		transactionsbancaire.setUtilisateur(this);

		return transactionsbancaire;
	}

	public Transactionsbancaire removeTransactionsbancaire(Transactionsbancaire transactionsbancaire) {
		getTransactionsbancaires().remove(transactionsbancaire);
		transactionsbancaire.setUtilisateur(null);

		return transactionsbancaire;
	}

	public Client getClient() {
		return this.client;
	}

	public void setClient(Client client) {
		this.client = client;
	}

	@JsonbTransient
	public Role getRole() {
		return this.role;
	}

	public void setRole(Role role) {
		this.role = role;
	}

}