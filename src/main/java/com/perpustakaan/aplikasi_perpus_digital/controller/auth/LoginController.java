package com.perpustakaan.aplikasi_perpus_digital.controller.auth;

import com.perpustakaan.aplikasi_perpus_digital.config.ViewFactory;
import com.perpustakaan.aplikasi_perpus_digital.service.AuthResult;
import com.perpustakaan.aplikasi_perpus_digital.service.AuthService;
import com.perpustakaan.aplikasi_perpus_digital.ui.BouncingCirclesAnimator;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;
import javafx.scene.shape.Circle;
import javafx.scene.text.Text;

import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controller halaman login; hanya mengatur interaksi UI dan mendelegasikan autentikasi/navigasi.
 */
public class LoginController implements Initializable {

    @FXML private AnchorPane leftPane;
    @FXML private Circle circleLarge;
    @FXML private Circle circleBottomLarge;
    @FXML private Circle circleMed1;
    @FXML private Circle circleMed2;
    @FXML private Circle circleSmall1;
    @FXML private Circle circleSmall2;
    @FXML private Circle circleSmall3;
    @FXML private Circle circleSmall4;

    @FXML private Button btnClose;
    @FXML private Button btnLogin;
    @FXML private TextField txtUsername;
    @FXML private PasswordField txtPassword;
    @FXML private Text txtError;

    private final AuthService authService;
    private final ViewFactory viewFactory;
    private BouncingCirclesAnimator circlesAnimator;

    public LoginController(AuthService authService, ViewFactory viewFactory) {
        this.authService = authService;
        this.viewFactory = viewFactory;
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        clearError();
        setupBackgroundAnimation();
    }

    private void setupBackgroundAnimation() {
        circlesAnimator = new BouncingCirclesAnimator(leftPane, 393.0, 513.0)
                .addCircle(circleLarge, 0.08, 0.06)
                .addCircle(circleBottomLarge, -0.07, -0.05)
                .addCircle(circleMed1, 0.12, 0.10)
                .addCircle(circleMed2, -0.11, 0.10)
                .addCircle(circleSmall1, 0.18, -0.14)
                .addCircle(circleSmall2, -0.17, 0.16)
                .addCircle(circleSmall3, 0.20, 0.13)
                .addCircle(circleSmall4, -0.15, -0.18);
        circlesAnimator.start();
    }

    @FXML
    private void handleClose(ActionEvent event) {
        stopAnimation();
        Platform.exit();
    }

    @FXML
    private void handleLogin(ActionEvent event) {
        clearError();
        AuthResult result = authService.login(txtUsername.getText(), txtPassword.getText());
        if (!result.success()) {
            showError(result.errorMessage());
            return;
        }

        stopAnimation();
        viewFactory.showMainShell();
    }

    private void stopAnimation() {
        if (circlesAnimator != null) {
            circlesAnimator.stop();
        }
    }

    private void showError(String message) {
        if (txtError != null) {
            txtError.setText(message);
            txtError.setOpacity(1.0);
        }
    }

    private void clearError() {
        if (txtError != null) {
            txtError.setOpacity(0.0);
        }
    }
}
