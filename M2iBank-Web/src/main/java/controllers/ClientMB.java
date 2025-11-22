package controllers;

import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.ExternalContext;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import sessions.ClientFacadeLocal;
import sessions.JournalutilisateurFacadeLocal;
import sessions.TypeclientFacadeLocal;
import utils.Routine;
import jakarta.servlet.http.Part;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;

import entities.Client;
import entities.Journalutilisateur;
import entities.Typeclient;
import entities.Utilisateur;

@Named("clientMB")
@SessionScoped
public class ClientMB implements Serializable {
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private ExternalContext extCtx;
	@EJB
	private ClientFacadeLocal clientFacade;
	@EJB
	private JournalutilisateurFacadeLocal journalutilisateurFacade;
	@EJB
	private TypeclientFacadeLocal typeclientFacade;
	private Utilisateur user = new Utilisateur();
	private List<Client> listClient = new ArrayList<Client>();
	private Client client = new Client();
	private List<Typeclient> listTypeclient = new ArrayList<Typeclient>();
	private Integer selectedTypeclient;
	private String action = "add";
	private Part uploadedFile;

	@PostConstruct
	public void init() {
		try {
			extCtx = FacesContext.getCurrentInstance().getExternalContext();
			user = (Utilisateur) extCtx.getSessionMap().get("user");
			loadListClient();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public void loadListClient() {
		try {
			listClient = clientFacade.findAll();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public String listClient() {
		try {
			extCtx.getFlash().setKeepMessages(true);
			loadListClient();
			return "listClient.xhtml?faces-redirect=true";
		} catch (Exception e) {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_FATAL, "Erreur : ", e.getMessage()));
			return "listClient.xhtml?faces-redirect=true";
		}
	}

	public String addClient() {
		try {
			extCtx.getFlash().setKeepMessages(true);
			action = "add";
			selectedTypeclient = null;
			listTypeclient = typeclientFacade.findAll();
			this.client = new Client();
			return "addEditClient.xhtml?faces-redirect=true";
		} catch (Exception e) {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_FATAL, "Erreur : ", e.getMessage()));
			return "addEditClient.xhtml?faces-redirect=true";
		}
	}

