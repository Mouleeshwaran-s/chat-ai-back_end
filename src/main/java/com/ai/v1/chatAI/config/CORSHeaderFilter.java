// package com.ai.v1.chatAI.config;

// import org.slf4j.Logger;
// import org.slf4j.LoggerFactory;
// import org.springframework.core.Ordered;
// import org.springframework.core.annotation.Order;
// import org.springframework.http.HttpHeaders;
// import org.springframework.http.HttpMethod;
// import org.springframework.http.HttpStatus;
// import org.springframework.http.server.reactive.ServerHttpRequest;
// import org.springframework.http.server.reactive.ServerHttpResponse;
// import org.springframework.stereotype.Component;
// import org.springframework.web.server.ServerWebExchange;
// import org.springframework.web.server.WebFilter;
// import org.springframework.web.server.WebFilterChain;
// import reactor.core.publisher.Mono;

// @Component
// @Order(Ordered.HIGHEST_PRECEDENCE) // Run before security filters
// public class CORSHeaderFilter implements WebFilter {

//     private static final Logger logger = LoggerFactory.getLogger(CORSHeaderFilter.class);

//     @Override
//     public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
//         ServerHttpRequest request = exchange.getRequest();
//         ServerHttpResponse response = exchange.getResponse();
        
//         String origin = request.getHeaders().getFirst(HttpHeaders.ORIGIN);
//         String requestMethod = request.getMethod().name();
//         String requestPath = request.getURI().getPath();
        
//         logger.debug("CORS Filter - Method: {}, Path: {}, Origin: {}", requestMethod, requestPath, origin);

//         HttpHeaders responseHeaders = response.getHeaders();
        
//         // Determine allowed origin
//         String allowedOrigin = determineAllowedOrigin(origin);
        
//         // Set CORS headers
//         responseHeaders.set(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, allowedOrigin);
//         responseHeaders.set(HttpHeaders.ACCESS_CONTROL_ALLOW_CREDENTIALS, "true");
//         responseHeaders.set(HttpHeaders.ACCESS_CONTROL_ALLOW_METHODS, 
//             "GET, POST, PUT, DELETE, OPTIONS, PATCH");
//         responseHeaders.set(HttpHeaders.ACCESS_CONTROL_ALLOW_HEADERS, 
//             "Origin, Content-Type, Accept, Authorization, X-Requested-With, Access-Control-Request-Method, Access-Control-Request-Headers");
//         responseHeaders.set(HttpHeaders.ACCESS_CONTROL_EXPOSE_HEADERS, 
//             "Authorization, Content-Length, X-Content-Range");
//         responseHeaders.set(HttpHeaders.ACCESS_CONTROL_MAX_AGE, "3600");

//         logger.debug("CORS headers set - Allowed Origin: {}", allowedOrigin);

//         // Handle preflight OPTIONS requests
//         if (HttpMethod.OPTIONS.equals(request.getMethod())) {
//             logger.debug("Handling OPTIONS preflight request for path: {}", requestPath);
//             response.setStatusCode(HttpStatus.OK);
//             return response.setComplete();
//         }

//         return chain.filter(exchange);
//     }

//     private String determineAllowedOrigin(String origin) {
//         if (origin == null || origin.isEmpty()) {
//             return "*";
//         }

//         // Allow localhost origins (for development)
//         if (origin.contains("localhost") || origin.contains("127.0.0.1")) {
//             return origin;
//         }

//         // Allow Catalyst AppSail domains
//         if (origin.contains("catalystappsail.in")) {
//             return origin;
//         }

//         // Allow other development/staging domains
//         if (origin.contains("vercel.app") || 
//             origin.contains("netlify.app") || 
//             origin.contains("github.io") ||
//             origin.contains("ngrok.io")) {
//             return origin;
//         }

//         // For production, you should specify exact domains
//         // For now, allow all origins (you can restrict this later)
//         logger.warn("Unknown origin: {}, allowing access", origin);
//         return origin;
//     }
// }
