package com.perpustakaan.aplikasi_perpus_digital;

import com.perpustakaan.aplikasi_perpus_digital.config.AppContext;
import com.perpustakaan.aplikasi_perpus_digital.config.AppRoute;
import com.perpustakaan.aplikasi_perpus_digital.controller.anggota.AnggotaCenterController;
import com.perpustakaan.aplikasi_perpus_digital.controller.anggota.AnggotaFormDialogController;
import com.perpustakaan.aplikasi_perpus_digital.controller.auth.LoginController;
import com.perpustakaan.aplikasi_perpus_digital.controller.buku.BukuCenterController;
import com.perpustakaan.aplikasi_perpus_digital.controller.buku.BukuFormDialogController;
import com.perpustakaan.aplikasi_perpus_digital.controller.common.ModulePlaceholderController;
import com.perpustakaan.aplikasi_perpus_digital.controller.dashboard.DashboardCenterController;
import com.perpustakaan.aplikasi_perpus_digital.controller.kategori.KategoriCenterController;
import com.perpustakaan.aplikasi_perpus_digital.controller.kategori.KategoriFormDialogController;
import com.perpustakaan.aplikasi_perpus_digital.controller.layout.MainLayoutController;
import com.perpustakaan.aplikasi_perpus_digital.controller.layout.SidebarController;
import com.perpustakaan.aplikasi_perpus_digital.controller.layout.TopbarController;
import com.perpustakaan.aplikasi_perpus_digital.controller.penerbit.PenerbitCenterController;
import com.perpustakaan.aplikasi_perpus_digital.controller.penerbit.PenerbitFormDialogController;
import com.perpustakaan.aplikasi_perpus_digital.controller.petugas.PetugasCenterController;
import com.perpustakaan.aplikasi_perpus_digital.controller.petugas.PetugasFormDialogController;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AppContextTest {

    @Test
    void createsAllRegisteredControllers() {
        AppContext context = new AppContext();
        assertInstanceOf(LoginController.class, context.createController(LoginController.class));
        assertInstanceOf(MainLayoutController.class, context.createController(MainLayoutController.class));
        assertInstanceOf(SidebarController.class, context.createController(SidebarController.class));
        assertInstanceOf(TopbarController.class, context.createController(TopbarController.class));
        assertInstanceOf(DashboardCenterController.class, context.createController(DashboardCenterController.class));
        assertInstanceOf(AnggotaCenterController.class, context.createController(AnggotaCenterController.class));
        assertInstanceOf(AnggotaFormDialogController.class, context.createController(AnggotaFormDialogController.class));
        assertInstanceOf(BukuCenterController.class, context.createController(BukuCenterController.class));
        assertInstanceOf(BukuFormDialogController.class, context.createController(BukuFormDialogController.class));
        assertInstanceOf(KategoriCenterController.class, context.createController(KategoriCenterController.class));
        assertInstanceOf(KategoriFormDialogController.class, context.createController(KategoriFormDialogController.class));
        assertInstanceOf(PenerbitCenterController.class, context.createController(PenerbitCenterController.class));
        assertInstanceOf(PenerbitFormDialogController.class, context.createController(PenerbitFormDialogController.class));
        assertInstanceOf(PetugasCenterController.class, context.createController(PetugasCenterController.class));
        assertInstanceOf(PetugasFormDialogController.class, context.createController(PetugasFormDialogController.class));
        assertInstanceOf(ModulePlaceholderController.class, context.createController(ModulePlaceholderController.class));
    }

    @Test
    void everyRouteResolvesToExistingFxmlResource() {
        for (AppRoute route : AppRoute.values()) {
            assertNotNull(
                    AppContext.class.getResource(route.getFxmlPath()),
                    "Resource FXML tidak ditemukan untuk rute " + route + ": " + route.getFxmlPath()
            );
        }
    }
}
