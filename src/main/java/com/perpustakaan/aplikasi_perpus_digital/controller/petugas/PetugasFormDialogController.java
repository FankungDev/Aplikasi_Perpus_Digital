package com.perpustakaan.aplikasi_perpus_digital.controller.petugas;

import com.perpustakaan.aplikasi_perpus_digital.model.Petugas;
import com.perpustakaan.aplikasi_perpus_digital.service.PetugasService;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controller dialog modal untuk menambah atau mengubah akun petugas.
 */
public class PetugasFormDialogController implements Initializable {

    @FXML private Label lblFormTitle;
    @FXML private TextField txtNamaLengkap;
    @FXML private TextField txtUsername;
    @FXML private ComboBox<String> cmbStatus;
    @FXML private ComboBox<String> cmbRole;
    @FXML private Label lblPasswordTitle;
    @FXML private PasswordField txtPassword;
    @FXML private Label lblError;

    private final PetugasService petugasService;
    private Stage dialogStage;
    private Petugas editingPetugas;
    private Runnable onSaved;

    public PetugasFormDialogController(PetugasService petugasService) {
        this.petugasService = petugasService;
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        cmbStatus.setItems(FXCollections.observableArrayList("Aktif", "Nonaktif"));
        cmbStatus.setValue("Aktif");

        cmbRole.setItems(FXCollections.observableArrayList("Administrator", "Pustakawan", "Staf Sirkulasi"));
        cmbRole.setValue("Pustakawan");
    }

    public void configure(Stage dialogStage, Petugas editingPetugas, Runnable onSaved) {
        this.dialogStage = dialogStage;
        this.editingPetugas = editingPetugas;
        this.onSaved = onSaved;

        if (editingPetugas != null) {
            lblFormTitle.setText("Edit Akun Petugas");
            txtNamaLengkap.setText(editingPetugas.namaLengkap());
            txtUsername.setText(editingPetugas.username());
            cmbRole.setValue(editingPetugas.role());
            cmbStatus.setValue(editingPetugas.aktif() ? "Aktif" : "Nonaktif");
            lblPasswordTitle.setText("Password Baru (kosongkan jika tidak diubah)");
            txtPassword.setPromptText("Biarkan kosong untuk mempertahankan password lama");
        } else {
            lblFormTitle.setText("Tambah Petugas Baru");
            lblPasswordTitle.setText("Password *");
            txtPassword.setPromptText("Minimal 4 karakter");
        }
    }

    @FXML
    private void handleSimpan(ActionEvent event) {
        lblError.setManaged(false);
        lblError.setVisible(false);
        boolean aktif = "Aktif".equals(cmbStatus.getValue());
        String role = cmbRole.getEditor() != null && !cmbRole.getEditor().getText().isBlank()
                ? cmbRole.getEditor().getText()
                : cmbRole.getValue();

        try {
            if (editingPetugas == null) {
                petugasService.create(
                        txtUsername.getText(),
                        txtNamaLengkap.getText(),
                        role,
                        txtPassword.getText(),
                        aktif
                );
            } else {
                petugasService.update(
                        editingPetugas.id(),
                        txtUsername.getText(),
                        txtNamaLengkap.getText(),
                        role,
                        txtPassword.getText(),
                        aktif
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
