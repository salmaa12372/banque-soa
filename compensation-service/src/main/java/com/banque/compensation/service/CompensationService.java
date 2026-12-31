package com.banque.compensation.service;

import java.math.BigDecimal;
import javax.jws.WebMethod;
import javax.jws.WebService;
import javax.jws.soap.SOAPBinding;

@WebService
@SOAPBinding(style = SOAPBinding.Style.RPC)
public interface CompensationService {

    @WebMethod
    public boolean executerVirement(String reference, String banque, String rib, BigDecimal montant)
            throws CompteInvalideFault, PlafondDepasseFault;

    @WebMethod
    public String consulterStatut(String reference);
}
