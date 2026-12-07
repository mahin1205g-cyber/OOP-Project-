/**
 * CLASS: EmergencyManagementApplication
 * PURPOSE: Boots the SERMS Spring application and discovers its separated feature packages.
 * OOP CONCEPTS: Encapsulation keeps startup in one entry point; dependency injection is
 * delegated to Spring's application context rather than manually constructing services.
 * INTERACTION: Spring discovers configuration, controllers, services, repositories, and entities.
 * WHY IT EXISTS: It is the executable boundary for the backend.
 * বাংলা: এই class Spring Boot backend চালু করে এবং আলাদা package-গুলো খুঁজে নেয়।
 */
package com.emergency.management;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;


@SpringBootApplication
public class EmergencyManagementApplication {

	public static void main(String[] args) {
		SpringApplication.run(EmergencyManagementApplication.class, args);
	}

}
