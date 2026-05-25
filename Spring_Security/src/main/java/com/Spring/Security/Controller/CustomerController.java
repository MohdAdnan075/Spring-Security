package com.Spring.Security.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.Spring.Security.entity.Customer;
import com.Spring.Security.service.CustomerService;
import com.Spring.Security.service.JwtService;



// Marks the class as a REST controller, making it handle HTTP requests
@RestController
public class CustomerController {
	
    // Injects the CustomerService to handle business logic related to customers
	
	@Autowired
	private CustomerService customerService;
	
	   // Injects AuthenticationManager to authenticate users during login
	@Autowired
	private AuthenticationManager authManager;
	
    // Injects JwtService to generate JWT tokens after authentication
	@Autowired
	private JwtService jwt;
	 
	// Login end-point to authenticate users and generate JWT token
	
	@PostMapping("/login")
	public ResponseEntity<String>login(@RequestBody Customer c){
		
		// Create authentication token using email and password
		
		UsernamePasswordAuthenticationToken token = 
				new UsernamePasswordAuthenticationToken(c.getEmail(), c.getPwd());

		try {
			// Authenticate the user
			Authentication authenticate = authManager.authenticate(token);
            
			  // If authentication is successful, generate a JWT token
			
			if (authenticate.isAuthenticated()) {
				// Using email as user-name
				String jwtToken = jwt.generateToken(c.getName());
				return new ResponseEntity<>(jwtToken, HttpStatus.OK);
			}

		} catch (Exception e) {
			 // Log exception if needed (optional)
			
			//logger
		}

		return new ResponseEntity<String>("Invalid Credentials", HttpStatus.BAD_REQUEST);
	}

	// Register end-point to save a new customer in the database
	
	@PostMapping("/register")
	public ResponseEntity<String> registerCustomer(@RequestBody Customer c){
		
		 // Call the service method to save the customer
		
		
		boolean status=customerService.saveCustomer(c);
		if (status) {
			 // If registration fails, return an error message
			
			return new ResponseEntity<String>("Registered", HttpStatus.CREATED);
			
		} else {
			
			 // If there was an error while saving, returning a failure message with HTTP 500 Internal Server Error status
			
			return new ResponseEntity<String>("Failed",HttpStatus.INTERNAL_SERVER_ERROR);

		}
	}

}
