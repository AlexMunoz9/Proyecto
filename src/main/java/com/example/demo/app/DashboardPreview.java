package com.example.demo.app;

import com.example.demo.view.DashboardView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.util.Objects;

public class DashboardPreview extends Application {

    @Override
    public void start(Stage stage) {

        DashboardView dashboard = new DashboardView();

        Scene scene = new Scene(
                dashboard.getRoot(),
                1450,
                850
        );

        scene.getStylesheets().add(
                Objects.requireNonNull(getClass()
                                .getResource("/styles.css"))
                        .toExternalForm()
        );

        stage.setTitle("QualityTrack - Panel de Control");

        stage.setScene(scene);
        stage.setMinWidth(1100);
        stage.setMinHeight(700);
        stage.setMaximized(true);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
