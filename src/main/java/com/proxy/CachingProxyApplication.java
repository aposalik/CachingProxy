package com.proxy;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.client.RestTemplate;

@SpringBootApplication
public class CachingProxyApplication {

        public static void main(String[] args) {
            int port = 0;
            String origin = "";
            boolean clearCache = false;

            for (int i = 0; i < args.length; i++) {
                if (args[i].equals("--port"))        port = Integer.parseInt(args[i + 1]);
                if (args[i].equals("--origin"))      origin = args[i + 1];
                if (args[i].equals("--clear-cache")) clearCache = true;  // just flag it
            }

            if (clearCache) {
                RestTemplate restTemplate = new RestTemplate();
                restTemplate.delete("http://localhost:" + port + "/cache");
                System.out.println("Cache cleared successfully");
                return;
            }

            SpringApplication app = new SpringApplication(CachingProxyApplication.class);
            System.setProperty("proxy.origin", origin);
            System.setProperty("server.port", String.valueOf(port));
            app.run(args);
        }

}
