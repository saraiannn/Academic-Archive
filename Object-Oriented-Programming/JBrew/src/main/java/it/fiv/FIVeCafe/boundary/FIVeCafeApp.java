package it.fiv.FIVeCafe.boundary;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class FIVeCafeApp extends Application {

    @Override
    public void start(Stage stage) {
        String css = getClass().getResource("/style.css").toExternalForm();

        CustomerBoundary customer = new CustomerBoundary();
        Scene customerScene = new Scene(customer.getView(), 450, 650);
        customerScene.getStylesheets().add(css);

        stage.setTitle("FIVe Cafe");
        stage.setScene(customerScene);
        stage.show();

        BarmanBoundary barman = new BarmanBoundary();
        Scene barmanScene = new Scene(barman.getView(), 350, 400);
        barmanScene.getStylesheets().add(css);

        Stage barmanStage = new Stage();
        barmanStage.setTitle("Barman");
        barmanStage.setScene(barmanScene);
        barmanStage.show();
    }
}

