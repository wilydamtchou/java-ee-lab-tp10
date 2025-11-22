package entities;

import java.io.Serializable;
import jakarta.persistence.*;
import java.util.List;


/**
 * The persistent class for the typecomptebancaire database table.
 * 
 */
@Entity
@Table(name="typecomptebancaire")
@NamedQuery(name="Typecomptebancaire.findAll", query="SELECT t FROM Typecomptebancaire t")
public class Typecomptebancaire implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	@Column(name="idtypecomptebancaire", unique=true, nullable=false)
	private Integer idtypecomptebancaire;

	@Column(name="nom", length=254)
	private String nom;

	@Column(name="tauxinteret")
	private Float tauxinteret;

	//bi-directional many-to-one association to Comptebancaire
	@OneToMany(mappedBy="typecomptebancaire")
	private List<Comptebancaire> comptebancaires;

	public Typecomptebancaire() {
	}

	public Integer getIdtypecomptebancaire() {
		return this.idtypecomptebancaire;
	}

	public void setIdtypecomptebancaire(Integer idtypecomptebancaire) {
		this.idtypecomptebancaire = idtypecomptebancaire;
	}

	public String getNom() {
		return this.nom;
	}

	public void setNom(String nom) {
		this.nom = nom;
	}

	public Float getTauxinteret() {
		return this.tauxinteret;
	}

	public void setTauxinteret(Float tauxinteret) {
		this.tauxinteret = tauxinteret;
	}

	public List<Comptebancaire> getComptebancaires() {
		return this.comptebancaires;
	}

	public void setComptebancaires(List<Comptebancaire> comptebancaires) {
		this.comptebancaires = comptebancaires;
	}

	public Comptebancaire addComptebancaire(Comptebancaire comptebancaire) {
		getComptebancaires().add(comptebancaire);
		comptebancaire.setTypecomptebancaire(this);

		return comptebancaire;
	}

	public Comptebancaire removeComptebancaire(Comptebancaire comptebancaire) {
		getComptebancaires().remove(comptebancaire);
		comptebancaire.setTypecomptebancaire(null);

		return comptebancaire;
	}

}