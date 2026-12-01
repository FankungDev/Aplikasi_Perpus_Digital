package com.perpustakaan.aplikasi_perpus_digital.controller.pengembalian;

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
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;

import java.net.URL;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;

/**
 * Controller halaman Pengembalian: daftar transaksi yang belum selesai dan proses pengembalian buku.
 */
public class PengembalianCenterController implements Initializable {

    private static final String DIALOG_FXML =
            "/com/perpustakaan/aplikasi_perpus_digital/fxml/pengembalian/pengembalian-form-dialog.fxml";
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.forLanguageTag("id-ID"));
    private static final List<String> STATUS_CLASSES = List.of(
            "status-aktif", "status-sebagian", "status-terlambat", "status-selesai"
    );

    @FXML private Label lblTransaksiBerjalan;
    @FXML private Label lblBukuBelumKembali;
    @FXML private Label lblTransaksiTerlambat;
    @FXML private Label lblBukuTerlambat;
    @FXML private Label lblResultCount;
    @FXML private TextField txtSearch;

    @FXML private TableView<Peminjaman> tblPengembalian;
    @FXML private TableColumn<Peminjaman, String> colKode;
    @FXML private TableColumn<Peminjaman, Peminjaman> colAnggota;
    @FXML private TableColumn<Peminjaman, Peminjaman> colBuku;
    @FXML private TableColumn<Peminjaman, String> colJatuhTempo;
    @FXML private TableColumn<Peminjaman, String> colKeterlambatan;
    @FXML private TableColumn<Peminjaman, TransaksiStatus> colStatus;
    @FXML private TableColumn<Peminjaman, Peminjaman> colAksi;

    private final PeminjamanService peminjamanService;
    private final ViewFactory viewFactory;
    private final ObservableList<Peminjaman> tableData = FXCollections.observableArrayList();

    public PengembalianCenterController(PeminjamanService peminjamanService, ViewFactory viewFactory) {
        this.peminjamanService = peminjamanService;
        this.viewFactory = viewFactory;
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupTable();
        txtSearch.textProperty().addListener((obs, oldVal, newVal) -> applyFilter());
        refreshData();
    }

    private void setupTable() {
        tblPengembalian.setFixedCellSize(54.0);
        tblPengembalian.setItems(tableData);
        tblPengembalian.setPlaceholder(new Label("Tidak ada transaksi yang menunggu pengembalian."));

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

        colJatuhTempo.setCellValueFactory(data ->
                new SimpleStringProperty(DATE_FORMAT.format(data.getValue().jatuhTempo())));

        colKeterlambatan.setCellValueFactory(data -> {
            long lateDays = peminjamanService.calculateLateDays(data.getValue());
            return new SimpleStringProperty(lateDays > 0 ? lateDays + " hari" : "-");
        });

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

        colAksi.setCellValueFactory(param -> Bindings.createObjectBinding(param::getValue));
        colAksi.setCellFactory(column -> new TableCell<>() {
            private final Button btnProses = new Button("Kembalikan");
            private final HBox actions = new HBox(btnProses);

            {
                btnProses.getStyleClass().add("table-action-btn-warn");
                btnProses.setOnAction(e -> {
                    Peminjaman item = getItem();
                    if (item != null) {
                        openReturnDialog(item);
                    }
                });
            }

            @Override
            protected void updateItem(Peminjaman item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty || item == null ? null : actions);
            }
        });
    }

    private void refreshData() {
        PeminjamanSummary summary = peminjamanService.getSummary();
        lblTransaksiBerjalan.setText(summary.transaksiAktif() + " Transaksi");
        lblBukuBelumKembali.setText(summary.bukuBelumKembali() + " Buku");
        lblTransaksiTerlambat.setText(summary.transaksiTerlambat() + " Transaksi");
        lblBukuTerlambat.setText(summary.bukuTerlambat() + " Buku");
        applyFilter();
    }

    private void applyFilter() {
        List<Peminjaman> filtered = peminjamanService.getOpenTransactions(txtSearch.getText());
        tableData.setAll(filtered);
        lblResultCount.setText(filtered.size() + " transaksi menunggu pengembalian");
    }

    @FXML
    private void handleRefresh(ActionEvent event) {
        refreshData();
    }

    private void openReturnDialog(Peminjaman peminjaman) {
        DialogHelper.ModalDialog dialog = DialogHelper.createModal(
                viewFactory, DIALOG_FXML, tblPengembalian, "Proses Pengembalian Buku"
        );
        PengembalianFormDialogController controller = (PengembalianFormDialogController) dialog.controller();
        controller.configure(dialog.stage(), peminjaman, this::refreshData);
        dialog.stage().showAndWait();
    }
}
