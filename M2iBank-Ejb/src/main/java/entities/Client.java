package entities;

import java.io.Serializable;
import jakarta.persistence.*;
import java.util.Date;
import java.util.List;

/**
 * The persistent class for the client database table.
 * 
 */
@Entity
@Table(name = "client")
@NamedQuery(name = "Client.findAll", query = "SELECT c FROM Client c")
public class Client implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "idclient", unique = true, nullable = false)
	private Long idclient;

	@Column(name = "adresse", length = 254)
	private String adresse;

	@Column(name = "contact", length = 254)
	private String contact;

	@Column(name = "datenaissance")
	@Temporal(TemporalType.DATE)
	private Date datenaissance;

	@Column(name = "email", length = 254)
	private String email;

	@Column(name = "nom", length = 254)
	private String nom;

	@Column(name = "photo", length = 2147483647)
	private String photo;

	@Column(name = "prenom", length = 254)
	private String prenom;

	@Column(name = "sexe", length = 254)
	private String sexe;

	// bi-directional many-to-one association to Typeclient
	@ManyToOne
	@JoinColumn(name = "idtypeclient")
	private Typeclient typeclient;

	// bi-directional many-to-one association to Comptebancaire
	@OneToMany(mappedBy = "client")
	private List<Comptebancaire> comptebancaires;

	// bi-directional many-to-one association to Utilisateur
	@OneToMany(mappedBy = "client")
	private List<Utilisateur> utilisateurs;

	public Client() {
	}

	public Long getIdclient() {
		return this.idclient;
	}

	public void setIdclient(Long idclient) {
		this.idclient = idclient;
	}

	public String getAdresse() {
		return this.adresse;
	}

	public void setAdresse(String adresse) {
		this.adresse = adresse;
	}

	public String getContact() {
		return this.contact;
	}

	public void setContact(String contact) {
		this.contact = contact;
	}

	public Date getDatenaissance() {
		return this.datenaissance;
	}

	public void setDatenaissance(Date datenaissance) {
		this.datenaissance = datenaissance;
	}

	public String getEmail() {
		return this.email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getNomPrenom() {
		return (this.prenom + " " + this.nom).trim();
	}

	public String getNom() {
		return this.nom;
	}

	public void setNom(String nom) {
		this.nom = nom;
	}

	public String getPhoto() {
		return this.photo;
	}

	public void setPhoto(String photo) {
		this.photo = photo;
	}

	public String getPrenom() {
		return this.prenom;
	}

	public void setPrenom(String prenom) {
		this.prenom = prenom;
	}

	public Typeclient getTypeclient() {
		return this.typeclient;
	}

	public void setTypeclient(Typeclient typeclient) {
		this.typeclient = typeclient;
	}

	public String getSexe() {
		return sexe;
	}

	public void setSexe(String sexe) {
		this.sexe = sexe;
	}

	public List<Comptebancaire> getComptebancaires() {
		return this.comptebancaires;
	}

	public void setComptebancaires(List<Comptebancaire> comptebancaires) {
		this.comptebancaires = comptebancaires;
	}

	public Comptebancaire addComptebancaire(Comptebancaire comptebancaire) {
		getComptebancaires().add(comptebancaire);
		comptebancaire.setClient(this);

		return comptebancaire;
	}

	public Comptebancaire removeComptebancaire(Comptebancaire comptebancaire) {
		getComptebancaires().remove(comptebancaire);
		comptebancaire.setClient(null);

		return comptebancaire;
	}

	public List<Utilisateur> getUtilisateurs() {
		return this.utilisateurs;
	}

	public void setUtilisateurs(List<Utilisateur> utilisateurs) {
		this.utilisateurs = utilisateurs;
	}

	public Utilisateur addUtilisateur(Utilisateur utilisateur) {
		getUtilisateurs().add(utilisateur);
		utilisateur.setClient(this);

		return utilisateur;
	}

	public Utilisateur removeUtilisateur(Utilisateur utilisateur) {
		getUtilisateurs().remove(utilisateur);
		utilisateur.setClient(null);

		return utilisateur;
	}

}