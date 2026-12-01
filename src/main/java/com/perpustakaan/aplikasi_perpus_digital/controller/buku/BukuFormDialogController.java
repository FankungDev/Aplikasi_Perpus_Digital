package com.perpustakaan.aplikasi_perpus_digital.controller.buku;

import com.perpustakaan.aplikasi_perpus_digital.model.Buku;
import com.perpustakaan.aplikasi_perpus_digital.service.BukuService;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

/**
 * Controller dialog modal untuk menambah atau mengubah data buku.
 */
public class BukuFormDialogController {

    @FXML private Label lblFormTitle;
    @FXML private TextField txtKodeBuku;
    @FXML private TextField txtIsbn;
    @FXML private TextField txtJudul;
    @FXML private TextField txtPenulis;
    @FXML private TextField txtKategori;
    @FXML private TextField txtPenerbit;
    @FXML private TextField txtTahunTerbit;
    @FXML private TextField txtRak;
    @FXML private TextField txtJumlahTotal;
    @FXML private TextField txtJumlahTersedia;
    @FXML private Label lblError;

    private final BukuService bukuService;
    private Stage dialogStage;
    private Buku editingBuku;
    private Runnable onSaved;

    public BukuFormDialogController(BukuService bukuService) {
        this.bukuService = bukuService;
    }

    public void configure(Stage dialogStage, Buku editingBuku, Runnable onSaved) {
        this.dialogStage = dialogStage;
        this.editingBuku = editingBuku;
        this.onSaved = onSaved;

        if (editingBuku != null) {
            lblFormTitle.setText("Edit Data Buku");
            txtKodeBuku.setText(editingBuku.kodeBuku());
            txtIsbn.setText(editingBuku.isbn());
            txtJudul.setText(editingBuku.judul());
            txtPenulis.setText(editingBuku.penulis());
            txtKategori.setText(editingBuku.kategori());
            txtPenerbit.setText(editingBuku.penerbit());
            txtTahunTerbit.setText(String.valueOf(editingBuku.tahunTerbit()));
            txtRak.setText(editingBuku.rak());
            txtJumlahTotal.setText(String.valueOf(editingBuku.jumlahTotal()));
            txtJumlahTersedia.setText(String.valueOf(editingBuku.jumlahTersedia()));
        } else {
            lblFormTitle.setText("Tambah Buku Baru");
        }
    }

    @FXML
    private void handleSimpan(ActionEvent event) {
        hideError();
        try {
            int tahunTerbit = parseInteger(txtTahunTerbit.getText(), "Tahun terbit harus berupa angka");
            int jumlahTotal = parseInteger(txtJumlahTotal.getText(), "Jumlah total harus berupa angka");
            int jumlahTersedia = parseInteger(txtJumlahTersedia.getText(), "Jumlah tersedia harus berupa angka");

            if (editingBuku == null) {
                bukuService.create(
                        txtKodeBuku.getText(),
                        txtIsbn.getText(),
                        txtJudul.getText(),
                        txtPenulis.getText(),
                        txtPenerbit.getText(),
                        txtKategori.getText(),
                        tahunTerbit,
                        txtRak.getText(),
                        jumlahTotal,
                        jumlahTersedia
                );
            } else {
                bukuService.update(
                        editingBuku.id(),
                        txtKodeBuku.getText(),
                        txtIsbn.getText(),
                        txtJudul.getText(),
                        txtPenulis.getText(),
                        txtPenerbit.getText(),
                        txtKategori.getText(),
                        tahunTerbit,
                        txtRak.getText(),
                        jumlahTotal,
                        jumlahTersedia
                );
            }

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

    private int parseInteger(String value, String errorMessage) {
        String trimmed = value == null ? "" : value.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException(errorMessage);
        }
        try {
            return Integer.parseInt(trimmed);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(errorMessage);
        }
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
}
