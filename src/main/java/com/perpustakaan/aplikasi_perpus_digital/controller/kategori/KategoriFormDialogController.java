package com.perpustakaan.aplikasi_perpus_digital.controller.kategori;

import com.perpustakaan.aplikasi_perpus_digital.model.Kategori;
import com.perpustakaan.aplikasi_perpus_digital.service.KategoriService;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

/**
 * Controller dialog modal untuk menambah atau mengubah kategori buku.
 */
public class KategoriFormDialogController {

    @FXML private Label lblFormTitle;
    @FXML private TextField txtKode;
    @FXML private TextField txtNama;
    @FXML private TextArea txtDeskripsi;
    @FXML private Label lblError;

    private final KategoriService kategoriService;
    private Stage dialogStage;
    private Kategori editingKategori;
    private Runnable onSaved;

    public KategoriFormDialogController(KategoriService kategoriService) {
        this.kategoriService = kategoriService;
    }

    public void configure(Stage dialogStage, Kategori editingKategori, Runnable onSaved) {
        this.dialogStage = dialogStage;
        this.editingKategori = editingKategori;
        this.onSaved = onSaved;

        if (editingKategori != null) {
            lblFormTitle.setText("Edit Kategori");
            txtKode.setText(editingKategori.kode());
            txtNama.setText(editingKategori.nama());
            txtDeskripsi.setText(editingKategori.deskripsi());
        } else {
            lblFormTitle.setText("Tambah Kategori Baru");
        }
    }

    @FXML
    private void handleSimpan(ActionEvent event) {
        lblError.setManaged(false);
        lblError.setVisible(false);
        try {
            if (editingKategori == null) {
                kategoriService.create(txtKode.getText(), txtNama.getText(), txtDeskripsi.getText());
            } else {
                kategoriService.update(editingKategori.id(), txtKode.getText(), txtNama.getText(), txtDeskripsi.getText());
            }

            if (onSaved != null) {
                onSaved.run();
            }
            closeDialog();
        } catch (IllegalArgumentException e) {
            lblError.setText(e.getMessage());
            lblError.setManaged(true);
            lblError.setVisible(true);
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
}
