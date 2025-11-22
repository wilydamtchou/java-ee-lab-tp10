package entities;

import java.io.Serializable;
import jakarta.persistence.*;
import java.util.List;


/**
 * The persistent class for the roles database table.
 * 
 */
@Entity
@Table(name="roles")
@NamedQuery(name="Role.findAll", query="SELECT r FROM Role r")
public class Role implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	@Column(name="idroles", unique=true, nullable=false)
	private Integer idroles;

	@Column(name="nom", length=254)
	private String nom;

	//bi-directional many-to-one association to Utilisateur
	@OneToMany(mappedBy="role")
	private List<Utilisateur> utilisateurs;

	public Role(Integer idroles) {
		super();
		this.idroles = idroles;
	}
	
	public Role() {
	}

	public Integer getIdroles() {
		return this.idroles;
	}

	public void setIdroles(Integer idroles) {
		this.idroles = idroles;
	}

	public String getNom() {
		return this.nom;
	}

	public void setNom(String nom) {
		this.nom = nom;
	}

	public List<Utilisateur> getUtilisateurs() {
		return this.utilisateurs;
	}

	public void setUtilisateurs(List<Utilisateur> utilisateurs) {
		this.utilisateurs = utilisateurs;
	}

	public Utilisateur addUtilisateur(Utilisateur utilisateur) {
		getUtilisateurs().add(utilisateur);
		utilisateur.setRole(this);

		return utilisateur;
	}

	public Utilisateur removeUtilisateur(Utilisateur utilisateur) {
		getUtilisateurs().remove(utilisateur);
		utilisateur.setRole(null);

		return utilisateur;
	}

}