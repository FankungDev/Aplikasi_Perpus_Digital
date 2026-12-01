package com.perpustakaan.aplikasi_perpus_digital.controller.peminjaman;

import com.perpustakaan.aplikasi_perpus_digital.config.ViewFactory;
import com.perpustakaan.aplikasi_perpus_digital.model.Peminjaman;
import com.perpustakaan.aplikasi_perpus_digital.model.PeminjamanSummary;
import com.perpustakaan.aplikasi_perpus_digital.model.TransaksiStatus;
import com.perpustakaan.aplikasi_perpus_digital.service.PeminjamanService;
import com.perpustakaan.aplikasi_perpus_digital.ui.DialogHelper;
import com.perpustakaan.aplikasi_perpus_digital.ui.TableCellHelpers;
import javafx.beans.binding.Bindings;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.net.URL;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;

/**
 * Controller halaman Peminjaman: ringkasan sirkulasi, pencarian transaksi, dan pencatatan peminjaman baru.
 */
public class PeminjamanCenterController implements Initializable {

    private static final String DIALOG_FXML =
            "/com/perpustakaan/aplikasi_perpus_digital/fxml/peminjaman/peminjaman-form-dialog.fxml";
    private static final String ALL_STATUS = "Semua Status";
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.forLanguageTag("id-ID"));
    private static final List<String> STATUS_CLASSES = List.of(
            "status-aktif", "status-sebagian", "status-terlambat", "status-selesai"
    );

    @FXML private Label lblTotalTransaksi;
    @FXML private Label lblTransaksiAktif;
    @FXML private Label lblBukuBelumKembali;
    @FXML private Label lblTerlambat;
    @FXML private Label lblResultCount;
    @FXML private TextField txtSearch;
    @FXML private ComboBox<String> cmbStatusFilter;

    @FXML private TableView<Peminjaman> tblPeminjaman;
    @FXML private TableColumn<Peminjaman, String> colKode;
    @FXML private TableColumn<Peminjaman, Peminjaman> colAnggota;
    @FXML private TableColumn<Peminjaman, Peminjaman> colBuku;
    @FXML private TableColumn<Peminjaman, String> colTanggalPinjam;
    @FXML private TableColumn<Peminjaman, String> colJatuhTempo;
    @FXML private TableColumn<Peminjaman, TransaksiStatus> colStatus;

    private final PeminjamanService peminjamanService;
    private final ViewFactory viewFactory;
    private final ObservableList<Peminjaman> tableData = FXCollections.observableArrayList();

    public PeminjamanCenterController(PeminjamanService peminjamanService, ViewFactory viewFactory) {
        this.peminjamanService = peminjamanService;
        this.viewFactory = viewFactory;
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupFilters();
        setupTable();
        refreshData();
    }

    private void setupFilters() {
        cmbStatusFilter.setItems(FXCollections.observableArrayList(
                ALL_STATUS, "Aktif", "Sebagian Kembali", "Terlambat", "Selesai"
        ));
        cmbStatusFilter.getSelectionModel().selectFirst();

        txtSearch.textProperty().addListener((obs, oldVal, newVal) -> applyFilter());
        cmbStatusFilter.valueProperty().addListener((obs, oldVal, newVal) -> applyFilter());
    }

    private void setupTable() {
        tblPeminjaman.setFixedCellSize(54.0);
        tblPeminjaman.setItems(tableData);
        tblPeminjaman.setPlaceholder(new Label("Belum ada transaksi peminjaman yang cocok."));

        TableCellHelpers.setupCodeColumn(colKode, Peminjaman::kodeTransaksi);
        TableCellHelpers.setupTwoLineColumn(
                colAnggota,
                Peminjaman::namaAnggota,
                p -> "NIS " + p.nomorAnggota() + " · " + p.kelasAnggota()
        );
        TableCellHelpers.setupTwoLineColumn(
                colBuku,
                Peminjaman::ringkasanBuku,
                Peminjaman::progresText
        );

        colTanggalPinjam.setCellValueFactory(data ->
                new SimpleStringProperty(DATE_FORMAT.format(data.getValue().tanggalPinjam())));
        colJatuhTempo.setCellValueFactory(data ->
                new SimpleStringProperty(DATE_FORMAT.format(data.getValue().jatuhTempo())));

        colStatus.setCellValueFactory(data ->
                Bindings.createObjectBinding(() -> data.getValue().statusOn(peminjamanService.currentDate())));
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
    }

    private void refreshData() {
        PeminjamanSummary summary = peminjamanService.getSummary();
        lblTotalTransaksi.setText(summary.totalTransaksi() + " Transaksi");
        lblTransaksiAktif.setText(summary.transaksiAktif() + " Berjalan");
        lblBukuBelumKembali.setText(summary.bukuBelumKembali() + " Buku");
        lblTerlambat.setText(summary.transaksiTerlambat() + " Transaksi");
        applyFilter();
    }

    private void applyFilter() {
        TransaksiStatus statusFilter = switch (String.valueOf(cmbStatusFilter.getValue())) {
            case "Aktif" -> TransaksiStatus.AKTIF;
            case "Sebagian Kembali" -> TransaksiStatus.SEBAGIAN_KEMBALI;
            case "Terlambat" -> TransaksiStatus.TERLAMBAT;
            case "Selesai" -> TransaksiStatus.SELESAI;
            default -> null;
        };

        List<Peminjaman> filtered = peminjamanService.search(txtSearch.getText(), statusFilter);
        tableData.setAll(filtered);
        lblResultCount.setText(filtered.size() + " transaksi ditampilkan");
    }

    @FXML
    private void handlePeminjamanBaru(ActionEvent event) {
        DialogHelper.ModalDialog dialog = DialogHelper.createModal(
                viewFactory, DIALOG_FXML, tblPeminjaman, "Peminjaman Buku Baru"
        );
        PeminjamanFormDialogController controller = (PeminjamanFormDialogController) dialog.controller();
        controller.configure(dialog.stage(), this::refreshData);
        dialog.stage().showAndWait();
    }
}
