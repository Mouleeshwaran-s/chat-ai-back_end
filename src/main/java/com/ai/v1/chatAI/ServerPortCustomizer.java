package com.ai.v1.chatAI;

import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.boot.web.servlet.server.ConfigurableServletWebServerFactory;
import org.springframework.stereotype.Component;

@Component
public class ServerPortCustomizer implements WebServerFactoryCustomizer<ConfigurableServletWebServerFactory> {
    @Override
    public void customize(ConfigurableServletWebServerFactory factory) {
        String port = System.getenv("X_ZOHO_CATALYST_LISTEN_PORT");
        System.err.println("X_ZOHO_CATALYST_LISTEN_PORT: " + port);
        
        int listenPort;
        if(port != null && !port.isEmpty()) {
            listenPort = Integer.parseInt(port);
            System.err.println("Using Zoho Catalyst port: " + listenPort);
        } else {
            // Fallback to system property or default
            String systemPort = System.getProperty("server.port");
            if(systemPort != null && !systemPort.isEmpty()) {
                listenPort = Integer.parseInt(systemPort);
                System.err.println("Using system property port: " + listenPort);
            } else {
                listenPort = 9000;
                System.err.println("Using default port: " + listenPort);
            }
        }
        
        System.err.println("Customizing server port to: " + listenPort);
        factory.setPort(listenPort);
    }
}