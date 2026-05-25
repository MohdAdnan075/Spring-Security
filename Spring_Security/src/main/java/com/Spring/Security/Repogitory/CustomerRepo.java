package com.Spring.Security.Repogitory;

import org.springframework.data.jpa.repository.JpaRepository;

import com.Spring.Security.entity.Customer;

//Defining the CustomerRepo interface that extends JpaRepository
//This will provide CRUD operations for Customer entities

public interface CustomerRepo extends JpaRepository<Customer, Integer>{
	
	
    // Defining a custom method to find a customer by their email
    // Spring Data JPA will automatically implement this method based on its name convention
    // The method returns a Customer object if found, otherwise null
	public Customer  findByEmail(String email);

}
