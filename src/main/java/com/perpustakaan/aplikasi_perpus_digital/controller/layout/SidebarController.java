package com.perpustakaan.aplikasi_perpus_digital.controller.layout;

import com.perpustakaan.aplikasi_perpus_digital.config.AppRoute;
import javafx.fxml.FXML;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Controller sidebar berbasis peta rute sehingga penambahan menu tidak memerlukan duplikasi logika styling.
 */
public class SidebarController {

    private static final String ACTIVE_CLASS = "nav-item-active";

    @FXML private HBox menuDashboard;
    @FXML private HBox menuAnggota;
    @FXML private HBox menuBuku;
    @FXML private HBox menuKategori;
    @FXML private HBox menuPenerbit;
    @FXML private HBox menuPetugas;
    @FXML private HBox menuPeminjaman;
    @FXML private HBox menuPengembalian;
    @FXML private HBox menuLaporanPeminjaman;
    @FXML private HBox menuLaporanAnggota;
    @FXML private HBox menuLaporanBuku;
    @FXML private HBox menuLaporanPetugas;

    private final Map<AppRoute, HBox> routeMenus = new EnumMap<>(AppRoute.class);
    private Consumer<AppRoute> navigator;
    private Runnable logoutHandler;

    @FXML
    public void initialize() {
        registerMenu(AppRoute.DASHBOARD, menuDashboard);
        registerMenu(AppRoute.ANGGOTA, menuAnggota);
        registerMenu(AppRoute.BUKU, menuBuku);
        registerMenu(AppRoute.KATEGORI, menuKategori);
        registerMenu(AppRoute.PENERBIT, menuPenerbit);
        registerMenu(AppRoute.PETUGAS, menuPetugas);
        registerMenu(AppRoute.PEMINJAMAN, menuPeminjaman);
        registerMenu(AppRoute.PENGEMBALIAN, menuPengembalian);
        registerMenu(AppRoute.LAPORAN_PEMINJAMAN, menuLaporanPeminjaman);
        registerMenu(AppRoute.LAPORAN_ANGGOTA, menuLaporanAnggota);
        registerMenu(AppRoute.LAPORAN_BUKU, menuLaporanBuku);
        registerMenu(AppRoute.LAPORAN_PETUGAS, menuLaporanPetugas);
    }

    public void configure(Consumer<AppRoute> navigator, Runnable logoutHandler) {
        this.navigator = navigator;
        this.logoutHandler = logoutHandler;
    }

    public void setActiveRoute(AppRoute activeRoute) {
        routeMenus.forEach((route, box) -> {
            if (box == null) {
                return;
            }
            if (route == activeRoute) {
                if (!box.getStyleClass().contains(ACTIVE_CLASS)) {
                    box.getStyleClass().add(ACTIVE_CLASS);
                }
            } else {
                box.getStyleClass().remove(ACTIVE_CLASS);
            }
        });
    }

    @FXML
    private void onLogoutClick(MouseEvent event) {
        if (logoutHandler != null) {
            logoutHandler.run();
        }
    }

    private void registerMenu(AppRoute route, HBox menuBox) {
        if (menuBox == null) {
            return;
        }
        routeMenus.put(route, menuBox);
        menuBox.setOnMouseClicked(event -> {
            if (navigator != null) {
                navigator.accept(route);
            }
        });
    }
}
