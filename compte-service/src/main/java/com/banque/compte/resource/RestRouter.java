package com.banque.compte.resource;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Callable;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import com.banque.compte.model.Compte;
import com.banque.compte.service.*;

@Path("/comptes")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class RestRouter {

    CompteService service = new CompteServiceImpl();

    public static class Mouvement {
        public BigDecimal montant;
        public String reference;
    }

    @GET
    public Response getAll() {
        return executer(200, new Callable<Object>() {
            public Object call() { return service.getAllComptes(); }
        });
    }

    @GET @Path("/{id}")
    public Response get(@PathParam("id") final int id) {
        return executer(200, new Callable<Object>() {
            public Object call() { return service.getCompte(id); }
        });
    }

    @POST
    public Response add(final Compte c) {
        return executer(201, new Callable<Object>() {
            public Object call() { return service.addCompte(c); }
        });
    }

    @PUT @Path("/{id}")
    public Response update(@PathParam("id") final int id, final Compte c) {
        return executer(200, new Callable<Object>() {
            public Object call() { return service.updateCompte(id, c); }
        });
    }

    @DELETE @Path("/{id}")
    public Response delete(@PathParam("id") final int id) {
        return executer(200, new Callable<Object>() {
            public Object call() { service.deleteCompte(id); return "supprime"; }
        });
    }

    @POST @Path("/{id}/debit")
    public Response debit(@PathParam("id") int id, Mouvement m) {
        return mouvement(id, "DEBIT", m);
    }

    @POST @Path("/{id}/credit")
    public Response credit(@PathParam("id") int id, Mouvement m) {
        return mouvement(id, "CREDIT", m);
    }

    @GET @Path("/{id}/operations")
    public Response historique(@PathParam("id") final int id) {
        return executer(200, new Callable<Object>() {
            public Object call() { return service.historique(id); }
        });
    }

    private Response mouvement(final int id, final String type, final Mouvement m) {
        return executer(200, new Callable<Object>() {
            public Object call() {
                if (m == null) throw new ServiceException(400, "Corps JSON obligatoire");
                return service.operation(id, type, m.montant, m.reference);
            }
        });
    }

    private Response executer(int codeSucces, Callable<Object> action) {
        try {
            return reponse(codeSucces, "ok", action.call());
        } catch (ServiceException e) {
            return reponse(e.getCode(), "no", e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return reponse(500, "no", "Erreur interne");
        }
    }

    private Response reponse(int code, String state, Object valeur) {
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("state", state);
        map.put(code < 400 ? "data" : "msg", valeur);
        return Response.status(code).entity(map).type(MediaType.APPLICATION_JSON).build();
    }
}
