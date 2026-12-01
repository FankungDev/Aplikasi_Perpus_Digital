
package com.perpustakaan.aplikasi_perpus_digital.config;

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
import com.perpustakaan.aplikasi_perpus_digital.controller.peminjaman.PeminjamanCenterController;
import com.perpustakaan.aplikasi_perpus_digital.controller.peminjaman.PeminjamanFormDialogController;
import com.perpustakaan.aplikasi_perpus_digital.controller.penerbit.PenerbitCenterController;
import com.perpustakaan.aplikasi_perpus_digital.controller.penerbit.PenerbitFormDialogController;
import com.perpustakaan.aplikasi_perpus_digital.controller.pengembalian.PengembalianCenterController;
import com.perpustakaan.aplikasi_perpus_digital.controller.pengembalian.PengembalianFormDialogController;
import com.perpustakaan.aplikasi_perpus_digital.controller.petugas.PetugasCenterController;
import com.perpustakaan.aplikasi_perpus_digital.controller.petugas.PetugasFormDialogController;

import com.perpustakaan.aplikasi_perpus_digital.repository.AnggotaRepository;
import com.perpustakaan.aplikasi_perpus_digital.repository.BukuRepository;
import com.perpustakaan.aplikasi_perpus_digital.repository.DashboardRepository;
import com.perpustakaan.aplikasi_perpus_digital.repository.KategoriRepository;
import com.perpustakaan.aplikasi_perpus_digital.repository.PenerbitRepository;
import com.perpustakaan.aplikasi_perpus_digital.repository.PetugasRepository;
import com.perpustakaan.aplikasi_perpus_digital.repository.PeminjamanRepository;
import com.perpustakaan.aplikasi_perpus_digital.repository.TransaksiRepository;

import com.perpustakaan.aplikasi_perpus_digital.repository.impl.InMemoryAnggotaRepository;
import com.perpustakaan.aplikasi_perpus_digital.repository.impl.InMemoryBukuRepository;
import com.perpustakaan.aplikasi_perpus_digital.repository.impl.InMemoryDashboardRepository;
import com.perpustakaan.aplikasi_perpus_digital.repository.impl.InMemoryKategoriRepository;
import com.perpustakaan.aplikasi_perpus_digital.repository.impl.InMemoryPenerbitRepository;
import com.perpustakaan.aplikasi_perpus_digital.repository.impl.InMemoryPetugasRepository;
import com.perpustakaan.aplikasi_perpus_digital.repository.impl.InMemoryPeminjamanRepository;
import com.perpustakaan.aplikasi_perpus_digital.repository.impl.InMemoryTransaksiRepository;

import com.perpustakaan.aplikasi_perpus_digital.service.AnggotaService;
import com.perpustakaan.aplikasi_perpus_digital.service.AuthService;
import com.perpustakaan.aplikasi_perpus_digital.service.BukuService;
import com.perpustakaan.aplikasi_perpus_digital.service.DashboardService;
import com.perpustakaan.aplikasi_perpus_digital.service.KategoriService;
import com.perpustakaan.aplikasi_perpus_digital.service.PeminjamanService;
import com.perpustakaan.aplikasi_perpus_digital.service.PenerbitService;
import com.perpustakaan.aplikasi_perpus_digital.service.PetugasService;

import com.perpustakaan.aplikasi_perpus_digital.service.impl.AnggotaServiceImpl;
import com.perpustakaan.aplikasi_perpus_digital.service.impl.AuthServiceImpl;
import com.perpustakaan.aplikasi_perpus_digital.service.impl.BukuServiceImpl;
import com.perpustakaan.aplikasi_perpus_digital.service.impl.DashboardServiceImpl;
import com.perpustakaan.aplikasi_perpus_digital.service.impl.KategoriServiceImpl;
import com.perpustakaan.aplikasi_perpus_digital.service.impl.PeminjamanServiceImpl;
import com.perpustakaan.aplikasi_perpus_digital.service.impl.PenerbitServiceImpl;
import com.perpustakaan.aplikasi_perpus_digital.service.impl.PetugasServiceImpl;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Composition root aplikasi yang merangkai repository,
 * service, session, dan controller factory.
 */
public class AppContext {

    private final SessionManager sessionManager;
    private final AuthService authService;
    private final DashboardService dashboardService;
    private final AnggotaService anggotaService;
    private final BukuService bukuService;
    private final KategoriService kategoriService;
    private final PenerbitService penerbitService;
    private final PetugasService petugasService;
    private final PeminjamanService peminjamanService;
    private final ViewFactory viewFactory;

    private final Map<Class<?>, Supplier<Object>> controllerFactories =
            new HashMap<>();

