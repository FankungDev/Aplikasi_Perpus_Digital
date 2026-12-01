package com.perpustakaan.aplikasi_perpus_digital.controller.pengembalian;

import com.perpustakaan.aplikasi_perpus_digital.model.DetailPeminjaman;
import com.perpustakaan.aplikasi_perpus_digital.model.Peminjaman;
import com.perpustakaan.aplikasi_perpus_digital.service.PeminjamanService;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.stage.Stage;

import java.net.URL;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.ResourceBundle;

/**
 * Controller dialog pengembalian: mengisi jumlah eksemplar yang dikembalikan per buku,
 * menampilkan keterlambatan dan estimasi denda.
 */
public class PengembalianFormDialogController implements Initializable {

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.forLanguageTag("id-ID"));

    @FXML private Label lblKodeTransaksi;
    @FXML private Label lblAnggota;
    @FXML private Label lblTanggalPinjam;
    @FXML private Label lblJatuhTempo;
    @FXML private Label lblKeterlambatan;
    @FXML private Label lblDenda;
    @FXML private Label lblJumlahDipilih;
    @FXML private Label lblError;
    @FXML private TableView<BarisBuku> tblBuku;
    @FXML private TableColumn<BarisBuku, String> colKode;
    @FXML private TableColumn<BarisBuku, String> colJudul;
    @FXML private TableColumn<BarisBuku, String> colDipinjam;
    @FXML private TableColumn<BarisBuku, String> colSisa;
    @FXML private TableColumn<BarisBuku, BarisBuku> colKembalikan;

    private final PeminjamanService peminjamanService;
    private final ObservableList<BarisBuku> tabelData = FXCollections.observableArrayList();

    private Stage dialogStage;
    private Peminjaman peminjaman;
    private Runnable onSaved;

    public PengembalianFormDialogController(PeminjamanService peminjamanService) {
        this.peminjamanService = peminjamanService;
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        tblBuku.setFixedCellSize(46.0);
        tblBuku.setItems(tabelData);
        tblBuku.setPlaceholder(new Label("Tidak ada buku yang belum dikembalikan."));

        colKode.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().detail().kodeBuku()));
        colJudul.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().detail().judulBuku()));
        colDipinjam.setCellValueFactory(data -> new SimpleStringProperty(
                String.valueOf(data.getValue().detail().jumlah())));
        colSisa.setCellValueFactory(data -> new SimpleStringProperty(
                String.valueOf(data.getValue().detail().sisaBelumKembali())));

        colKembalikan.setCellValueFactory(data -> new SimpleObjectProperty<>(data.getValue()));
        colKembalikan.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(BarisBuku item, boolean empty) {
                super.updateItem(item, empty);
                setText(null);
                setGraphic(empty || item == null ? null : item.inputJumlah());
            }
        });

        hideError();
    }

    public void configure(Stage dialogStage, Peminjaman peminjaman, Runnable onSaved) {
        this.dialogStage = dialogStage;
        this.peminjaman = peminjaman;
        this.onSaved = onSaved;

        lblKodeTransaksi.setText(peminjaman.kodeTransaksi());
        lblAnggota.setText(peminjaman.namaAnggota() + " · NIS " + peminjaman.nomorAnggota()
                + " · " + peminjaman.kelasAnggota());
        lblTanggalPinjam.setText(DATE_FORMAT.format(peminjaman.tanggalPinjam()));
        lblJatuhTempo.setText(DATE_FORMAT.format(peminjaman.jatuhTempo()));

        long lateDays = peminjamanService.calculateLateDays(peminjaman);
        lblKeterlambatan.setText(lateDays > 0 ? lateDays + " hari" : "Tidak terlambat");
        lblKeterlambatan.setStyle(lateDays > 0 ? "-fx-text-fill: #DC2626; -fx-font-weight: bold;"
                : "-fx-text-fill: #16A34A; -fx-font-weight: bold;");

        tabelData.clear();
        for (DetailPeminjaman detail : peminjaman.items()) {
            if (detail.sisaBelumKembali() <= 0) {
                continue;
            }
            BarisBuku baris = new BarisBuku(detail);
            baris.jumlahKembaliProperty().addListener((obs, oldVal, newVal) -> updateDenda());
            tabelData.add(baris);
        }
        updateDenda();
    }

    private void updateDenda() {
        int totalDikembalikan = tabelData.stream().mapToInt(BarisBuku::getJumlahKembali).sum();
        int totalSisa = tabelData.stream().mapToInt(baris -> baris.detail().sisaBelumKembali()).sum();
        lblJumlahDipilih.setText(totalDikembalikan + " dari " + totalSisa + " eksemplar dikembalikan");

        NumberFormat rupiah = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"));
        rupiah.setMaximumFractionDigits(0);
        long denda = peminjaman == null ? 0 : peminjamanService.estimateFine(peminjaman, totalDikembalikan);
        lblDenda.setText("Estimasi denda: " + rupiah.format(denda));
    }

    @FXML
    private void handleProses(ActionEvent event) {
        hideError();
        try {
            if (peminjaman == null) {
                throw new IllegalArgumentException("Transaksi peminjaman tidak ditemukan");
            }

            Map<String, Integer> jumlahKembaliPerBuku = new LinkedHashMap<>();
            for (BarisBuku baris : tabelData) {
                int jumlah = baris.getJumlahKembali();
                if (jumlah <= 0) {
                    continue;
                }
                int sisa = baris.detail().sisaBelumKembali();
                if (jumlah > sisa) {
                    throw new IllegalArgumentException("Jumlah pengembalian \\\""
                            + baris.detail().judulBuku() + "\\\" melebihi sisa pinjaman ("
                            + sisa + " eksemplar)");
                }
                jumlahKembaliPerBuku.put(baris.detail().bukuId(), jumlah);
            }
            if (jumlahKembaliPerBuku.isEmpty()) {
                throw new IllegalArgumentException("Isi minimal 1 eksemplar yang akan dikembalikan");
            }

            peminjamanService.returnBooks(peminjaman.id(), jumlahKembaliPerBuku);

            if (onSaved != null) {
                onSaved.run();
            }
            closeDialog();
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        }
    }

    @FXML
    private void handleBatal(ActionEvent event) {
        closeDialog();
    }

    private void closeDialog() {
        if (dialogStage != null) {
            dialogStage.close();
        }
    }

    private void showError(String message) {
        lblError.setText(message);
        lblError.setManaged(true);
        lblError.setVisible(true);
    }

    private void hideError() {
        lblError.setManaged(false);
        lblError.setVisible(false);
    }

    /**
     * Baris tabel buku yang belum dikembalikan beserta input angka jumlah eksemplar yang dikembalikan.
     */
    public static final class BarisBuku {

        private final DetailPeminjaman detail;
        private final IntegerProperty jumlahKembali = new SimpleIntegerProperty();
        private final TextField inputJumlah;

        public BarisBuku(DetailPeminjaman detail) {
            this.detail = detail;
            jumlahKembali.set(detail.sisaBelumKembali());
            inputJumlah = new TextField(String.valueOf(jumlahKembali.get()));
            inputJumlah.setPrefWidth(78.0);
            inputJumlah.setMaxWidth(78.0);
            inputJumlah.setPrefHeight(30.0);
            inputJumlah.setAlignment(Pos.CENTER);
            inputJumlah.getStyleClass().add("input-field");
            inputJumlah.setTextFormatter(new TextFormatter<String>(change ->
                    change.getControlNewText().matches("\\d{0,4}") ? change : null));
            inputJumlah.textProperty().addListener((obs, oldVal, newVal) ->
                    jumlahKembali.set(newVal == null || newVal.isBlank() ? 0 : Integer.parseInt(newVal)));
            jumlahKembali.addListener((obs, oldVal, newVal) -> refreshInputState());
            refreshInputState();
        }

        private void refreshInputState() {
            boolean melebihiSisa = jumlahKembali.get() > detail.sisaBelumKembali();
            inputJumlah.setStyle(melebihiSisa
                    ? "-fx-border-color: #DC2626; -fx-border-width: 1.5; -fx-border-radius: 6;"
                    : "");
        }

        public DetailPeminjaman detail() {
            return detail;
        }

        public TextField inputJumlah() {
            return inputJumlah;
        }

        public IntegerProperty jumlahKembaliProperty() {
            return jumlahKembali;
        }

        public int getJumlahKembali() {
            return jumlahKembali.get();
        }
    }
}