	public String editClient(Client client) {
		try {
			extCtx.getFlash().setKeepMessages(true);
			action = "modify";
			this.client = clientFacade.find(client.getIdclient());
			selectedTypeclient = client.getTypeclient().getIdtypeclient();
			listTypeclient = typeclientFacade.findAll();
			return "addEditClient.xhtml?faces-redirect=true";
		} catch (Exception e) {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_FATAL, "Erreur : ", e.getMessage()));
			return "addEditClient.xhtml?faces-redirect=true";
		}
	}

	public String delete(Client client) {
		try {
			extCtx.getFlash().setKeepMessages(true);
			if (!client.getComptebancaires().isEmpty()) {
				FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
						"Echec : ", "Impossible de Supprimer un client ayant un compte bancaire."));
			} else if (!client.getUtilisateurs().isEmpty()) {
				FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
						"Echec : ", "Impossible de Supprimer un client ayant un compte utilisateur."));
			} else {
				clientFacade.remove(client);
				journalutilisateurFacade.create(
						new Journalutilisateur("Supprimer un client", Timestamp.valueOf(LocalDateTime.now()), user));
				loadListClient();
				FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO,
						"Succès ! ", "Suppression effectuée avec succès."));
			}
			return "listClient.xhtml?faces-redirect=true";
		} catch (Exception e) {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_FATAL, "Erreur : ", e.getMessage()));
			return "listClient.xhtml?faces-redirect=true";
		}
	}

	public String save() {
		try {
			extCtx.getFlash().setKeepMessages(true);
			if (client.getDatenaissance().before(new Date())) {
				if (Period.between(LocalDate.ofInstant(client.getDatenaissance().toInstant(), ZoneId.systemDefault()),
						LocalDate.now()).getYears() >= 18) {
					client.setTypeclient(typeclientFacade.find(selectedTypeclient));
					setPhotoClient();
					switch (action) {
					case "add":
						clientFacade.create(client);
						journalutilisateurFacade.create(new Journalutilisateur("Créer un client",
								Timestamp.valueOf(LocalDateTime.now()), user));
						FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO,
								"Succès ! ", "Création effectuée avec succès."));
						break;
					case "modify":
						clientFacade.edit(client);
						journalutilisateurFacade.create(new Journalutilisateur("Modifier un client",
								Timestamp.valueOf(LocalDateTime.now()), user));
						FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO,
								"Succès ! ", "Modification effectuée avec succès."));
						break;
					default:
						FacesContext.getCurrentInstance().addMessage(null,
								new FacesMessage(FacesMessage.SEVERITY_ERROR, "Echec : ", "Opération inconnue."));
					}
					loadListClient();
				} else {
					FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
							"Echec : ", "Un client de M2iBank doit avoir minimum 18 ans."));
				}
			} else {
				FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
						"Echec : ", "Un client de M2iBank doit avoir minimum 18 ans."));
			}
			return "listClient.xhtml?faces-redirect=true";
		} catch (Exception e) {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_FATAL, "Erreur : ", e.getMessage()));
			return "listClient.xhtml?faces-redirect=true";
		}
	}

	public void setPhotoClient() {
		if (uploadedFile != null) {
			try (InputStream input = uploadedFile.getInputStream()) {
				String filePath = (FacesContext.getCurrentInstance().getExternalContext().getRealPath("fichiers")
						+ File.separator + uploadedFile.getSubmittedFileName());
				Path targetPath = Paths.get(filePath);
				Files.copy(input, targetPath);
				client.setPhoto(new Routine().imageToWebBase64(new File(filePath)));
				Files.delete(targetPath);
			} catch (Exception e) {
				e.printStackTrace();
			}
		} else {
			if (client.getSexe() != null) {
				if (client.getSexe().equalsIgnoreCase("Masculin")) {
					client.setPhoto(new Routine().imageToWebBase64(
							new File(FacesContext.getCurrentInstance().getExternalContext().getRealPath("fichiers")
									+ File.separator + "boy_user_profile.jpg")));
				} else {
					client.setPhoto(new Routine().imageToWebBase64(
							new File(FacesContext.getCurrentInstance().getExternalContext().getRealPath("fichiers")
									+ File.separator + "girl_user_profile.jpg")));
				}
			}
		}
	}

	public String importationClientExcel() {
		return "importClientsExcel.xhtml?faces-redirect=true";
	}

	public String importerClientsExcel() {
		extCtx.getFlash().setKeepMessages(true);
		if (uploadedFile != null) {
			try (InputStream input = uploadedFile.getInputStream()) {
				String filePath = (FacesContext.getCurrentInstance().getExternalContext().getRealPath("fichiers")
						+ File.separator + uploadedFile.getSubmittedFileName());
				Path targetPath = Paths.get(filePath);
				Files.copy(input, targetPath);
				try (FileInputStream fis = new FileInputStream(filePath);
						Workbook workbook = WorkbookFactory.create(fis)) {
					Sheet sheet = workbook.getSheetAt(0);
					for (Row row : sheet) {
						if (row.getRowNum() == 0)
							continue;
						try {
							Client newClient = new Client();
							newClient.setTypeclient(typeclientFacade.findAll().stream().filter(
									n -> n.getNom().equalsIgnoreCase(row.getCell(0).getStringCellValue().trim()))
									.findFirst().orElse(null));
							newClient.setNom(row.getCell(1).getStringCellValue().trim());
							newClient.setPrenom(row.getCell(2).getStringCellValue().trim());
							newClient.setDatenaissance(getDateValue(row.getCell(3)));
							newClient.setSexe(row.getCell(4).getStringCellValue().trim());
							newClient.setContact(row.getCell(5).getStringCellValue().trim());
							newClient.setEmail(row.getCell(6).getStringCellValue().trim());
							newClient.setAdresse(row.getCell(7).getStringCellValue().trim());
							if (newClient.getSexe() != null) {
								if (newClient.getSexe().equalsIgnoreCase("Masculin")) {
									newClient.setPhoto(new Routine().imageToWebBase64(
											new File(FacesContext.getCurrentInstance().getExternalContext().getRealPath(
													"fichiers") + File.separator + "boy_user_profile.jpg")));
								} else {
									newClient.setPhoto(new Routine().imageToWebBase64(
											new File(FacesContext.getCurrentInstance().getExternalContext().getRealPath(
													"fichiers") + File.separator + "girl_user_profile.jpg")));
								}
							}
							clientFacade.create(newClient);
						} catch (Exception e) {
							e.printStackTrace();
						}
					}
				} catch (Exception e) {
					e.printStackTrace();
					FacesContext.getCurrentInstance().addMessage(null,
							new FacesMessage(FacesMessage.SEVERITY_FATAL, "Erreur : ", e.getMessage()));
					return "listClient.xhtml?faces-redirect=true";
				}
				Files.delete(targetPath);
				journalutilisateurFacade.create(new Journalutilisateur("Importer un fichier Excel de clients",
						Timestamp.valueOf(LocalDateTime.now()), user));
				loadListClient();
				FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO,
						"Succès ! ", "Importation effectuée avec succès."));
				return "listClient.xhtml?faces-redirect=true";
			} catch (Exception e) {
				e.printStackTrace();
				FacesContext.getCurrentInstance().addMessage(null,
						new FacesMessage(FacesMessage.SEVERITY_FATAL, "Erreur : ", e.getMessage()));
				return "listClient.xhtml?faces-redirect=true";
			}
		} else {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Echec : ", "Aucun fichier téléchargé."));
			return "listClient.xhtml?faces-redirect=true";
		}
	}

	private Date getDateValue(Cell cell) {
		try {
			if (cell.getCellType() == CellType.NUMERIC) {
				return new Date((long) cell.getNumericCellValue());
			} else if (cell.getCellType() == CellType.STRING) {
				return new SimpleDateFormat("dd/MM/yyyy").parse(cell.getStringCellValue().trim());
			} else {
				return null;
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return null;
	}

	public Client getClient() {
		return client;
	}

	public void setClient(Client client) {
		this.client = client;
	}

	public Integer getSelectedTypeclient() {
		return selectedTypeclient;
	}

	public void setSelectedTypeclient(Integer selectedTypeclient) {
		this.selectedTypeclient = selectedTypeclient;
	}

	public List<Client> getListClient() {
		return listClient;
	}

	public List<Typeclient> getListTypeclient() {
		return listTypeclient;
	}

	public String getAction() {
		return action;
	}

	public Part getUploadedFile() {
		return uploadedFile;
	}

	public void setUploadedFile(Part uploadedFile) {
		this.uploadedFile = uploadedFile;
	}
}
