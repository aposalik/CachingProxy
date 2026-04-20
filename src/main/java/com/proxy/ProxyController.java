package com.proxy;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

@RestController
public class ProxyController {

    @Autowired
    private CacheService cacheService;

    private final RestTemplate restTemplate = new RestTemplate(
            new org.springframework.http.client.SimpleClientHttpRequestFactory() {{
                setConnectTimeout(5000);
                setReadTimeout(5000);
            }}
    );
    @Value("${proxy.origin}")
    private String origin;

    @GetMapping("/**")
    public ResponseEntity<String> handleRequest(HttpServletRequest request) {

        String path = request.getRequestURI();
        String cacheKey = "GET:" + path;

        if (cacheService.get(cacheKey) != null) {
            String cached = cacheService.get(cacheKey);
            HttpHeaders headers = new HttpHeaders();
            headers.add("X-Cache", "HIT");
            return new ResponseEntity<>(cached, headers, HttpStatus.OK);
        }

        // Cache MISS - forward to origin
        org.springframework.http.HttpEntity<String> entity = new org.springframework.http.HttpEntity<>(new HttpHeaders());
        String url =  origin + path;
        ResponseEntity<String> originResponse = restTemplate.exchange(
                url,
                org.springframework.http.HttpMethod.GET,
                entity,
                String.class
        );
        String response = originResponse.getBody();
        System.out.println("Response from origin: " + response);
        System.out.println("Status: " + originResponse.getStatusCode());
        cacheService.put(cacheKey, response);

        HttpHeaders headers = new HttpHeaders();
        headers.add("X-Cache", "MISS");
        return new ResponseEntity<>(response, headers, HttpStatus.OK);
    }

    @DeleteMapping("/cache")
    public ResponseEntity<String> clearCache() {
        cacheService.clear();
        return new ResponseEntity<>("Cache cleared", HttpStatus.OK);
    }
}
