package com.banque.virement.service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import javax.ws.rs.core.MediaType;
import com.sun.jersey.api.client.Client;
import com.sun.jersey.api.client.ClientResponse;
import com.sun.jersey.api.client.config.ClientConfig;
import com.sun.jersey.api.client.config.DefaultClientConfig;
import com.sun.jersey.api.json.JSONConfiguration;

public class CompteClient {
    private static final String URL = "http://localhost:8081/compte-service/api/comptes/";

    public void mouvement(String compteId, String type, BigDecimal montant, String reference) throws RefusException {
        ClientConfig config = new DefaultClientConfig();
        config.getFeatures().put(JSONConfiguration.FEATURE_POJO_MAPPING, Boolean.TRUE);
        Client client = Client.create(config);
        client.setConnectTimeout(3000);
        client.setReadTimeout(5000);

        Map<String, Object> body = new HashMap<String, Object>();
        body.put("montant", montant);
        body.put("reference", reference);

        ClientResponse r = client.resource(URL + compteId + "/" + type)
                .type(MediaType.APPLICATION_JSON).post(ClientResponse.class, body);
        int code = r.getStatus();
        r.close();
        if (code == 400 || code == 404)
            throw new RefusException(type + " refuse (HTTP " + code + ")");
        if (code != 200)
            throw new RuntimeException("compte-service : HTTP " + code);
    }
}
