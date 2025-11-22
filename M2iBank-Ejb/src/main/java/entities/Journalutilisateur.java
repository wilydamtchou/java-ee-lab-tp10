package entities;

import java.io.Serializable;
import jakarta.persistence.*;
import java.sql.Timestamp;


/**
 * The persistent class for the journalutilisateur database table.
 * 
 */
@Entity
@Table(name="journalutilisateur")
@NamedQuery(name="Journalutilisateur.findAll", query="SELECT j FROM Journalutilisateur j")
public class Journalutilisateur implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	@Column(name="idjournalutilisateur", unique=true, nullable=false)
	private Long idjournalutilisateur;

	@Column(name="action", length=254)
	private String action;

	@Column(name="dateheure")
	private Timestamp dateheure;

	//bi-directional many-to-one association to Utilisateur
	@ManyToOne
	@JoinColumn(name="idutilisateur")
	private Utilisateur utilisateur;

	public Journalutilisateur() {
	}
	
	public Journalutilisateur(String action, Timestamp dateheure, Utilisateur utilisateur) {
		super();
		this.action = action;
		this.dateheure = dateheure;
		this.utilisateur = utilisateur;
	}

	public Long getIdjournalutilisateur() {
		return this.idjournalutilisateur;
	}

	public void setIdjournalutilisateur(Long idjournalutilisateur) {
		this.idjournalutilisateur = idjournalutilisateur;
	}

	public String getAction() {
		return this.action;
	}

	public void setAction(String action) {
		this.action = action;
	}

	public Timestamp getDateheure() {
		return this.dateheure;
	}

	public void setDateheure(Timestamp dateheure) {
		this.dateheure = dateheure;
	}

	public Utilisateur getUtilisateur() {
		return this.utilisateur;
	}

	public void setUtilisateur(Utilisateur utilisateur) {
		this.utilisateur = utilisateur;
	}

}