package com.perpustakaan.aplikasi_perpus_digital.controller.common;

import com.perpustakaan.aplikasi_perpus_digital.config.AppRoute;

import java.util.function.Consumer;

/**
 * Kontrak opsional bagi controller halaman tengah yang membutuhkan konteks rute atau navigasi.
 */
public interface RouteAware {

    void onRouteEntered(AppRoute route, Consumer<AppRoute> navigator);
}
