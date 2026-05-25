package com.Spring.Security.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Data;


@Entity
@Data

public class Customer {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	
	// Customer Id (auto created)
	private Integer cid;
	
	//Customer Name
	private String name;
	
	// Customer Email
	private String email;
	
	// Customer Password
	private String pwd;
	
	// Customer Contact No
	private Long phno;
	
	// Using Lombok Dependency for creating getter setter
	
}
