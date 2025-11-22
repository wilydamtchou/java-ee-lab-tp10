package entities;

import java.io.Serializable;
import jakarta.persistence.*;
import java.util.List;


/**
 * The persistent class for the typeclient database table.
 * 
 */
@Entity
@Table(name="typeclient")
@NamedQuery(name="Typeclient.findAll", query="SELECT t FROM Typeclient t")
public class Typeclient implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	@Column(name="idtypeclient", unique=true, nullable=false)
	private Integer idtypeclient;

	@Column(name="decouvert")
	private Boolean decouvert;

	@Column(name="maxdecouvert")
	private Double maxdecouvert;

	@Column(name="nom", length=254)
	private String nom;

	//bi-directional many-to-one association to Client
	@OneToMany(mappedBy="typeclient")
	private List<Client> clients;

	public Typeclient() {
	}

	public Integer getIdtypeclient() {
		return this.idtypeclient;
	}

	public void setIdtypeclient(Integer idtypeclient) {
		this.idtypeclient = idtypeclient;
	}

	public Boolean getDecouvert() {
		return this.decouvert;
	}

	public void setDecouvert(Boolean decouvert) {
		this.decouvert = decouvert;
	}

	public Double getMaxdecouvert() {
		return this.maxdecouvert;
	}

	public void setMaxdecouvert(Double maxdecouvert) {
		this.maxdecouvert = maxdecouvert;
	}

	public String getNom() {
		return this.nom;
	}

	public void setNom(String nom) {
		this.nom = nom;
	}

	public List<Client> getClients() {
		return this.clients;
	}

	public void setClients(List<Client> clients) {
		this.clients = clients;
	}

	public Client addClient(Client client) {
		getClients().add(client);
		client.setTypeclient(this);

		return client;
	}

	public Client removeClient(Client client) {
		getClients().remove(client);
		client.setTypeclient(null);

		return client;
	}

}