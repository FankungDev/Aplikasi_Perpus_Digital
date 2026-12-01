package com.perpustakaan.aplikasi_perpus_digital.controller.layout;

import com.perpustakaan.aplikasi_perpus_digital.config.AppRoute;
import com.perpustakaan.aplikasi_perpus_digital.config.ViewFactory;
import com.perpustakaan.aplikasi_perpus_digital.controller.common.RouteAware;
import com.perpustakaan.aplikasi_perpus_digital.service.AuthService;
import javafx.fxml.FXML;
import javafx.scene.layout.BorderPane;

/**
 * Controller shell utama yang mengoordinasikan sidebar, header atas, dan area konten dinamis.
 */
public class MainLayoutController {

    @FXML
    private BorderPane mainBorderPane;

    @FXML
    private BorderPane workspacePane;

    @FXML
    private SidebarController sidebarController;

    @FXML
    private TopbarController topbarController;

    private final ViewFactory viewFactory;
    private final AuthService authService;

    public MainLayoutController(ViewFactory viewFactory, AuthService authService) {
        this.viewFactory = viewFactory;
        this.authService = authService;
    }

    @FXML
    public void initialize() {
        if (sidebarController != null) {
            sidebarController.configure(this::navigateTo, this::handleLogout);
        }
        navigateTo(AppRoute.DASHBOARD);
    }

    public void navigateTo(AppRoute route) {
        if (route == null || workspacePane == null) {
            return;
        }

        ViewFactory.LoadedView loaded = viewFactory.loadRoute(route);
        if (loaded.controller() instanceof RouteAware routeAware) {
            routeAware.onRouteEntered(route, this::navigateTo);
        }

        workspacePane.setCenter(loaded.root());
        if (sidebarController != null) {
            sidebarController.setActiveRoute(route);
        }
        if (topbarController != null) {
            topbarController.updateRoute(route);
        }
    }

    public void handleLogout() {
        if (topbarController != null) {
            topbarController.stopClock();
        }
        authService.logout();
        viewFactory.showLogin();
    }
}
