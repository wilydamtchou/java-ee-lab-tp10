package entities;

import java.io.Serializable;
import jakarta.persistence.*;
import java.util.List;


/**
 * The persistent class for the comptebancaire database table.
 * 
 */
@Entity
@Table(name="comptebancaire")
@NamedQueries({ @NamedQuery(name="Comptebancaire.findAll", query="SELECT c FROM Comptebancaire c"),
	@NamedQuery(name = "Comptebancaire.findByNumero", query = "SELECT c FROM Comptebancaire c WHERE c.numero = :numero") })
public class Comptebancaire implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	@Column(name="idcomptebancaire", unique=true, nullable=false)
	private Long idcomptebancaire;
	
	@Column(name = "numero", length = 254)
	private String numero;

	@Column(name="solde")
	private Double solde;

	//bi-directional many-to-one association to Client
	@ManyToOne
	@JoinColumn(name="idclient")
	private Client client;

	//bi-directional many-to-one association to Statutcomptebancaire
	@ManyToOne
	@JoinColumn(name="idstatutcomptebancaire")
	private Statutcomptebancaire statutcomptebancaire;

	//bi-directional many-to-one association to Typecomptebancaire
	@ManyToOne
	@JoinColumn(name="idtypecomptebancaire")
	private Typecomptebancaire typecomptebancaire;

	//bi-directional many-to-one association to Transactionsbancaire
	@OneToMany(mappedBy="comptebancaire1")
	private List<Transactionsbancaire> transactionsbancaires1;

	//bi-directional many-to-one association to Transactionsbancaire
	@OneToMany(mappedBy="comptebancaire2")
	private List<Transactionsbancaire> transactionsbancaires2;

	public Comptebancaire() {
	}

	public Long getIdcomptebancaire() {
		return this.idcomptebancaire;
	}

	public void setIdcomptebancaire(Long idcomptebancaire) {
		this.idcomptebancaire = idcomptebancaire;
	}

	public String getNumero() {
		return numero;
	}

	public void setNumero(String numero) {
		this.numero = numero;
	}

	public Double getSolde() {
		return this.solde;
	}

	public void setSolde(Double solde) {
		this.solde = solde;
	}

	public Client getClient() {
		return this.client;
	}

	public void setClient(Client client) {
		this.client = client;
	}

	public Statutcomptebancaire getStatutcomptebancaire() {
		return this.statutcomptebancaire;
	}

	public void setStatutcomptebancaire(Statutcomptebancaire statutcomptebancaire) {
		this.statutcomptebancaire = statutcomptebancaire;
	}

	public Typecomptebancaire getTypecomptebancaire() {
		return this.typecomptebancaire;
	}

	public void setTypecomptebancaire(Typecomptebancaire typecomptebancaire) {
		this.typecomptebancaire = typecomptebancaire;
	}

	public List<Transactionsbancaire> getTransactionsbancaires1() {
		return this.transactionsbancaires1;
	}

	public void setTransactionsbancaires1(List<Transactionsbancaire> transactionsbancaires1) {
		this.transactionsbancaires1 = transactionsbancaires1;
	}

	public Transactionsbancaire addTransactionsbancaires1(Transactionsbancaire transactionsbancaires1) {
		getTransactionsbancaires1().add(transactionsbancaires1);
		transactionsbancaires1.setComptebancaire1(this);

		return transactionsbancaires1;
	}

	public Transactionsbancaire removeTransactionsbancaires1(Transactionsbancaire transactionsbancaires1) {
		getTransactionsbancaires1().remove(transactionsbancaires1);
		transactionsbancaires1.setComptebancaire1(null);

		return transactionsbancaires1;
	}

	public List<Transactionsbancaire> getTransactionsbancaires2() {
		return this.transactionsbancaires2;
	}

	public void setTransactionsbancaires2(List<Transactionsbancaire> transactionsbancaires2) {
		this.transactionsbancaires2 = transactionsbancaires2;
	}

	public Transactionsbancaire addTransactionsbancaires2(Transactionsbancaire transactionsbancaires2) {
		getTransactionsbancaires2().add(transactionsbancaires2);
		transactionsbancaires2.setComptebancaire2(this);

		return transactionsbancaires2;
	}

	public Transactionsbancaire removeTransactionsbancaires2(Transactionsbancaire transactionsbancaires2) {
		getTransactionsbancaires2().remove(transactionsbancaires2);
		transactionsbancaires2.setComptebancaire2(null);

		return transactionsbancaires2;
	}

}