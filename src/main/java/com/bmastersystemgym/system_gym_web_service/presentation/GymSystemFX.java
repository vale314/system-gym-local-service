package com.bmastersystemgym.system_gym_web_service.presentation;

import com.bmastersystemgym.system_gym_web_service.SystemGymWebServiceApplication;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

import java.io.IOException;

public class GymSystemFX extends Application {

//    public static void main(String[] args) {
//        launch(args);
//    }

    public static ConfigurableApplicationContext applicationContext;
    private static Stage stg = null;

//    Its a method of JavaFx its call first than start method
    @Override
    public void init(){
//        Charge the System on the atributte
        this.applicationContext = new SpringApplicationBuilder(SystemGymWebServiceApplication.class).run();
    }

//    Its a method of JavaFx its call when the app close, Close Spring Boot and JavaFx
    @Override
    public void stop(){
        this.applicationContext.close();
        Platform.exit();
    }

//    Its the main method, charge the template, and set the controller
    @Override
    public void start(Stage primaryStage) throws IOException {
        stg = primaryStage;
        FXMLLoader loader = new FXMLLoader(SystemGymWebServiceApplication.class.getResource("/templates/index.fxml"));

        loader.setControllerFactory(applicationContext::getBean);

//        Java Fx Configuration
        Scene scene = new Scene(loader.load());
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void changeScene(String fxml) throws IOException {
        Parent pane = FXMLLoader.load(GymSystemFX.class.getResource(fxml));
        stg.getScene().setRoot(pane);
    }

    public static Stage getMainStage() {
        return stg;
    }
}