    public AppContext() {

        // SESSION
        this.sessionManager = new SessionManager();

        // REPOSITORY
        PetugasRepository petugasRepository =
                new InMemoryPetugasRepository();

        AnggotaRepository anggotaRepository =
                new InMemoryAnggotaRepository();

        BukuRepository bukuRepository =
                new InMemoryBukuRepository();

        KategoriRepository kategoriRepository =
                new InMemoryKategoriRepository();

        PenerbitRepository penerbitRepository =
                new InMemoryPenerbitRepository();

        PeminjamanRepository peminjamanRepository =
                new InMemoryPeminjamanRepository();

        TransaksiRepository transaksiRepository =
                new InMemoryTransaksiRepository(peminjamanRepository);

        // DASHBOARD REPOSITORY
        DashboardRepository dashboardRepository =
                new InMemoryDashboardRepository(
                        anggotaRepository,
                        bukuRepository,
                        peminjamanRepository
                );

        // SERVICE
        this.authService =
                new AuthServiceImpl(petugasRepository, sessionManager);

        this.anggotaService =
                new AnggotaServiceImpl(anggotaRepository);

        this.bukuService =
                new BukuServiceImpl(bukuRepository);

        this.kategoriService =
                new KategoriServiceImpl(kategoriRepository, bukuRepository);

        this.penerbitService =
                new PenerbitServiceImpl(penerbitRepository, bukuRepository);

        this.petugasService =
                new PetugasServiceImpl(petugasRepository, sessionManager);

        this.peminjamanService =
                new PeminjamanServiceImpl(
                        peminjamanRepository,
                        anggotaRepository,
                        bukuRepository,
                        sessionManager
                );

        this.dashboardService =
                new DashboardServiceImpl(
                        dashboardRepository,
                        transaksiRepository
                );

        // VIEW FACTORY
        this.viewFactory = new ViewFactory(this::createController);

        // REGISTER CONTROLLERS
        registerControllers();
    }

    private void registerControllers() {

        controllerFactories.put(
                LoginController.class,
                () -> new LoginController(authService, viewFactory)
        );

        controllerFactories.put(
                MainLayoutController.class,
                () -> new MainLayoutController(viewFactory, authService)
        );

        controllerFactories.put(
                SidebarController.class,
                SidebarController::new
        );

        controllerFactories.put(
                TopbarController.class,
                () -> new TopbarController(sessionManager)
        );

        controllerFactories.put(
                DashboardCenterController.class,
                () -> new DashboardCenterController(
                        dashboardService,
                        sessionManager
                )
        );

        controllerFactories.put(
                AnggotaCenterController.class,
                () -> new AnggotaCenterController(
                        anggotaService,
                        viewFactory
                )
        );

        controllerFactories.put(
                AnggotaFormDialogController.class,
                () -> new AnggotaFormDialogController(anggotaService)
        );

        controllerFactories.put(
                BukuCenterController.class,
                () -> new BukuCenterController(
                        bukuService,
                        viewFactory
                )
        );

        controllerFactories.put(
                BukuFormDialogController.class,
                () -> new BukuFormDialogController(bukuService)
        );

        controllerFactories.put(
                KategoriCenterController.class,
                () -> new KategoriCenterController(
                        kategoriService,
                        viewFactory
                )
        );

        controllerFactories.put(
                KategoriFormDialogController.class,
                () -> new KategoriFormDialogController(kategoriService)
        );

        controllerFactories.put(
                PenerbitCenterController.class,
                () -> new PenerbitCenterController(
                        penerbitService,
                        viewFactory
                )
        );

        controllerFactories.put(
                PenerbitFormDialogController.class,
                () -> new PenerbitFormDialogController(penerbitService)
        );

        controllerFactories.put(
                PetugasCenterController.class,
                () -> new PetugasCenterController(
                        petugasService,
                        viewFactory
                )
        );

        controllerFactories.put(
                PetugasFormDialogController.class,
                () -> new PetugasFormDialogController(petugasService)
        );

        controllerFactories.put(
                PeminjamanCenterController.class,
                () -> new PeminjamanCenterController(
                        peminjamanService,
                        viewFactory
                )
        );

        controllerFactories.put(
                PeminjamanFormDialogController.class,
                () -> new PeminjamanFormDialogController(
                        peminjamanService,
                        anggotaService,
                        bukuService
                )
        );

        controllerFactories.put(
                PengembalianCenterController.class,
                () -> new PengembalianCenterController(
                        peminjamanService,
                        viewFactory
                )
        );

        controllerFactories.put(
                PengembalianFormDialogController.class,
                () -> new PengembalianFormDialogController(peminjamanService)
        );

        controllerFactories.put(
                ModulePlaceholderController.class,
                ModulePlaceholderController::new
        );
    }

    public Object createController(Class<?> controllerClass) {

        Supplier<Object> factory =
                controllerFactories.get(controllerClass);

        if (factory != null) {
            return factory.get();
        }

        try {
            return controllerClass
                    .getDeclaredConstructor()
                    .newInstance();

        } catch (Exception e) {
            throw new IllegalStateException(
                    "Gagal membuat controller: "
                            + controllerClass.getName(),
                    e
            );
        }
    }

    // GETTERS

    public SessionManager getSessionManager() {
        return sessionManager;
    }

    public AuthService getAuthService() {
        return authService;
    }

    public DashboardService getDashboardService() {
        return dashboardService;
    }

    public AnggotaService getAnggotaService() {
        return anggotaService;
    }

    public BukuService getBukuService() {
        return bukuService;
    }

    public KategoriService getKategoriService() {
        return kategoriService;
    }

    public PenerbitService getPenerbitService() {
        return penerbitService;
    }

    public PetugasService getPetugasService() {
        return petugasService;
    }

    public PeminjamanService getPeminjamanService() {
        return peminjamanService;
    }

    public ViewFactory getViewFactory() {
        return viewFactory;
    }
}
