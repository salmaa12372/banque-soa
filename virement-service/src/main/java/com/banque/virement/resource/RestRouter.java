package com.banque.virement.resource;

import java.util.HashMap;
import java.util.Map;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import com.banque.virement.model.Virement;
import com.banque.virement.service.*;

@Path("/virements")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class RestRouter {

    VirementService service = new VirementServiceImpl();

    @POST
    public Response add(Virement v) {
        if (v == null || v.getCompteSource() <= 0 || v.getBanque() == null || v.getDestinataire() == null
                || v.getMontant() == null || v.getMontant().signum() <= 0
                || v.getMontant().stripTrailingZeros().scale() > 3
                || ("LOCALE".equalsIgnoreCase(v.getBanque())
                    && (!v.getDestinataire().matches("\\d{1,9}")
                        || v.getDestinataire().equals(String.valueOf(v.getCompteSource())))))
            return reponse(400, "no", "Virement invalide");
        try {
            Virement r = service.effectuer(v);
            // 201 : la ressource est creee, le champ statut donne le resultat
            return reponse(201, "ok", r);
        } catch (Exception e) {
            e.printStackTrace();
            return reponse(500, "no", "Erreur interne");
        }
    }

    @GET
    public Response historique(@QueryParam("compteId") int compteId) {
        return reponse(200, "ok", service.historique(compteId));
    }

    @GET @Path("/{reference}")
    public Response get(@PathParam("reference") String reference) {
        Virement v = service.getVirement(reference);
        return v != null ? reponse(200, "ok", v) : reponse(404, "no", "Virement introuvable");
    }

    private Response reponse(int code, String state, Object valeur) {
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("state", state);
        map.put(code < 400 ? "data" : "msg", valeur);
        return Response.status(code).entity(map).type(MediaType.APPLICATION_JSON).build();
    }
}
