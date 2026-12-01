package com.perpustakaan.aplikasi_perpus_digital.controller.kategori;

import com.perpustakaan.aplikasi_perpus_digital.config.ViewFactory;
import com.perpustakaan.aplikasi_perpus_digital.model.Kategori;
import com.perpustakaan.aplikasi_perpus_digital.service.KategoriService;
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
 * Controller halaman Manajemen Kategori buku.
 */
public class KategoriCenterController implements Initializable {

    private static final String DIALOG_FXML = "/com/perpustakaan/aplikasi_perpus_digital/fxml/kategori/kategori-form-dialog.fxml";

    @FXML private Label lblTotalKategori;
    @FXML private Label lblKategoriTerpakai;
    @FXML private Label lblResultCount;
    @FXML private TextField txtSearch;

    @FXML private TableView<Kategori> tblKategori;
    @FXML private TableColumn<Kategori, String> colKode;
    @FXML private TableColumn<Kategori, Kategori> colNama;
    @FXML private TableColumn<Kategori, String> colJumlahBuku;
    @FXML private TableColumn<Kategori, Kategori> colAksi;

    private final KategoriService kategoriService;
    private final ViewFactory viewFactory;
    private final ObservableList<Kategori> tableData = FXCollections.observableArrayList();

    public KategoriCenterController(KategoriService kategoriService, ViewFactory viewFactory) {
        this.kategoriService = kategoriService;
        this.viewFactory = viewFactory;
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        txtSearch.textProperty().addListener((obs, oldVal, newVal) -> applyFilter());
        setupTable();
        refreshData();
    }

    private void setupTable() {
        tblKategori.setFixedCellSize(54.0);
        tblKategori.setItems(tableData);
        tblKategori.setPlaceholder(new Label("Belum ada kategori yang cocok."));

        TableCellHelpers.setupCodeColumn(colKode, Kategori::kode);
        TableCellHelpers.setupTwoLineColumn(colNama, Kategori::nama, Kategori::deskripsi);

        colJumlahBuku.setCellValueFactory(data -> {
            long count = kategoriService.countBooksInCategory(data.getValue().nama());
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
                    Kategori item = getItem();
                    if (item != null) {
                        openFormDialog(item);
                    }
                });
                btnHapus.setOnAction(e -> {
                    Kategori item = getItem();
                    if (item != null && DialogHelper.confirmDelete(
                            tblKategori,
                            "Hapus kategori \"" + item.nama() + "\"?",
                            "Kategori dengan kode " + item.kode() + " akan dihapus dari daftar.")) {
                        kategoriService.delete(item.id());
                        refreshData();
                    }
                });
            }

            @Override
            protected void updateItem(Kategori item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty || item == null ? null : actions);
            }
        });
    }

    private void refreshData() {
        List<Kategori> all = kategoriService.getAll();
        long terpakai = all.stream()
                .filter(k -> kategoriService.countBooksInCategory(k.nama()) > 0)
                .count();
        lblTotalKategori.setText(all.size() + " Kategori");
        lblKategoriTerpakai.setText(terpakai + " Kategori");
        applyFilter();
    }

    private void applyFilter() {
        List<Kategori> filtered = kategoriService.search(txtSearch.getText());
        tableData.setAll(filtered);
        lblResultCount.setText(filtered.size() + " kategori ditampilkan");
    }

    @FXML
    private void handleTambahKategori(ActionEvent event) {
        openFormDialog(null);
    }

    private void openFormDialog(Kategori kategoriToEdit) {
        DialogHelper.ModalDialog modal = DialogHelper.createModal(
                viewFactory,
                DIALOG_FXML,
                tblKategori,
                kategoriToEdit == null ? "Tambah Kategori" : "Edit Kategori"
        );
        KategoriFormDialogController controller = (KategoriFormDialogController) modal.controller();
        controller.configure(modal.stage(), kategoriToEdit, this::refreshData);
        modal.stage().showAndWait();
    }
}
