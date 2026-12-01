module com.perpustakaan.aplikasi_perpus_digital {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.web;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires net.synedra.validatorfx;
    requires org.kordamp.ikonli.javafx;
    requires org.kordamp.bootstrapfx.core;
    requires eu.hansolo.tilesfx;
    requires com.almasb.fxgl.all;

    exports com.perpustakaan.aplikasi_perpus_digital;
    exports com.perpustakaan.aplikasi_perpus_digital.config;
    exports com.perpustakaan.aplikasi_perpus_digital.model;
    exports com.perpustakaan.aplikasi_perpus_digital.repository;
    exports com.perpustakaan.aplikasi_perpus_digital.repository.impl;
    exports com.perpustakaan.aplikasi_perpus_digital.service;
    exports com.perpustakaan.aplikasi_perpus_digital.service.impl;
    exports com.perpustakaan.aplikasi_perpus_digital.ui;
    exports com.perpustakaan.aplikasi_perpus_digital.controller.anggota;
    exports com.perpustakaan.aplikasi_perpus_digital.controller.auth;
    exports com.perpustakaan.aplikasi_perpus_digital.controller.buku;
    exports com.perpustakaan.aplikasi_perpus_digital.controller.common;
    exports com.perpustakaan.aplikasi_perpus_digital.controller.dashboard;
    exports com.perpustakaan.aplikasi_perpus_digital.controller.kategori;
    exports com.perpustakaan.aplikasi_perpus_digital.controller.layout;
    exports com.perpustakaan.aplikasi_perpus_digital.controller.peminjaman;
    exports com.perpustakaan.aplikasi_perpus_digital.controller.penerbit;
    exports com.perpustakaan.aplikasi_perpus_digital.controller.pengembalian;
    exports com.perpustakaan.aplikasi_perpus_digital.controller.petugas;

    opens com.perpustakaan.aplikasi_perpus_digital to javafx.fxml;
    opens com.perpustakaan.aplikasi_perpus_digital.controller.anggota to javafx.fxml;
    opens com.perpustakaan.aplikasi_perpus_digital.controller.auth to javafx.fxml;
    opens com.perpustakaan.aplikasi_perpus_digital.controller.buku to javafx.fxml;
    opens com.perpustakaan.aplikasi_perpus_digital.controller.common to javafx.fxml;
    opens com.perpustakaan.aplikasi_perpus_digital.controller.dashboard to javafx.fxml;
    opens com.perpustakaan.aplikasi_perpus_digital.controller.kategori to javafx.fxml;
    opens com.perpustakaan.aplikasi_perpus_digital.controller.layout to javafx.fxml;
    opens com.perpustakaan.aplikasi_perpus_digital.controller.peminjaman to javafx.fxml;
    opens com.perpustakaan.aplikasi_perpus_digital.controller.penerbit to javafx.fxml;
    opens com.perpustakaan.aplikasi_perpus_digital.controller.pengembalian to javafx.fxml;
    opens com.perpustakaan.aplikasi_perpus_digital.controller.petugas to javafx.fxml;
}
