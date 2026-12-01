package com.perpustakaan.aplikasi_perpus_digital.controller.common;

import com.perpustakaan.aplikasi_perpus_digital.config.AppRoute;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

import java.util.function.Consumer;

/**
 * Controller sementara yang dapat dipakai ulang untuk rute modul yang belum memiliki halaman khusus.
 */
public class ModulePlaceholderController implements RouteAware {

    @FXML private Label lblModuleTitle;
    @FXML private Label lblModuleDescription;

    private Consumer<AppRoute> navigator;

    @Override
    public void onRouteEntered(AppRoute route, Consumer<AppRoute> navigator) {
        this.navigator = navigator;
        if (lblModuleTitle != null) {
            lblModuleTitle.setText(route.getTitle());
        }
        if (lblModuleDescription != null) {
            lblModuleDescription.setText(route.getDescription());
        }
    }

    @FXML
    private void handleBackToDashboard(ActionEvent event) {
        if (navigator != null) {
            navigator.accept(AppRoute.DASHBOARD);
        }
    }
}
