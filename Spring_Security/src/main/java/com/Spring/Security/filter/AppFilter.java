package com.Spring.Security.filter;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;

import com.Spring.Security.service.CustomerService;
import com.Spring.Security.service.JwtService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

//Marks this class as a Spring component (automatically detected as a bean)
@Component
public class AppFilter {
	
	// Service to handle JWT token operations
	 @Autowired
	    private JwtService jwtService;

	// Service to load user details from the database
	    @Autowired
	    CustomerService userDetailsServiceImpl;
	    
	    /**
	     * This method intercepts each HTTP request, extracts the JWT token (if present),
	     * validates it, and sets the authentication context if the token is valid.
	     */

	    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
	    	
	        // Extract the Authorization header from the request
	        String authHeader = request.getHeader("Authorization");
	        String token = null;
	        String username = null;
	        
	        // Check if the Authorization header contains a Bearer token
	        if(authHeader != null && authHeader.startsWith("Bearer ")){
	        	
	        	// Remove "Bearer " prefix to extract the token
	            token = authHeader.substring(7);
	            
	         // Extract User-name from the token
	            username = jwtService.extractUsername(token);
	        }
	        
	        // If user-name is extracted and user is not already authenticated

	        if(username != null && SecurityContextHolder.getContext().getAuthentication() == null){
	        	
	        	 // Load user details
	            UserDetails userDetails = userDetailsServiceImpl.loadUserByUsername(username);
	            
	            // Validate token
	            if(jwtService.validateToken(token, userDetails)){
	            	
	            	// Create an authentication token with user details
	                UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
	                
	             // Set additional details from the request
	                authenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
	                
	             // Set authentication context in SecurityContextHolder
	                SecurityContextHolder.getContext().setAuthentication(authenticationToken);
	            }
	        }
	        
	     // Continue the request processing
	        filterChain.doFilter(request, response);
	    }

}
