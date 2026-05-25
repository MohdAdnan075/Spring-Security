package com.Spring.Security.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import com.Spring.Security.service.CustomerService;

import lombok.SneakyThrows;

//Enables Spring Security for the application 

@EnableWebSecurity
@Configuration
public class SecurityConfig {
	
	// Injecting CustomerService, which implements UserDetailsService
	
	
	@Autowired
	private CustomerService customerService;
    
	// Bean to encrypt passwords using BCrypt hashing algorithm
	
		@Bean
		public BCryptPasswordEncoder pwdEncoder() {
			
			return new BCryptPasswordEncoder();
		
		}
		
		 // Authentication provider that uses our custom CustomerService for user authentication
		@Bean
		public DaoAuthenticationProvider authProvider() {
			DaoAuthenticationProvider authProvider= new DaoAuthenticationProvider();
			 // Setting password encoder
			authProvider.setPasswordEncoder(pwdEncoder());
			 // Setting custom user details service
			authProvider.setUserDetailsService(customerService);
			return authProvider;
		}
		
		// Bean to provide AuthenticationManager, which handles authentication logic
		
		@Bean
		@SneakyThrows
		public AuthenticationManager authManager(AuthenticationConfiguration config) {
			
			return  config.getAuthenticationManager();
					
		}
		
		// Security filter chain to configure authorization rules
		
		@Bean
		@SneakyThrows
		public SecurityFilterChain security(HttpSecurity http) {
			
		     // Allow access to register and login end-points without authentication
			http.authorizeHttpRequests((req)-> {
				req.requestMatchers("/register","/login")
				.permitAll()
				
				// Require authentication for all other end-points
				.anyRequest()
				.authenticated();
			});
			
			
			  // Disable CSRF protection (useful for APIs, but not recommended for front-end app's)
			return http.csrf().disable().build();
		}


}
