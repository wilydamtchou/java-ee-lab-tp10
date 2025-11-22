package entities;

import java.io.Serializable;
import jakarta.persistence.*;
import java.util.List;


/**
 * The persistent class for the statutcomptebancaire database table.
 * 
 */
@Entity
@Table(name="statutcomptebancaire")
@NamedQuery(name="Statutcomptebancaire.findAll", query="SELECT s FROM Statutcomptebancaire s")
public class Statutcomptebancaire implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	@Column(name="idstatutcomptebancaire", unique=true, nullable=false)
	private Integer idstatutcomptebancaire;

	@Column(name="nom", length=254)
	private String nom;

	//bi-directional many-to-one association to Comptebancaire
	@OneToMany(mappedBy="statutcomptebancaire")
	private List<Comptebancaire> comptebancaires;

	public Statutcomptebancaire() {
	}

	public Integer getIdstatutcomptebancaire() {
		return this.idstatutcomptebancaire;
	}

	public void setIdstatutcomptebancaire(Integer idstatutcomptebancaire) {
		this.idstatutcomptebancaire = idstatutcomptebancaire;
	}

	public String getNom() {
		return this.nom;
	}

	public void setNom(String nom) {
		this.nom = nom;
	}

	public List<Comptebancaire> getComptebancaires() {
		return this.comptebancaires;
	}

	public void setComptebancaires(List<Comptebancaire> comptebancaires) {
		this.comptebancaires = comptebancaires;
	}

	public Comptebancaire addComptebancaire(Comptebancaire comptebancaire) {
		getComptebancaires().add(comptebancaire);
		comptebancaire.setStatutcomptebancaire(this);

		return comptebancaire;
	}

	public Comptebancaire removeComptebancaire(Comptebancaire comptebancaire) {
		getComptebancaires().remove(comptebancaire);
		comptebancaire.setStatutcomptebancaire(null);

		return comptebancaire;
	}

}