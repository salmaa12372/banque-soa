package com.banque.alerte.resource;

import java.util.HashMap;
import java.util.Map;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import com.banque.alerte.model.Alerte;
import com.banque.alerte.service.*;

@Path("/alertes")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class RestRouter {

    AlerteService service = new AlerteServiceImpl();

    @GET
    public Response get(@QueryParam("compteId") int compteId) {
        return reponse(200, "ok", service.getAlertes(compteId));
    }

    @POST
    public Response add(Alerte a) {
        if (a == null || a.getMessage() == null) return reponse(400, "no", "message obligatoire");
        return reponse(201, "ok", service.addAlerte(a));
    }

    @PUT @Path("/{id}/lue")
    public Response lire(@PathParam("id") int id) {
        return service.marquerLue(id) ? reponse(200, "ok", "lue") : reponse(404, "no", "Alerte introuvable");
    }

    @DELETE @Path("/{id}")
    public Response delete(@PathParam("id") int id) {
        return service.deleteAlerte(id) ? reponse(200, "ok", "supprimee") : reponse(404, "no", "Alerte introuvable");
    }

    private Response reponse(int code, String state, Object valeur) {
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("state", state);
        map.put(code < 400 ? "data" : "msg", valeur);
        return Response.status(code).entity(map).type(MediaType.APPLICATION_JSON).build();
    }
}
