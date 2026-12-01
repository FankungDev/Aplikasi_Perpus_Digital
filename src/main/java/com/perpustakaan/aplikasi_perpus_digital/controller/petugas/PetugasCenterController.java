package com.perpustakaan.aplikasi_perpus_digital.controller.petugas;

import com.perpustakaan.aplikasi_perpus_digital.config.ViewFactory;
import com.perpustakaan.aplikasi_perpus_digital.model.Petugas;
import com.perpustakaan.aplikasi_perpus_digital.model.PetugasSummary;
import com.perpustakaan.aplikasi_perpus_digital.service.PetugasService;
import com.perpustakaan.aplikasi_perpus_digital.ui.DialogHelper;
import com.perpustakaan.aplikasi_perpus_digital.ui.TableCellHelpers;
import javafx.beans.binding.Bindings;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

/**
 * Controller halaman Manajemen Petugas perpustakaan.
 */
public class PetugasCenterController implements Initializable {

    private static final String DIALOG_FXML = "/com/perpustakaan/aplikasi_perpus_digital/fxml/petugas/petugas-form-dialog.fxml";
    private static final List<String> STATUS_CLASSES = List.of("status-selesai", "status-terlambat");

    @FXML private Label lblTotalPetugas;
    @FXML private Label lblPetugasAktif;
    @FXML private Label lblPetugasNonaktif;
    @FXML private Label lblFeedback;
    @FXML private Label lblResultCount;
    @FXML private TextField txtSearch;
    @FXML private ComboBox<String> cmbStatusFilter;

    @FXML private TableView<Petugas> tblPetugas;
    @FXML private TableColumn<Petugas, String> colId;
    @FXML private TableColumn<Petugas, Petugas> colNama;
    @FXML private TableColumn<Petugas, String> colRole;
    @FXML private TableColumn<Petugas, Boolean> colStatus;
    @FXML private TableColumn<Petugas, Petugas> colAksi;

    private final PetugasService petugasService;
    private final ViewFactory viewFactory;
    private final ObservableList<Petugas> tableData = FXCollections.observableArrayList();

    public PetugasCenterController(PetugasService petugasService, ViewFactory viewFactory) {
        this.petugasService = petugasService;
        this.viewFactory = viewFactory;
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        cmbStatusFilter.setItems(FXCollections.observableArrayList("Semua Status", "Aktif", "Nonaktif"));
        cmbStatusFilter.getSelectionModel().selectFirst();

        txtSearch.textProperty().addListener((obs, oldVal, newVal) -> applyFilter());
        cmbStatusFilter.valueProperty().addListener((obs, oldVal, newVal) -> applyFilter());

        setupTable();
        refreshData();
    }

    private void setupTable() {
        tblPetugas.setFixedCellSize(54.0);
        tblPetugas.setItems(tableData);
        tblPetugas.setPlaceholder(new Label("Belum ada akun petugas yang cocok."));

        TableCellHelpers.setupCodeColumn(colId, Petugas::id);
        TableCellHelpers.setupTwoLineColumn(colNama, Petugas::namaLengkap, p -> "@" + p.username());
        colRole.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().role()));

        colStatus.setCellValueFactory(data -> new SimpleBooleanProperty(data.getValue().aktif()));
        colStatus.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(Boolean aktif, boolean empty) {
                super.updateItem(aktif, empty);
                getStyleClass().removeAll(STATUS_CLASSES);
                if (empty || aktif == null) {
                    setText(null);
                } else if (aktif) {
                    setText("● Aktif");
                    getStyleClass().add("status-selesai");
                } else {
                    setText("● Nonaktif");
                    getStyleClass().add("status-terlambat");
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
                    Petugas item = getItem();
                    if (item != null) {
                        clearFeedback();
                        openFormDialog(item);
                    }
                });
                btnToggle.setOnAction(e -> {
                    Petugas item = getItem();
                    if (item != null) {
                        handleToggle(item);
                    }
                });
                btnHapus.setOnAction(e -> {
                    Petugas item = getItem();
                    if (item != null) {
                        handleDelete(item);
                    }
                });
            }

            @Override
            protected void updateItem(Petugas item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    btnToggle.getStyleClass().removeAll("table-action-btn-warn", "table-action-btn");
                    if (item.aktif()) {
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

    private void handleToggle(Petugas item) {
        clearFeedback();
        try {
            petugasService.toggleStatus(item.id());
            refreshData();
        } catch (IllegalArgumentException ex) {
            showFeedback(ex.getMessage());
        }
    }

    private void handleDelete(Petugas item) {
        clearFeedback();
        if (!DialogHelper.confirmDelete(
                tblPetugas,
                "Hapus akun petugas \"" + item.namaLengkap() + "\"?",
                "Akun @" + item.username() + " akan dihapus dari sistem.")) {
            return;
        }
        try {
            petugasService.delete(item.id());
            refreshData();
        } catch (IllegalArgumentException ex) {
            showFeedback(ex.getMessage());
        }
    }

    private void refreshData() {
        PetugasSummary summary = petugasService.getSummary();
        lblTotalPetugas.setText(summary.total() + " Petugas");
        lblPetugasAktif.setText(summary.aktif() + " Aktif");
        lblPetugasNonaktif.setText(summary.nonaktif() + " Nonaktif");
        applyFilter();
    }

    private void applyFilter() {
        Boolean aktifFilter = switch (cmbStatusFilter.getValue()) {
            case "Aktif" -> Boolean.TRUE;
            case "Nonaktif" -> Boolean.FALSE;
            case null, default -> null;
        };

        List<Petugas> filtered = petugasService.search(txtSearch.getText(), aktifFilter);
        tableData.setAll(filtered);
        lblResultCount.setText(filtered.size() + " petugas ditampilkan");
    }

    @FXML
    private void handleTambahPetugas(ActionEvent event) {
        clearFeedback();
        openFormDialog(null);
    }

    private void openFormDialog(Petugas petugasToEdit) {
        DialogHelper.ModalDialog modal = DialogHelper.createModal(
                viewFactory,
                DIALOG_FXML,
                tblPetugas,
                petugasToEdit == null ? "Tambah Petugas" : "Edit Petugas"
        );
        PetugasFormDialogController controller = (PetugasFormDialogController) modal.controller();
        controller.configure(modal.stage(), petugasToEdit, this::refreshData);
        modal.stage().showAndWait();
    }

    private void showFeedback(String message) {
        lblFeedback.setText(message);
        lblFeedback.setManaged(true);
        lblFeedback.setVisible(true);
    }

    private void clearFeedback() {
        lblFeedback.setManaged(false);
        lblFeedback.setVisible(false);
    }
}
