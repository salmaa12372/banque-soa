package com.banque.virement.service;

import java.math.BigDecimal;
import java.net.URL;
import javax.xml.namespace.QName;
import javax.xml.ws.BindingProvider;
import javax.xml.ws.Service;
import com.banque.compensation.service.*;

public class CompensationClient {

    private CompensationService port() throws Exception {
        URL wsdlURL = new URL("http://localhost:8888/ws/compensation?wsdl");
        QName qname = new QName("http://service.compensation.banque.com/", "CompensationServiceImplService");
        CompensationService port = Service.create(wsdlURL, qname).getPort(CompensationService.class);
        ((BindingProvider) port).getRequestContext().put("com.sun.xml.ws.connect.timeout", 3000);
        ((BindingProvider) port).getRequestContext().put("com.sun.xml.ws.request.timeout", 5000);
        return port;
    }

    public void executer(String reference, String banque, String rib, BigDecimal montant) throws RefusException {
        CompensationService port;
        try {
            port = port();
        } catch (Exception e) {
            // WSDL inaccessible : rien n'a ete envoye
            throw new RefusException("Service de compensation indisponible");
        }
        try {
            port.executerVirement(reference, banque, rib, montant);
        } catch (CompteInvalideFault e) {
            throw new RefusException(e.getMessage());
        } catch (PlafondDepasseFault e) {
            throw new RefusException(e.getMessage());
        } catch (RuntimeException e) {
            // Resultat inconnu (timeout...) : on interroge le statut
            if (!"EXECUTE".equals(port.consulterStatut(reference))) throw e;
        }
    }
}
