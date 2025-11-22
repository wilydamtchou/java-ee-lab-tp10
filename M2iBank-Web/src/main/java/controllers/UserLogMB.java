package controllers;

import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.ExternalContext;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import sessions.JournalutilisateurFacadeLocal;

import java.io.Serializable;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import entities.Journalutilisateur;
import entities.Utilisateur;

@Named("userLogMB")
@ViewScoped
public class UserLogMB implements Serializable {
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private ExternalContext extCtx;
	@EJB
	private JournalutilisateurFacadeLocal journalutilisateurFacade;
	private Utilisateur user = new Utilisateur();
	private List<Journalutilisateur> userLogList = new ArrayList<Journalutilisateur>();
	
	@PostConstruct
	public void init() {
		try {
			extCtx = FacesContext.getCurrentInstance().getExternalContext();
			user = (Utilisateur) extCtx.getSessionMap().get("user");
			loadUserLog();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public void loadUserLog() {
		try {
			userLogList = journalutilisateurFacade.findAll();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public String userLog() {
		try {
			extCtx.getFlash().setKeepMessages(true);
			return "userLog.xhtml?faces-redirect=true";
		} catch (Exception e) {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_FATAL, "Erreur : ", e.getMessage()));
			return "userLog.xhtml?faces-redirect=true";
		}
	}

	public String delete(Journalutilisateur journalutilisateur) {
		try {
			extCtx.getFlash().setKeepMessages(true);
			journalutilisateurFacade.remove(journalutilisateur);
			journalutilisateurFacade.create(new Journalutilisateur("Supprimer une action du journal utilisateur",
					Timestamp.valueOf(LocalDateTime.now()), user));
			loadUserLog();
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_INFO, "Succès ! ", "Suppression effectuée avec succès."));
			return "userLog.xhtml?faces-redirect=true";
		} catch (Exception e) {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_FATAL, "Erreur : ", e.getMessage()));
			return "userLog.xhtml?faces-redirect=true";
		}
	}

	public String deleteAll() {
		try {
			extCtx.getFlash().setKeepMessages(true);
			for (Journalutilisateur ju : userLogList) {
				journalutilisateurFacade.remove(ju);
			}
			journalutilisateurFacade
					.create(new Journalutilisateur("Purger journal utilisateur", Timestamp.valueOf(LocalDateTime.now()), user));
			loadUserLog();
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_INFO, "Succès ! ", "Purge effectuée avec succès."));
			return "userLog.xhtml?faces-redirect=true";
		} catch (Exception e) {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_FATAL, "Erreur : ", e.getMessage()));
			return "userLog.xhtml?faces-redirect=true";
		}
	}

	public String genererRapportExcel() {
		try (Workbook workbook = new XSSFWorkbook()) {
			Sheet sheet = workbook.createSheet("Journal");
			Row header = sheet.createRow(0);
			String[] titres = { "Utilisateur", "Action", "Date & Heure" };
			for (int i = 0; i < titres.length; i++) {
				Cell cell = header.createCell(i);
				cell.setCellValue(titres[i]);
			}

			int rowNum = 1;
			for (Journalutilisateur ju : userLogList) {
				Row row = sheet.createRow(rowNum++);
				row.createCell(0).setCellValue(ju.getUtilisateur().getLogin());
				row.createCell(1).setCellValue(ju.getAction());
				row.createCell(2).setCellValue(ju.getDateheure());
			}

			// Write the workbook in file system
			HttpServletResponse httpServletResponse = (HttpServletResponse) FacesContext.getCurrentInstance()
					.getExternalContext().getResponse();
			httpServletResponse.addHeader("Content-disposition", "attachment; filename=userLogList.xlsx");
			ServletOutputStream servletOutputStream = httpServletResponse.getOutputStream();
			workbook.write(servletOutputStream);
			servletOutputStream.close();
			FacesContext.getCurrentInstance().responseComplete();
		} catch (Exception e) {
			e.printStackTrace();
		}
		return FacesContext.getCurrentInstance().getExternalContext().getRequestServletPath() + "?faces-redirect=true";
	}

	public List<Journalutilisateur> getUserLogList() {
		return userLogList;
	}
}
