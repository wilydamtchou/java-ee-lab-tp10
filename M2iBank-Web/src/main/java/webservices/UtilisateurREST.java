package webservices;

import java.util.List;

import entities.Role;
import entities.Utilisateur;
import jakarta.annotation.Resource;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.UserTransaction;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import utils.AbstractFacade;
import utils.Routine;

@Path("/users")
public class UtilisateurREST extends AbstractFacade<Utilisateur> {
	@PersistenceContext(unitName = "M2iBank-PU")
	private EntityManager em;
	@Resource
	private UserTransaction ut;

	/**
	 * Default constructor.
	 */
	public UtilisateurREST() {
		super(Utilisateur.class);
	}

	@GET
	@Produces(MediaType.APPLICATION_JSON)
	public Response getAll() {
		try {
			List<Utilisateur> listUsers = super.findAll();
			return Response.ok(listUsers).header("Access-Control-Allow-Origin", "*").build();
		} catch (Exception e) {
			e.printStackTrace();
			return Response.serverError().header("Access-Control-Allow-Origin", "*").build();
		}
	}

	@GET
	@Path("{id}")
	@Produces({ MediaType.APPLICATION_JSON })
	public Response find(@PathParam("id") Long id) {
		try {
			Utilisateur user = super.find(id);
			return Response.ok(user).header("Access-Control-Allow-Origin", "*").build();
		} catch (Exception e) {
			e.printStackTrace();
			return Response.serverError().header("Access-Control-Allow-Origin", "*").build();
		}

	}

	@GET
	@Path("count")
	@Produces(MediaType.TEXT_PLAIN)
	public Response countREST() {
		String count;
		count = String.valueOf(super.count());
		return Response.ok(count).header("Access-Control-Allow-Origin", "*").build();
	}

	@POST
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces({ MediaType.TEXT_PLAIN })
	public Response createUtilisateur(Utilisateur entity) {
		try {
			entity.setMdp(new Routine().MD5(entity.getMdp()));
			entity.setRole(new Role(3)); // Rôle Agent par défaut
			ut.begin();
			super.create(entity);
			ut.commit();
			return Response.ok("Enregistrement effectuée avec Succès !").header("Access-Control-Allow-Origin", "*")
					.build();
		} catch (Exception e) {
			e.printStackTrace();
			return Response.serverError().header("Access-Control-Allow-Origin", "*").build();
		}
	}

	@PUT
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces({ MediaType.TEXT_PLAIN })
	public Response modifierUtilisateur(Utilisateur entity) {
		try {
			if (super.find(entity.getIdutilisateur()) != null) {
				entity.setMdp(new Routine().MD5(entity.getMdp()));
				entity.setRole(new Role(3)); // Rôle Agent par défaut
				ut.begin();
				super.edit(entity);
				ut.commit();
				return Response.ok("Modification effectuée avec Succès !").header("Access-Control-Allow-Origin", "*")
						.build();
			} else {
				return Response.ok("Echec : Utilisateur introuvable !").header("Access-Control-Allow-Origin", "*")
						.build();
			}
		} catch (Exception e) {
			e.printStackTrace();
			return Response.serverError().header("Access-Control-Allow-Origin", "*").build();
		}

	}

	@DELETE
	@Path("{id}")
	@Produces({ MediaType.TEXT_PLAIN })
	public Response remove(@PathParam("id") Long id) {
		try {
			if (super.find(id) != null) {
				if (!id.equals(1L)) {
					ut.begin();
					super.remove(new Utilisateur(id));
					ut.commit();
					return Response.ok("Suppression effectuée avec Succès !").header("Access-Control-Allow-Origin", "*")
							.build();
				} else {
					return Response.ok("Echec : Impossible de Supprimer le Super Admin !")
							.header("Access-Control-Allow-Origin", "*").build();
				}
			} else {
				return Response.ok("Echec : Utilisateur introuvable !").header("Access-Control-Allow-Origin", "*")
						.build();
			}
		} catch (Exception e) {
			e.printStackTrace();
			return Response.serverError().header("Access-Control-Allow-Origin", "*").build();
		}
	}

	@Override
	protected EntityManager getEntityManager() {
		return em;
	}

}
