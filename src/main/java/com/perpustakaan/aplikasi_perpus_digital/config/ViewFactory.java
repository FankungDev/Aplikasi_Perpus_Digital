package com.perpustakaan.aplikasi_perpus_digital.config;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Callback;

import java.io.IOException;
import java.net.URL;

/**
 * Pengelola pemuatan FXML terpusat dengan dependency injection dan transisi stage.
 */
public class ViewFactory {

    private static final String LOGIN_FXML = "/com/perpustakaan/aplikasi_perpus_digital/fxml/auth/login-view.fxml";
    private static final String MAIN_SHELL_FXML = "/com/perpustakaan/aplikasi_perpus_digital/fxml/layout/main-shell.fxml";

    private static final double LOGIN_WIDTH = 826.0;
    private static final double LOGIN_HEIGHT = 513.0;
    private static final double MAIN_WIDTH = 1300.0;
    private static final double MAIN_HEIGHT = 753.0;

    private final Callback<Class<?>, Object> controllerFactory;
    private Stage activeStage;

    public record LoadedView(Parent root, Object controller) {
    }

    public ViewFactory(Callback<Class<?>, Object> controllerFactory) {
        this.controllerFactory = controllerFactory;
    }

    public void showLogin() {
        showLogin(new Stage());
    }

    public void showLogin(Stage targetStage) {
        Stage previousStage = activeStage;

        LoadedView view = loadFxml(LOGIN_FXML);
        Scene scene = new Scene(view.root(), LOGIN_WIDTH, LOGIN_HEIGHT);
        scene.setFill(Color.TRANSPARENT);

        Stage loginStage = targetStage.isShowing() ? new Stage() : targetStage;
        loginStage.initStyle(StageStyle.TRANSPARENT);
        loginStage.setTitle("Perpustakaan Digital - Masuk");
        loginStage.setScene(scene);
        loginStage.centerOnScreen();
        loginStage.show();

        activeStage = loginStage;
        if (previousStage != null && previousStage != loginStage) {
            previousStage.close();
        }
    }

    public void showMainShell() {
        Stage previousStage = activeStage;

        LoadedView view = loadFxml(MAIN_SHELL_FXML);
        Scene scene = new Scene(view.root(), MAIN_WIDTH, MAIN_HEIGHT);

        Stage mainStage = new Stage(StageStyle.DECORATED);
        mainStage.setTitle("Perpustakaan Digital - SDN 05 Bidaracina");
        mainStage.setMinWidth(1080.0);
        mainStage.setMinHeight(680.0);
        mainStage.setScene(scene);
        mainStage.centerOnScreen();
        mainStage.show();

        activeStage = mainStage;
        if (previousStage != null && previousStage != mainStage) {
            previousStage.close();
        }
    }

    public LoadedView loadRoute(AppRoute route) {
        return loadFxml(route.getFxmlPath());
    }

    public LoadedView loadFxml(String fxmlPath) {
        URL resource = ViewFactory.class.getResource(fxmlPath);
        if (resource == null) {
            throw new IllegalArgumentException("File FXML tidak ditemukan: " + fxmlPath);
        }

        try {
            FXMLLoader loader = new FXMLLoader(resource);
            loader.setControllerFactory(controllerFactory);
            Parent root = loader.load();
            return new LoadedView(root, loader.getController());
        } catch (IOException e) {
            throw new IllegalStateException("Gagal memuat tampilan FXML: " + fxmlPath, e);
        }
    }
}
