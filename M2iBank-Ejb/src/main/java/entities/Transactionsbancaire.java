package entities;

import java.io.Serializable;
import jakarta.persistence.*;
import java.sql.Timestamp;


/**
 * The persistent class for the transactionsbancaire database table.
 * 
 */
@Entity
@Table(name="transactionsbancaire")
@NamedQueries({ @NamedQuery(name="Transactionsbancaire.findAll", query="SELECT t FROM Transactionsbancaire t"),
	@NamedQuery(name = "Transactionsbancaire.findByCode", query = "SELECT t FROM Transactionsbancaire t WHERE t.code = :code") })
public class Transactionsbancaire implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	@Column(name="idtransactionsbancaire", unique=true, nullable=false)
	private Long idtransactionsbancaire;

	@Column(name="dateheure")
	private Timestamp dateheure;

	@Column(name="montant")
	private Double montant;
	
	@Column(name="charge")
	private Double charge;
	
	@Column(name = "code", length = 254)
	private String code;

	//bi-directional many-to-one association to Comptebancaire
	@ManyToOne
	@JoinColumn(name="idcomptebancaire")
	private Comptebancaire comptebancaire1;

	//bi-directional many-to-one association to Comptebancaire
	@ManyToOne
	@JoinColumn(name="com_idcomptebancaire")
	private Comptebancaire comptebancaire2;

	//bi-directional many-to-one association to Typetransactionsbancaire
	@ManyToOne
	@JoinColumn(name="idtypetransactionsbancaire")
	private Typetransactionsbancaire typetransactionsbancaire;

	//bi-directional many-to-one association to Utilisateur
	@ManyToOne
	@JoinColumn(name="idutilisateur")
	private Utilisateur utilisateur;
	
	@Transient
	private Double montantTotal;

	public Transactionsbancaire() {
	}

	public Long getIdtransactionsbancaire() {
		return this.idtransactionsbancaire;
	}

	public void setIdtransactionsbancaire(Long idtransactionsbancaire) {
		this.idtransactionsbancaire = idtransactionsbancaire;
	}

	public Timestamp getDateheure() {
		return this.dateheure;
	}

	public void setDateheure(Timestamp dateheure) {
		this.dateheure = dateheure;
	}

	public Double getMontant() {
		return this.montant;
	}

	public void setMontant(Double montant) {
		this.montant = montant;
	}

	public Double getMontantTotal() {
		return montantTotal;
	}

	public void setMontantTotal(Double montantTotal) {
		this.montantTotal = montantTotal;
	}

	public Double getCharge() {
		return charge;
	}

	public void setCharge(Double charge) {
		this.charge = charge;
	}

	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
	}

	public Comptebancaire getComptebancaire1() {
		return this.comptebancaire1;
	}

	public void setComptebancaire1(Comptebancaire comptebancaire1) {
		this.comptebancaire1 = comptebancaire1;
	}

	public Comptebancaire getComptebancaire2() {
		return this.comptebancaire2;
	}

	public void setComptebancaire2(Comptebancaire comptebancaire2) {
		this.comptebancaire2 = comptebancaire2;
	}

	public Typetransactionsbancaire getTypetransactionsbancaire() {
		return this.typetransactionsbancaire;
	}

	public void setTypetransactionsbancaire(Typetransactionsbancaire typetransactionsbancaire) {
		this.typetransactionsbancaire = typetransactionsbancaire;
	}

	public Utilisateur getUtilisateur() {
		return this.utilisateur;
	}

	public void setUtilisateur(Utilisateur utilisateur) {
		this.utilisateur = utilisateur;
	}

}