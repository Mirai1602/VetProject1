package com.proyectofinal.veterinarialosarcos;

import com.proyectofinal.veterinarialosarcos.utils.JpaUtil;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class HelloApplication extends Application {

    @Override
    public void init() {
        JpaUtil.getEntityManagerFactory();
    }

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader fxmlLoader = new FXMLLoader(
                HelloApplication.class.getResource("Login.fxml")
        );
        Scene scene = new Scene(fxmlLoader.load());
        stage.setTitle("Veterinaria Los Arcos");
        stage.setScene(scene);
        stage.show();
    }

    @Override
    public void stop() {
        JpaUtil.stop();
    }
}
