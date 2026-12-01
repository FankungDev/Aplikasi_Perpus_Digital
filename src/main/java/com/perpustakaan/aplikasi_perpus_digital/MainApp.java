package com.perpustakaan.aplikasi_perpus_digital;

import com.perpustakaan.aplikasi_perpus_digital.config.AppContext;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Titik masuk aplikasi JavaFX yang menginisialisasi AppContext dan menampilkan halaman login.
 */
public class MainApp extends Application {

    @Override
    public void start(Stage stage) {
        AppContext appContext = new AppContext();
        appContext.getViewFactory().showLogin(stage);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
