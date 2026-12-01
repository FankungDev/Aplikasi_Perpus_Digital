package com.perpustakaan.aplikasi_perpus_digital.controller.anggota;

import com.perpustakaan.aplikasi_perpus_digital.config.ViewFactory;
import com.perpustakaan.aplikasi_perpus_digital.model.Anggota;
import com.perpustakaan.aplikasi_perpus_digital.model.AnggotaStatus;
import com.perpustakaan.aplikasi_perpus_digital.model.AnggotaSummary;
import com.perpustakaan.aplikasi_perpus_digital.service.AnggotaService;
import javafx.beans.binding.Bindings;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.net.URL;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;

/**
 * Controller halaman manajemen anggota: pencarian, filter status, tambah, ubah, aktif/nonaktif, dan hapus.
 */
public class AnggotaCenterController implements Initializable {

    private static final String DIALOG_FXML = "/com/perpustakaan/aplikasi_perpus_digital/fxml/anggota/anggota-form-dialog.fxml";
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.forLanguageTag("id-ID"));
    private static final List<String> STATUS_CLASSES = List.of("status-selesai", "status-terlambat");

    @FXML private Label lblTotalAnggota;
    @FXML private Label lblAnggotaAktif;
    @FXML private Label lblAnggotaNonaktif;
    @FXML private Label lblResultCount;
    @FXML private TextField txtSearch;
    @FXML private ComboBox<String> cmbStatusFilter;

    @FXML private TableView<Anggota> tblAnggota;
    @FXML private TableColumn<Anggota, String> colNomor;
    @FXML private TableColumn<Anggota, Anggota> colNama;
    @FXML private TableColumn<Anggota, String> colKelas;
    @FXML private TableColumn<Anggota, String> colTelepon;
    @FXML private TableColumn<Anggota, String> colTanggalDaftar;
    @FXML private TableColumn<Anggota, AnggotaStatus> colStatus;
    @FXML private TableColumn<Anggota, Anggota> colAksi;

    private final AnggotaService anggotaService;
    private final ViewFactory viewFactory;
    private final ObservableList<Anggota> tableData = FXCollections.observableArrayList();

    public AnggotaCenterController(AnggotaService anggotaService, ViewFactory viewFactory) {
        this.anggotaService = anggotaService;
        this.viewFactory = viewFactory;
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupFilters();
        setupTable();
        refreshData();
    }

    private void setupFilters() {
        cmbStatusFilter.setItems(FXCollections.observableArrayList("Semua Status", "Aktif", "Nonaktif"));
        cmbStatusFilter.getSelectionModel().selectFirst();

        txtSearch.textProperty().addListener((obs, oldVal, newVal) -> applyFilter());
        cmbStatusFilter.valueProperty().addListener((obs, oldVal, newVal) -> applyFilter());
    }

    private void setupTable() {
        tblAnggota.setFixedCellSize(54.0);
        tblAnggota.setItems(tableData);
        tblAnggota.setPlaceholder(new Label("Belum ada data anggota yang cocok."));

        colNomor.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().nomorAnggota()));
        colNomor.setCellFactory(column -> new TableCell<>() {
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

        colNama.setCellValueFactory(param -> Bindings.createObjectBinding(param::getValue));
        colNama.setCellFactory(column -> new TableCell<>() {
            private final VBox container = new VBox(2.0);
            private final Label lblNama = new Label();
            private final Label lblEmail = new Label();

            {
                lblNama.getStyleClass().add("cell-member-name");
                lblEmail.getStyleClass().add("cell-member-info");
                container.getChildren().addAll(lblNama, lblEmail);
            }

            @Override
            protected void updateItem(Anggota item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    lblNama.setText(item.nama());
                    lblEmail.setText(item.email().isBlank() ? "-" : item.email());
                    setGraphic(container);
                }
            }
        });

        colKelas.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().kelas()));
        colTelepon.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().telepon().isBlank() ? "-" : data.getValue().telepon()
        ));
        colTanggalDaftar.setCellValueFactory(data -> new SimpleStringProperty(
                DATE_FORMATTER.format(data.getValue().tanggalDaftar())
        ));

        colStatus.setCellValueFactory(data -> Bindings.createObjectBinding(() -> data.getValue().status()));
        colStatus.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(AnggotaStatus status, boolean empty) {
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
            private final Button btnEdit = new Button("Edit");
            private final Button btnToggle = new Button();
            private final Button btnHapus = new Button("Hapus");
            private final HBox actions = new HBox(6.0, btnEdit, btnToggle, btnHapus);

            {
                actions.setAlignment(Pos.CENTER_LEFT);
                btnEdit.getStyleClass().add("table-action-btn");
                btnHapus.getStyleClass().add("table-action-btn-danger");

                btnEdit.setOnAction(e -> {
                    Anggota item = getItem();
                    if (item != null) {
                        openFormDialog(item);
                    }
                });
                btnToggle.setOnAction(e -> {
                    Anggota item = getItem();
                    if (item != null) {
                        anggotaService.toggleStatus(item.id());
                        refreshData();
                    }
                });
                btnHapus.setOnAction(e -> {
                    Anggota item = getItem();
                    if (item != null) {
                        confirmAndDelete(item);
                    }
                });
            }

            @Override
            protected void updateItem(Anggota item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    btnToggle.getStyleClass().removeAll("table-action-btn-warn", "table-action-btn");
                    if (item.status() == AnggotaStatus.AKTIF) {
                        btnToggle.setText("Nonaktifkan");
                        btnToggle.getStyleClass().add("table-action-btn-warn");
                    } else {
                        btnToggle.setText("Aktifkan");
                        btnToggle.getStyleClass().add("table-action-btn");
                    }
                    setGraphic(actions);
                }
            }
        });
    }

    private void refreshData() {
        AnggotaSummary summary = anggotaService.getSummary();
        lblTotalAnggota.setText(summary.total() + " Anggota");
        lblAnggotaAktif.setText(summary.aktif() + " Aktif");
        lblAnggotaNonaktif.setText(summary.nonaktif() + " Nonaktif");
        applyFilter();
    }

    private void applyFilter() {
        String keyword = txtSearch.getText();
        AnggotaStatus statusFilter = switch (cmbStatusFilter.getValue()) {
            case "Aktif" -> AnggotaStatus.AKTIF;
            case "Nonaktif" -> AnggotaStatus.NONAKTIF;
            case null, default -> null;
        };

        List<Anggota> filtered = anggotaService.search(keyword, statusFilter);
        tableData.setAll(filtered);
        lblResultCount.setText(filtered.size() + " data ditampilkan");
    }

    @FXML
    private void handleTambahAnggota(ActionEvent event) {
        openFormDialog(null);
    }

    private void openFormDialog(Anggota anggotaToEdit) {
        ViewFactory.LoadedView loaded = viewFactory.loadFxml(DIALOG_FXML);
        AnggotaFormDialogController controller = (AnggotaFormDialogController) loaded.controller();

        Stage dialogStage = new Stage();
        dialogStage.initModality(Modality.APPLICATION_MODAL);
        if (tblAnggota.getScene() != null) {
            dialogStage.initOwner(tblAnggota.getScene().getWindow());
        }
        dialogStage.setResizable(false);
        dialogStage.setTitle(anggotaToEdit == null ? "Tambah Anggota" : "Edit Anggota");
        dialogStage.setScene(new Scene(loaded.root()));

        controller.configure(dialogStage, anggotaToEdit, this::refreshData);
        dialogStage.showAndWait();
    }

    private void confirmAndDelete(Anggota item) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Konfirmasi Hapus");
        confirm.setHeaderText("Hapus anggota " + item.nama() + "?");
        confirm.setContentText("Data anggota dengan NIS/ID " + item.nomorAnggota() + " akan dihapus dari daftar.");
        if (tblAnggota.getScene() != null) {
            confirm.initOwner(tblAnggota.getScene().getWindow());
        }

        confirm.showAndWait()
                .filter(button -> button == ButtonType.OK)
                .ifPresent(button -> {
                    anggotaService.delete(item.id());
                    refreshData();
                });
    }
}
