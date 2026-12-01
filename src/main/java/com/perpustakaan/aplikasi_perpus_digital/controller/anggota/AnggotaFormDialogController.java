package com.perpustakaan.aplikasi_perpus_digital.controller.anggota;

import com.perpustakaan.aplikasi_perpus_digital.model.Anggota;
import com.perpustakaan.aplikasi_perpus_digital.model.AnggotaStatus;
import com.perpustakaan.aplikasi_perpus_digital.service.AnggotaService;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controller dialog modal untuk menambah atau mengubah data anggota.
 */
public class AnggotaFormDialogController implements Initializable {

    @FXML private Label lblFormTitle;
    @FXML private TextField txtNomorAnggota;
    @FXML private TextField txtNama;
    @FXML private TextField txtKelas;
    @FXML private ComboBox<AnggotaStatus> cmbStatus;
    @FXML private TextField txtTelepon;
    @FXML private TextField txtEmail;
    @FXML private Label lblError;

    private final AnggotaService anggotaService;
    private Stage dialogStage;
    private Anggota editingAnggota;
    private Runnable onSaved;

    public AnggotaFormDialogController(AnggotaService anggotaService) {
        this.anggotaService = anggotaService;
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        cmbStatus.setItems(FXCollections.observableArrayList(AnggotaStatus.AKTIF, AnggotaStatus.NONAKTIF));
        cmbStatus.setCellFactory(list -> createStatusCell());
        cmbStatus.setButtonCell(createStatusCell());
        cmbStatus.setValue(AnggotaStatus.AKTIF);
    }

    public void configure(Stage dialogStage, Anggota editingAnggota, Runnable onSaved) {
        this.dialogStage = dialogStage;
        this.editingAnggota = editingAnggota;
        this.onSaved = onSaved;

        if (editingAnggota != null) {
            lblFormTitle.setText("Edit Data Anggota");
            txtNomorAnggota.setText(editingAnggota.nomorAnggota());
            txtNama.setText(editingAnggota.nama());
            txtKelas.setText(editingAnggota.kelas());
            txtTelepon.setText(editingAnggota.telepon());
            txtEmail.setText(editingAnggota.email());
            cmbStatus.setValue(editingAnggota.status());
        } else {
            lblFormTitle.setText("Tambah Anggota Baru");
            cmbStatus.setValue(AnggotaStatus.AKTIF);
        }
    }

    @FXML
    private void handleSimpan(ActionEvent event) {
        hideError();
        try {
            if (editingAnggota == null) {
                anggotaService.create(
                        txtNomorAnggota.getText(),
                        txtNama.getText(),
                        txtKelas.getText(),
                        txtTelepon.getText(),
                        txtEmail.getText(),
                        cmbStatus.getValue()
                );
            } else {
                anggotaService.update(
                        editingAnggota.id(),
                        txtNomorAnggota.getText(),
                        txtNama.getText(),
                        txtKelas.getText(),
                        txtTelepon.getText(),
                        txtEmail.getText(),
                        cmbStatus.getValue()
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

    private ListCell<AnggotaStatus> createStatusCell() {
        return new ListCell<>() {
            @Override
            protected void updateItem(AnggotaStatus item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item == AnggotaStatus.AKTIF ? "Aktif" : "Nonaktif");
                }
            }
        };
    }
}
