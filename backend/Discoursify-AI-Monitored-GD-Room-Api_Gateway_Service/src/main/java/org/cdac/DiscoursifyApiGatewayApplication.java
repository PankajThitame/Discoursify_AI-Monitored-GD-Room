package org.cdac;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.reactive.ReactiveSecurityAutoConfiguration;
import org.springframework.boot.autoconfigure.security.reactive.ReactiveUserDetailsServiceAutoConfiguration;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@EnableDiscoveryClient
@SpringBootApplication(
	    exclude = {
	        ReactiveSecurityAutoConfiguration.class,
	        ReactiveUserDetailsServiceAutoConfiguration.class
	    }
	)
public class DiscoursifyApiGatewayApplication {
    public static void main(String[] args) {
        SpringApplication.run(DiscoursifyApiGatewayApplication.class, args);
    }
}
