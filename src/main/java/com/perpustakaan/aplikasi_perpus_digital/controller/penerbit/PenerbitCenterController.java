package com.perpustakaan.aplikasi_perpus_digital.controller.penerbit;

import com.perpustakaan.aplikasi_perpus_digital.config.ViewFactory;
import com.perpustakaan.aplikasi_perpus_digital.model.Penerbit;
import com.perpustakaan.aplikasi_perpus_digital.service.PenerbitService;
import com.perpustakaan.aplikasi_perpus_digital.ui.DialogHelper;
import com.perpustakaan.aplikasi_perpus_digital.ui.TableCellHelpers;
import javafx.beans.binding.Bindings;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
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
 * Controller halaman Manajemen Penerbit buku.
 */
public class PenerbitCenterController implements Initializable {

    private static final String DIALOG_FXML = "/com/perpustakaan/aplikasi_perpus_digital/fxml/penerbit/penerbit-form-dialog.fxml";

    @FXML private Label lblTotalPenerbit;
    @FXML private Label lblPenerbitAktif;
    @FXML private Label lblResultCount;
    @FXML private TextField txtSearch;

    @FXML private TableView<Penerbit> tblPenerbit;
    @FXML private TableColumn<Penerbit, String> colKode;
    @FXML private TableColumn<Penerbit, Penerbit> colNama;
    @FXML private TableColumn<Penerbit, String> colKota;
    @FXML private TableColumn<Penerbit, String> colTelepon;
    @FXML private TableColumn<Penerbit, String> colJumlahBuku;
    @FXML private TableColumn<Penerbit, Penerbit> colAksi;

    private final PenerbitService penerbitService;
    private final ViewFactory viewFactory;
    private final ObservableList<Penerbit> tableData = FXCollections.observableArrayList();

    public PenerbitCenterController(PenerbitService penerbitService, ViewFactory viewFactory) {
        this.penerbitService = penerbitService;
        this.viewFactory = viewFactory;
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        txtSearch.textProperty().addListener((obs, oldVal, newVal) -> applyFilter());
        setupTable();
        refreshData();
    }

    private void setupTable() {
        tblPenerbit.setFixedCellSize(54.0);
        tblPenerbit.setItems(tableData);
        tblPenerbit.setPlaceholder(new Label("Belum ada data penerbit yang cocok."));

        TableCellHelpers.setupCodeColumn(colKode, Penerbit::kode);
        TableCellHelpers.setupTwoLineColumn(colNama, Penerbit::nama, Penerbit::email);

        colKota.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().kota().isBlank() ? "-" : data.getValue().kota()
        ));
        colTelepon.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().telepon().isBlank() ? "-" : data.getValue().telepon()
        ));
        colJumlahBuku.setCellValueFactory(data -> {
            long count = penerbitService.countBooksByPublisher(data.getValue().nama());
            return new SimpleStringProperty(count + " Judul");
        });

        colAksi.setCellValueFactory(param -> Bindings.createObjectBinding(param::getValue));
        colAksi.setCellFactory(column -> new TableCell<>() {
            private final Button btnEdit = new Button("Edit");
            private final Button btnHapus = new Button("Hapus");
            private final HBox actions = new HBox(6.0, btnEdit, btnHapus);

            {
                actions.setAlignment(Pos.CENTER_LEFT);
                btnEdit.getStyleClass().add("table-action-btn");
                btnHapus.getStyleClass().add("table-action-btn-danger");

                btnEdit.setOnAction(e -> {
                    Penerbit item = getItem();
                    if (item != null) {
                        openFormDialog(item);
                    }
                });
                btnHapus.setOnAction(e -> {
                    Penerbit item = getItem();
                    if (item != null && DialogHelper.confirmDelete(
                            tblPenerbit,
                            "Hapus penerbit \"" + item.nama() + "\"?",
                            "Data penerbit dengan kode " + item.kode() + " akan dihapus dari daftar.")) {
                        penerbitService.delete(item.id());
                        refreshData();
                    }
                });
            }

            @Override
            protected void updateItem(Penerbit item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty || item == null ? null : actions);
            }
        });
    }

    private void refreshData() {
        List<Penerbit> all = penerbitService.getAll();
        long terpakai = all.stream()
                .filter(p -> penerbitService.countBooksByPublisher(p.nama()) > 0)
                .count();
        lblTotalPenerbit.setText(all.size() + " Penerbit");
        lblPenerbitAktif.setText(terpakai + " Penerbit");
        applyFilter();
    }

    private void applyFilter() {
        List<Penerbit> filtered = penerbitService.search(txtSearch.getText());
        tableData.setAll(filtered);
        lblResultCount.setText(filtered.size() + " penerbit ditampilkan");
    }

    @FXML
    private void handleTambahPenerbit(ActionEvent event) {
        openFormDialog(null);
    }

    private void openFormDialog(Penerbit penerbitToEdit) {
        DialogHelper.ModalDialog modal = DialogHelper.createModal(
                viewFactory,
                DIALOG_FXML,
                tblPenerbit,
                penerbitToEdit == null ? "Tambah Penerbit" : "Edit Penerbit"
        );
        PenerbitFormDialogController controller = (PenerbitFormDialogController) modal.controller();
        controller.configure(modal.stage(), penerbitToEdit, this::refreshData);
        modal.stage().showAndWait();
    }
}
