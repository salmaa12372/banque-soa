package com.banque.compensation;

import javax.xml.ws.Endpoint;
import com.banque.compensation.service.CompensationServiceImpl;

public class SOAPPublisher {
    public static void main(String[] args) {
        Endpoint.publish("http://localhost:8888/ws/compensation", new CompensationServiceImpl());
        System.out.println("server running");
    }
}
