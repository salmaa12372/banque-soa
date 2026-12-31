package com.banque.compensation.service;

import javax.xml.ws.WebFault;

@WebFault(name = "PlafondDepasseFault")
public class PlafondDepasseFault extends Exception {
    public PlafondDepasseFault(String message) { super(message); }
}
