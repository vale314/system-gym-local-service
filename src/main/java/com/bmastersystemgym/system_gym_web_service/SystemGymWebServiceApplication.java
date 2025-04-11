package com.bmastersystemgym.system_gym_web_service;

import com.bmastersystemgym.system_gym_web_service.presentation.GymSystemFX;
import javafx.application.Application;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class SystemGymWebServiceApplication {

	public static void main(String[] args) {
//		SpringApplication.run(SystemGymWebServiceApplication.class, args);

//		Start the app but we dont call imediatly Spring we call fx application
		Application.launch(GymSystemFX.class, args);
	}

}
