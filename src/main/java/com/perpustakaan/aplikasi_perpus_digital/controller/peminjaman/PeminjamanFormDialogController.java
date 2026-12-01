package com.perpustakaan.aplikasi_perpus_digital.controller.peminjaman;

import com.perpustakaan.aplikasi_perpus_digital.model.Anggota;
import com.perpustakaan.aplikasi_perpus_digital.model.AnggotaStatus;
import com.perpustakaan.aplikasi_perpus_digital.model.Buku;
import com.perpustakaan.aplikasi_perpus_digital.service.AnggotaService;
import com.perpustakaan.aplikasi_perpus_digital.service.BukuService;
import com.perpustakaan.aplikasi_perpus_digital.service.PeminjamanService;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.control.cell.CheckBoxTableCell;
import javafx.stage.Stage;

import java.net.URL;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.ResourceBundle;

/**
 * Controller dialog peminjaman baru: memilih anggota, lama pinjam, buku, dan jumlah eksemplar yang dipinjam.
 */
public class PeminjamanFormDialogController implements Initializable {

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.forLanguageTag("id-ID"));
    private static final List<Integer> LAMA_PINJAM_OPTIONS = List.of(3, 7, 14, 21, 30);

    @FXML private ComboBox<Anggota> cmbAnggota;
    @FXML private ComboBox<Integer> cmbLamaPinjam;
    @FXML private Label lblJatuhTempo;
    @FXML private TextField txtCariBuku;
    @FXML private Label lblJumlahDipilih;
    @FXML private TableView<BarisBuku> tblBuku;
    @FXML private TableColumn<BarisBuku, Boolean> colPilih;
    @FXML private TableColumn<BarisBuku, String> colKode;
    @FXML private TableColumn<BarisBuku, String> colJudul;
    @FXML private TableColumn<BarisBuku, String> colKategori;
    @FXML private TableColumn<BarisBuku, String> colStok;
    @FXML private TableColumn<BarisBuku, BarisBuku> colJumlah;
    @FXML private Label lblError;

    private final PeminjamanService peminjamanService;
    private final AnggotaService anggotaService;
    private final BukuService bukuService;

    private final List<BarisBuku> semuaBuku = new ArrayList<>();
    private final ObservableList<BarisBuku> tampilBuku = FXCollections.observableArrayList();
    private Stage dialogStage;
    private Runnable onSaved;

    public PeminjamanFormDialogController(
            PeminjamanService peminjamanService,
            AnggotaService anggotaService,
            BukuService bukuService
    ) {
        this.peminjamanService = peminjamanService;
        this.anggotaService = anggotaService;
        this.bukuService = bukuService;
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupAnggota();
        setupLamaPinjam();
        setupTabelBuku();
        hideError();
    }

    public void configure(Stage dialogStage, Runnable onSaved) {
        this.dialogStage = dialogStage;
        this.onSaved = onSaved;
    }

    private void setupAnggota() {
        List<Anggota> anggotaAktif = anggotaService.getAll().stream()
                .filter(a -> a.status() == AnggotaStatus.AKTIF)
                .toList();
        cmbAnggota.setItems(FXCollections.observableArrayList(anggotaAktif));
        cmbAnggota.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(Anggota item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : anggotaLabel(item));
            }
        });
        cmbAnggota.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Anggota item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "Pilih anggota peminjam" : anggotaLabel(item));
            }
        });
        if (!anggotaAktif.isEmpty()) {
            cmbAnggota.getSelectionModel().selectFirst();
        }
    }

    private String anggotaLabel(Anggota anggota) {
        return anggota.nama() + " · " + anggota.nomorAnggota() + " · " + anggota.kelas();
    }

    private void setupLamaPinjam() {
        cmbLamaPinjam.setItems(FXCollections.observableArrayList(LAMA_PINJAM_OPTIONS));
        cmbLamaPinjam.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item + " hari");
            }
        });
        cmbLamaPinjam.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item + " hari");
            }
        });
        cmbLamaPinjam.getSelectionModel().select(Integer.valueOf(7));
        cmbLamaPinjam.valueProperty().addListener((obs, oldVal, newVal) -> updateJatuhTempo());
        updateJatuhTempo();
    }

    private void updateJatuhTempo() {
        Integer lama = cmbLamaPinjam.getValue();
        if (lama == null) {
            lblJatuhTempo.setText("Jatuh tempo: -");
            return;
        }
        lblJatuhTempo.setText("Jatuh tempo: "
                + DATE_FORMAT.format(peminjamanService.currentDate().plusDays(lama)));
    }

    private void setupTabelBuku() {
        tblBuku.setEditable(true);
        tblBuku.setFixedCellSize(46.0);
        tblBuku.setItems(tampilBuku);
        tblBuku.setPlaceholder(new Label("Tidak ada buku tersedia yang cocok."));

        colPilih.setCellValueFactory(data -> data.getValue().dipilihProperty());
        colPilih.setCellFactory(CheckBoxTableCell.forTableColumn(colPilih));
        colPilih.setEditable(true);

        colKode.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().buku().kodeBuku()));
        colJudul.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().buku().judul()));
        colKategori.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().buku().kategori()));
        colStok.setCellValueFactory(data -> new SimpleStringProperty(
                String.valueOf(data.getValue().buku().jumlahTersedia())));

        colJumlah.setCellValueFactory(data -> new SimpleObjectProperty<>(data.getValue()));
        colJumlah.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(BarisBuku item, boolean empty) {
                super.updateItem(item, empty);
                setText(null);
                setGraphic(empty || item == null ? null : item.inputJumlah());
            }
        });

        semuaBuku.clear();
        for (Buku buku : bukuService.getAll()) {
            if (buku.jumlahTersedia() > 0) {
                BarisBuku baris = new BarisBuku(buku);
                baris.dipilihProperty().addListener((obs, oldVal, newVal) -> updateJumlahDipilih());
                baris.jumlahProperty().addListener((obs, oldVal, newVal) -> updateJumlahDipilih());
                semuaBuku.add(baris);
            }
        }

        txtCariBuku.textProperty().addListener((obs, oldVal, newVal) -> applyBukuFilter());
        applyBukuFilter();
    }

    private void applyBukuFilter() {
        String query = txtCariBuku.getText() == null
                ? ""
                : txtCariBuku.getText().trim().toLowerCase(Locale.ROOT);
        List<BarisBuku> filtered = semuaBuku.stream()
                .filter(baris -> query.isEmpty()
                        || baris.buku().judul().toLowerCase(Locale.ROOT).contains(query)
                        || baris.buku().kodeBuku().toLowerCase(Locale.ROOT).contains(query)
                        || baris.buku().penulis().toLowerCase(Locale.ROOT).contains(query))
                .toList();
        tampilBuku.setAll(filtered);
        updateJumlahDipilih();
    }

    private void updateJumlahDipilih() {
        List<BarisBuku> terpilih = semuaBuku.stream().filter(BarisBuku::isDipilih).toList();
        int totalEksemplar = terpilih.stream().mapToInt(BarisBuku::getJumlah).sum();
        lblJumlahDipilih.setText(terpilih.size() + " buku · " + totalEksemplar + " eksemplar");
    }

    @FXML
    private void handleSimpan(ActionEvent event) {
        hideError();
        try {
            Anggota anggota = cmbAnggota.getValue();
            if (anggota == null) {
                throw new IllegalArgumentException("Pilih anggota peminjam terlebih dahulu");
            }
            Integer lamaPinjam = cmbLamaPinjam.getValue();
            if (lamaPinjam == null) {
                throw new IllegalArgumentException("Pilih lama peminjaman");
            }

            Map<String, Integer> jumlahPerBuku = new LinkedHashMap<>();
            for (BarisBuku baris : semuaBuku) {
                if (!baris.isDipilih()) {
                    continue;
                }
                int jumlah = baris.getJumlah();
                if (jumlah < 1) {
                    throw new IllegalArgumentException("Jumlah pinjam \\\""
                            + baris.buku().judul() + "\\\" minimal 1 eksemplar");
                }
                if (jumlah > baris.buku().jumlahTersedia()) {
                    throw new IllegalArgumentException("Stok buku \\\""
                            + baris.buku().judul() + "\\\" hanya "
                            + baris.buku().jumlahTersedia() + " eksemplar");
                }
                jumlahPerBuku.put(baris.buku().id(), jumlah);
            }
            if (jumlahPerBuku.isEmpty()) {
                throw new IllegalArgumentException("Pilih minimal 1 buku untuk dipinjam");
            }

            peminjamanService.createLoan(anggota.id(), jumlahPerBuku, lamaPinjam);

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

    @FXML
    private void handlePilihSemua(ActionEvent event) {
        boolean semuaTerpilih = semuaBuku.stream()
                .filter(baris -> tampilBuku.contains(baris))
                .allMatch(BarisBuku::isDipilih);
        boolean target = !semuaTerpilih;
        tampilBuku.stream()
                .filter(baris -> baris.isDipilih() != target)
                .toList()
                .forEach(baris -> baris.dipilihProperty().set(target));
        updateJumlahDipilih();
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
     * Baris tabel buku dengan status pilih dan input angka jumlah eksemplar yang akan dipinjam.
     */
    public static final class BarisBuku {

        private final Buku buku;
        private final BooleanProperty dipilih = new SimpleBooleanProperty(false);
        private final IntegerProperty jumlah = new SimpleIntegerProperty(1);
        private final TextField inputJumlah = new TextField("1");

        public BarisBuku(Buku buku) {
            this.buku = buku;
            inputJumlah.setPrefWidth(66.0);
            inputJumlah.setMaxWidth(66.0);
            inputJumlah.setPrefHeight(30.0);
            inputJumlah.setAlignment(Pos.CENTER);
            inputJumlah.getStyleClass().add("input-field");
            inputJumlah.setTextFormatter(new TextFormatter<String>(change ->
                    change.getControlNewText().matches("\\d{0,4}") ? change : null));
            inputJumlah.textProperty().addListener((obs, oldVal, newVal) ->
                    jumlah.set(newVal == null || newVal.isBlank() ? 0 : Integer.parseInt(newVal)));
            jumlah.addListener((obs, oldVal, newVal) -> refreshInputState());
            dipilih.addListener((obs, oldVal, newVal) -> {
                if (Boolean.TRUE.equals(newVal) && jumlah.get() < 1) {
                    inputJumlah.setText("1");
                }
                refreshInputState();
            });
            refreshInputState();
        }

        private void refreshInputState() {
            boolean aktif = isDipilih();
            inputJumlah.setDisable(!aktif);
            boolean melebihiStok = aktif && jumlah.get() > buku.jumlahTersedia();
            inputJumlah.setStyle(melebihiStok
                    ? "-fx-border-color: #DC2626; -fx-border-width: 1.5; -fx-border-radius: 6;"
                    : "");
        }

        public Buku buku() {
            return buku;
        }

        public TextField inputJumlah() {
            return inputJumlah;
        }

        public BooleanProperty dipilihProperty() {
            return dipilih;
        }

        public IntegerProperty jumlahProperty() {
            return jumlah;
        }

        public boolean isDipilih() {
            return dipilih.get();
        }

        public int getJumlah() {
            return jumlah.get();
        }
    }
}
