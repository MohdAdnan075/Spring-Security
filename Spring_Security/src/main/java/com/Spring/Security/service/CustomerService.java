package com.Spring.Security.service;

import java.util.Collections;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.Spring.Security.Repogitory.CustomerRepo;
import com.Spring.Security.entity.Customer;


// Marks this class as a service component in Spring context
@Service
public class CustomerService implements UserDetailsService {
	
	// Auto-wiring the CustomerRepo to interact with the database
	
	@Autowired
	private CustomerRepo customerRepo;
	
	 // Auto-wiring the BCryptPasswordEncoder to encode passwords this is predefine in spring-boot
	@Autowired
	private BCryptPasswordEncoder pwdEncoder;
	

	
	// save method to save new Customer in database
	public boolean saveCustomer(Customer c) {
		
		// Encrypt the customer's password using BCrypt for make confidential 
		String encodepwd = pwdEncoder.encode(c.getPwd());
		
		// Set the encoded password back to the customer object
		c.setPwd(encodepwd);
		
		// save Customer in repository
		Customer saveCustomer = customerRepo.save(c);
		
		// Return true if the customer has been saved successfully (i.e., customer ID is not null)
		return saveCustomer.getCid() !=null;
	}
	
    // Overriding the loadUserByUsername method from UserDetailsService interface

	@Override
	public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
		
		// Find the customer by email using the repository
		       Customer c = customerRepo.findByEmail(email);
		       

		        // If no customer is found, throw an exception
		       
		       if (c == null) {
		            throw new UsernameNotFoundException("Customer not found with email: " + email);
		        }
		    // Return a UserDetails object using the customer’s email and encoded password
		        // Empty list is provided since no roles/authorities are associated here
		       
		return new User(c.getEmail(),c.getPwd(),Collections.emptyList());
	}
		

}
