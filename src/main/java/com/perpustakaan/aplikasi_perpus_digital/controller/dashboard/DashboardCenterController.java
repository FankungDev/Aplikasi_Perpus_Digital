package com.perpustakaan.aplikasi_perpus_digital.controller.dashboard;

import com.perpustakaan.aplikasi_perpus_digital.config.AppRoute;
import com.perpustakaan.aplikasi_perpus_digital.config.SessionManager;
import com.perpustakaan.aplikasi_perpus_digital.controller.common.RouteAware;
import com.perpustakaan.aplikasi_perpus_digital.model.DashboardSummary;
import com.perpustakaan.aplikasi_perpus_digital.model.Petugas;
import com.perpustakaan.aplikasi_perpus_digital.model.TransaksiItem;
import com.perpustakaan.aplikasi_perpus_digital.model.TransaksiStatus;
import com.perpustakaan.aplikasi_perpus_digital.service.DashboardService;
import javafx.beans.binding.Bindings;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.layout.VBox;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;
import java.util.function.Consumer;

/**
 * Controller halaman dashboard utama; mengambil data melalui DashboardService dan SessionManager.
 */
public class DashboardCenterController implements Initializable, RouteAware {

    private static final List<String> STATUS_CLASSES = List.of(
            "status-aktif", "status-sebagian", "status-terlambat", "status-selesai"
    );

    @FXML private Label lblGreeting;
    @FXML private Label lblTotalKoleksi;
    @FXML private Label lblSubKoleksi;
    @FXML private ProgressBar progKoleksi;

    @FXML private Label lblTotalAnggota;
    @FXML private Label lblSubAnggota;
    @FXML private ProgressBar progAnggota;

    @FXML private Label lblPinjamAktif;
    @FXML private Label lblSubPinjamAktif;
    @FXML private ProgressBar progPinjamAktif;

    @FXML private Label lblBukuTerlambat;
    @FXML private Label lblSubTerlambat;
    @FXML private ProgressBar progTerlambat;

    @FXML private TableView<TransaksiItem> tblTransaksi;
    @FXML private TableColumn<TransaksiItem, String> colKode;
    @FXML private TableColumn<TransaksiItem, TransaksiItem> colAnggota;
    @FXML private TableColumn<TransaksiItem, String> colTglPinjam;
    @FXML private TableColumn<TransaksiItem, String> colJatuhTempo;
    @FXML private TableColumn<TransaksiItem, String> colProgres;
    @FXML private TableColumn<TransaksiItem, TransaksiStatus> colStatus;

    private final DashboardService dashboardService;
    private final SessionManager sessionManager;
    private final ObservableList<TransaksiItem> transaksiData = FXCollections.observableArrayList();
    private Consumer<AppRoute> navigator;

    public DashboardCenterController(DashboardService dashboardService, SessionManager sessionManager) {
        this.dashboardService = dashboardService;
        this.sessionManager = sessionManager;
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupTableColumns();
        refreshDashboard();
    }

    @Override
    public void onRouteEntered(AppRoute route, Consumer<AppRoute> navigator) {
        this.navigator = navigator;
    }

    private void refreshDashboard() {
        String namaPetugas = sessionManager.getCurrentUser()
                .map(Petugas::namaLengkap)
                .orElse("Petugas");
        if (lblGreeting != null) {
            lblGreeting.setText("Selamat Datang, " + namaPetugas);
        }

        DashboardSummary summary = dashboardService.getSummary();
        lblTotalKoleksi.setText(summary.totalJudulBuku() + " Judul");
        lblSubKoleksi.setText(summary.bukuTersedia() + " tersedia dari " + summary.totalEksemplar() + " eksemplar");
        progKoleksi.setProgress(summary.rasioKetersediaanBuku());

        lblTotalAnggota.setText(summary.totalAnggota() + " Anggota");
        lblSubAnggota.setText(summary.anggotaAktif() + " aktif · " + summary.anggotaNonaktif() + " nonaktif");
        progAnggota.setProgress(summary.rasioAnggotaAktif());

        lblPinjamAktif.setText(summary.pinjamanAktif() + " Transaksi");
        lblSubPinjamAktif.setText(summary.eksemplarBelumKembali() + " eksemplar belum kembali");
        progPinjamAktif.setProgress(summary.rasioPinjamanAktif());

        lblBukuTerlambat.setText(summary.bukuTerlambat() + " Buku");
        lblSubTerlambat.setText("Dari " + summary.transaksiTerlambat() + " transaksi melewati tempo");
        progTerlambat.setProgress(summary.rasioTerlambat());

        transaksiData.setAll(dashboardService.getRecentTransactions());
    }

    private void setupTableColumns() {
        if (tblTransaksi == null) {
            return;
        }

        tblTransaksi.setFixedCellSize(54.0);
        tblTransaksi.setItems(transaksiData);

        colKode.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().kode()));
        colKode.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                getStyleClass().remove("cell-kode");
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item);
                    getStyleClass().add("cell-kode");
                }
            }
        });

        colAnggota.setCellValueFactory(param -> Bindings.createObjectBinding(param::getValue));
        colAnggota.setCellFactory(column -> new TableCell<>() {
            private final VBox container = new VBox(2.0);
            private final Label lblNama = new Label();
            private final Label lblSub = new Label();

            {
                lblNama.getStyleClass().add("cell-member-name");
                lblSub.getStyleClass().add("cell-member-info");
                container.getChildren().addAll(lblNama, lblSub);
            }

            @Override
            protected void updateItem(TransaksiItem item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    lblNama.setText(item.namaAnggota());
                    lblSub.setText(item.infoAnggota());
                    setGraphic(container);
                }
            }
        });

        colTglPinjam.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().tanggalPinjam()));
        colJatuhTempo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().jatuhTempo()));
        colProgres.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().progresKembali()));

        colStatus.setCellValueFactory(data -> Bindings.createObjectBinding(() -> data.getValue().status()));
        colStatus.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(TransaksiStatus status, boolean empty) {
                super.updateItem(status, empty);
                getStyleClass().removeAll(STATUS_CLASSES);
                if (empty || status == null) {
                    setText(null);
                } else {
                    setText(status.getDisplayText());
                    getStyleClass().add(status.getStyleClass());
                }
            }
        });

        tblTransaksi.setRowFactory(tv -> {
            TableRow<TransaksiItem> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (!row.isEmpty() && event.getClickCount() == 2) {
                    navigate(AppRoute.PEMINJAMAN);
                }
            });
            return row;
        });
    }

    @FXML
    private void handleProsesPengembalian(ActionEvent event) {
        navigate(AppRoute.PENGEMBALIAN);
    }

    @FXML
    private void handlePeminjamanBaru(ActionEvent event) {
        navigate(AppRoute.PEMINJAMAN);
    }

    @FXML
    private void handleLihatSemua(ActionEvent event) {
        navigate(AppRoute.LAPORAN_PEMINJAMAN);
    }

    private void navigate(AppRoute route) {
        if (navigator != null) {
            navigator.accept(route);
        }
    }
}
