package entities;

import java.io.Serializable;
import jakarta.persistence.*;
import java.util.List;


/**
 * The persistent class for the typetransactionsbancaire database table.
 * 
 */
@Entity
@Table(name="typetransactionsbancaire")
@NamedQuery(name="Typetransactionsbancaire.findAll", query="SELECT t FROM Typetransactionsbancaire t")
public class Typetransactionsbancaire implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	@Column(name="idtypetransactionsbancaire", unique=true, nullable=false)
	private Integer idtypetransactionsbancaire;

	@Column(name="nom", length=254)
	private String nom;

	@Column(name="tauxcharge")
	private Float tauxcharge;

	//bi-directional many-to-one association to Transactionsbancaire
	@OneToMany(mappedBy="typetransactionsbancaire")
	private List<Transactionsbancaire> transactionsbancaires;

	public Typetransactionsbancaire() {
	}

	public Integer getIdtypetransactionsbancaire() {
		return this.idtypetransactionsbancaire;
	}

	public void setIdtypetransactionsbancaire(Integer idtypetransactionsbancaire) {
		this.idtypetransactionsbancaire = idtypetransactionsbancaire;
	}

	public String getNom() {
		return this.nom;
	}

	public void setNom(String nom) {
		this.nom = nom;
	}

	public Float getTauxcharge() {
		return this.tauxcharge;
	}

	public void setTauxcharge(Float tauxcharge) {
		this.tauxcharge = tauxcharge;
	}

	public List<Transactionsbancaire> getTransactionsbancaires() {
		return this.transactionsbancaires;
	}

	public void setTransactionsbancaires(List<Transactionsbancaire> transactionsbancaires) {
		this.transactionsbancaires = transactionsbancaires;
	}

	public Transactionsbancaire addTransactionsbancaire(Transactionsbancaire transactionsbancaire) {
		getTransactionsbancaires().add(transactionsbancaire);
		transactionsbancaire.setTypetransactionsbancaire(this);

		return transactionsbancaire;
	}

	public Transactionsbancaire removeTransactionsbancaire(Transactionsbancaire transactionsbancaire) {
		getTransactionsbancaires().remove(transactionsbancaire);
		transactionsbancaire.setTypetransactionsbancaire(null);

		return transactionsbancaire;
	}

}