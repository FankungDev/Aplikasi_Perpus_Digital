package com.perpustakaan.aplikasi_perpus_digital.controller.penerbit;

import com.perpustakaan.aplikasi_perpus_digital.model.Penerbit;
import com.perpustakaan.aplikasi_perpus_digital.service.PenerbitService;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

/**
 * Controller dialog modal untuk menambah atau mengubah data penerbit buku.
 */
public class PenerbitFormDialogController {

    @FXML private Label lblFormTitle;
    @FXML private TextField txtKode;
    @FXML private TextField txtNama;
    @FXML private TextField txtKota;
    @FXML private TextField txtTelepon;
    @FXML private TextField txtEmail;
    @FXML private Label lblError;

    private final PenerbitService penerbitService;
    private Stage dialogStage;
    private Penerbit editingPenerbit;
    private Runnable onSaved;

    public PenerbitFormDialogController(PenerbitService penerbitService) {
        this.penerbitService = penerbitService;
    }

    public void configure(Stage dialogStage, Penerbit editingPenerbit, Runnable onSaved) {
        this.dialogStage = dialogStage;
        this.editingPenerbit = editingPenerbit;
        this.onSaved = onSaved;

        if (editingPenerbit != null) {
            lblFormTitle.setText("Edit Data Penerbit");
            txtKode.setText(editingPenerbit.kode());
            txtNama.setText(editingPenerbit.nama());
            txtKota.setText(editingPenerbit.kota());
            txtTelepon.setText(editingPenerbit.telepon());
            txtEmail.setText(editingPenerbit.email());
        } else {
            lblFormTitle.setText("Tambah Penerbit Baru");
        }
    }

    @FXML
    private void handleSimpan(ActionEvent event) {
        lblError.setManaged(false);
        lblError.setVisible(false);
        try {
            if (editingPenerbit == null) {
                penerbitService.create(
                        txtKode.getText(),
                        txtNama.getText(),
                        txtKota.getText(),
                        txtTelepon.getText(),
                        txtEmail.getText()
                );
            } else {
                penerbitService.update(
                        editingPenerbit.id(),
                        txtKode.getText(),
                        txtNama.getText(),
                        txtKota.getText(),
                        txtTelepon.getText(),
                        txtEmail.getText()
                );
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
