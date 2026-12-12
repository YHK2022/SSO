package tz.go.uaa.application.config;

import jakarta.servlet.http.HttpServletRequest;
import lombok.NonNull;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

public class CustomCorsConfiguration implements CorsConfigurationSource {

	@Override
	public CorsConfiguration getCorsConfiguration(@NonNull HttpServletRequest request) {
		
		List<String> allowedHeaders =Arrays.asList("Access-Control-Allow-Headers", "DNT,X-CustomHeader,Keep-Alive,User-Agent,X-Requested-With,"
				+ "If-Modified-Since,Cache-Control,Content-Type,Authorization,access-control-allow-origin,ngLoader,access-control-allow-methods,logoutHeader,refresh-token");
		
		CorsConfiguration corsConfiguration = new CorsConfiguration();
		// Make the below setting as * to allow connection from any host
		corsConfiguration.setAllowedOriginPatterns(List.of("*"));
		corsConfiguration.setAllowedMethods(List.of("*"));
		corsConfiguration.setAllowCredentials(true);
		//	corsConfiguration.setAllowedHeaders(Arrays.asList("*"));
		corsConfiguration.setAllowedHeaders(allowedHeaders);
		corsConfiguration.setMaxAge(3600L);
		
		return corsConfiguration;
	}
}
