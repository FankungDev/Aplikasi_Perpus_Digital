package com.perpustakaan.aplikasi_perpus_digital.ui;

import com.perpustakaan.aplikasi_perpus_digital.config.ViewFactory;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

/**
 * Helper terpusat untuk menampilkan dialog modal FXML dan dialog konfirmasi hapus.
 */
public final class DialogHelper {

    private DialogHelper() {
    }

    public record ModalDialog(Stage stage, Object controller) {
    }

    public static ModalDialog createModal(ViewFactory viewFactory, String fxmlPath, Node ownerNode, String title) {
        ViewFactory.LoadedView loaded = viewFactory.loadFxml(fxmlPath);
        Stage stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        Window owner = ownerNode != null && ownerNode.getScene() != null ? ownerNode.getScene().getWindow() : null;
        if (owner != null) {
            stage.initOwner(owner);
        }
        stage.setResizable(false);
        stage.setTitle(title);
        stage.setScene(new Scene(loaded.root()));
        return new ModalDialog(stage, loaded.controller());
    }

    public static boolean confirmDelete(Node ownerNode, String headerText, String contentText) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Konfirmasi Hapus");
        confirm.setHeaderText(headerText);
        confirm.setContentText(contentText);
        if (ownerNode != null && ownerNode.getScene() != null) {
            confirm.initOwner(ownerNode.getScene().getWindow());
        }
        return confirm.showAndWait().filter(btn -> btn == ButtonType.OK).isPresent();
    }
}
