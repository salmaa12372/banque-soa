package com.banque.compensation.service;

import javax.xml.ws.WebFault;

@WebFault(name = "CompteInvalideFault")
public class CompteInvalideFault extends Exception {
    public CompteInvalideFault(String message) { super(message); }
}
