package com.banque.alerte.resource;

import java.util.HashMap;
import java.util.Map;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

@Provider
public class ErreurMapper implements ExceptionMapper<RuntimeException> {
    public Response toResponse(RuntimeException e) {
        if (e instanceof WebApplicationException) return ((WebApplicationException) e).getResponse();
        e.printStackTrace();
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("state", "no");
        map.put("msg", "Erreur interne");
        return Response.status(500).entity(map).type(MediaType.APPLICATION_JSON).build();
    }
}
