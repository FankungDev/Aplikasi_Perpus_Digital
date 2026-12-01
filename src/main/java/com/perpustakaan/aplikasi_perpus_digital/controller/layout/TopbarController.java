package com.perpustakaan.aplikasi_perpus_digital.controller.layout;

import com.perpustakaan.aplikasi_perpus_digital.config.AppRoute;
import com.perpustakaan.aplikasi_perpus_digital.config.SessionManager;
import com.perpustakaan.aplikasi_perpus_digital.model.Petugas;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.util.Duration;

import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.ResourceBundle;

/**
 * Controller header atas yang menampilkan breadcrumb rute aktif, tanggal & jam real-time, serta info akun login.
 */
public class TopbarController implements Initializable {

    private static final Locale ID_LOCALE = Locale.forLanguageTag("id-ID");
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("EEEE, dd MMM yyyy", ID_LOCALE);
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss", ID_LOCALE);

    @FXML private Label lblBreadcrumbSection;
    @FXML private Label lblBreadcrumbPage;
    @FXML private Label lblCurrentDate;
    @FXML private Label lblCurrentTime;
    @FXML private Label lblAvatarInitials;
    @FXML private Label lblUserName;
    @FXML private Label lblUserRole;

    private final SessionManager sessionManager;
    private Timeline clockTimeline;

    public TopbarController(SessionManager sessionManager) {
        this.sessionManager = sessionManager;
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        populateUserProfile();
        updateDateTime(LocalDateTime.now());
        startClock();
    }

    public void updateRoute(AppRoute route) {
        if (route == null) {
            return;
        }
        if (lblBreadcrumbSection != null) {
            lblBreadcrumbSection.setText(route.getSection());
        }
        if (lblBreadcrumbPage != null) {
            lblBreadcrumbPage.setText(route.getTitle());
        }
    }

    public void stopClock() {
        if (clockTimeline != null) {
            clockTimeline.stop();
            clockTimeline = null;
        }
    }

    private void populateUserProfile() {
        String nama = sessionManager.getCurrentUser()
                .map(Petugas::namaLengkap)
                .filter(s -> !s.isBlank())
                .orElse("Petugas");
        String role = sessionManager.getCurrentUser()
                .map(Petugas::role)
                .filter(s -> !s.isBlank())
                .orElse("Staff Perpustakaan");

        if (lblUserName != null) {
            lblUserName.setText(nama);
        }
        if (lblUserRole != null) {
            lblUserRole.setText(role);
        }
        if (lblAvatarInitials != null) {
            lblAvatarInitials.setText(extractInitials(nama));
        }
    }

    private void startClock() {
        stopClock();
        clockTimeline = new Timeline(new KeyFrame(Duration.seconds(1), e -> updateDateTime(LocalDateTime.now())));
        clockTimeline.setCycleCount(Animation.INDEFINITE);
        clockTimeline.play();
    }

    private void updateDateTime(LocalDateTime now) {
        if (lblCurrentDate != null) {
            lblCurrentDate.setText(formatDate(now));
        }
        if (lblCurrentTime != null) {
            lblCurrentTime.setText(formatTime(now));
        }
    }

    public static String formatDate(LocalDateTime dateTime) {
        return DATE_FORMATTER.format(dateTime);
    }

    public static String formatTime(LocalDateTime dateTime) {
        return TIME_FORMATTER.format(dateTime);
    }

    public static String extractInitials(String fullName) {
        if (fullName == null || fullName.isBlank()) {
            return "PT";
        }
        String baseName = fullName.split(",")[0].trim();
        String[] parts = baseName.split("\\s+");
        if (parts.length == 1) {
            return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase(Locale.ROOT);
        }
        char first = parts[0].charAt(0);
        char second = parts[1].charAt(0);
        return ("" + first + second).toUpperCase(Locale.ROOT);
    }
}
