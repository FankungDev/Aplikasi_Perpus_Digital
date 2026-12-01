package com.perpustakaan.aplikasi_perpus_digital.controller.buku;

import com.perpustakaan.aplikasi_perpus_digital.config.ViewFactory;
import com.perpustakaan.aplikasi_perpus_digital.model.Buku;
import com.perpustakaan.aplikasi_perpus_digital.model.BukuStatus;
import com.perpustakaan.aplikasi_perpus_digital.model.BukuSummary;
import com.perpustakaan.aplikasi_perpus_digital.service.BukuService;
import javafx.beans.binding.Bindings;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

/**
 * Controller halaman Manajemen Buku: pencarian, filter kategori & status, tambah, edit, dan hapus buku.
 */
public class BukuCenterController implements Initializable {

    private static final String DIALOG_FXML = "/com/perpustakaan/aplikasi_perpus_digital/fxml/buku/buku-form-dialog.fxml";
    private static final String ALL_CATEGORIES = "Semua Kategori";
    private static final List<String> STATUS_CLASSES = List.of("status-selesai", "status-sebagian", "status-terlambat");
    private static final double COVER_WIDTH = 36.0;
    private static final double COVER_HEIGHT = 46.0;
    private static final String[] COVER_GRADIENTS = {
            "linear-gradient(to bottom right, #1E3A8A, #3B82F6)",
            "linear-gradient(to bottom right, #0F766E, #14B8A6)",
            "linear-gradient(to bottom right, #7C2D12, #EA580C)",
            "linear-gradient(to bottom right, #6B21A8, #A855F7)",
            "linear-gradient(to bottom right, #9F1239, #F43F5E)",
            "linear-gradient(to bottom right, #166534, #22C55E)",
            "linear-gradient(to bottom right, #B45309, #F59E0B)",
            "linear-gradient(to bottom right, #1E3A8A, #6366F1)"
    };

    @FXML private Label lblTotalJudul;
    @FXML private Label lblTotalEksemplar;
    @FXML private Label lblTersedia;
    @FXML private Label lblDipinjam;
    @FXML private Label lblResultCount;
    @FXML private TextField txtSearch;
    @FXML private ComboBox<String> cmbKategoriFilter;
    @FXML private ComboBox<String> cmbStatusFilter;

    @FXML private TableView<Buku> tblBuku;
    @FXML private TableColumn<Buku, Buku> colCover;
    @FXML private TableColumn<Buku, String> colKode;
    @FXML private TableColumn<Buku, Buku> colJudul;
    @FXML private TableColumn<Buku, String> colKategori;
    @FXML private TableColumn<Buku, String> colPenerbit;
    @FXML private TableColumn<Buku, String> colRak;
    @FXML private TableColumn<Buku, String> colStok;
    @FXML private TableColumn<Buku, BukuStatus> colStatus;
    @FXML private TableColumn<Buku, Buku> colAksi;

    private final BukuService bukuService;
    private final ViewFactory viewFactory;
    private final ObservableList<Buku> tableData = FXCollections.observableArrayList();
    private boolean updatingFilters;

    public BukuCenterController(BukuService bukuService, ViewFactory viewFactory) {
        this.bukuService = bukuService;
        this.viewFactory = viewFactory;
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupFilters();
        setupTable();
        refreshData();
    }

    private void setupFilters() {
        cmbStatusFilter.setItems(FXCollections.observableArrayList(
                "Semua Status", "Tersedia", "Stok Menipis", "Habis"
        ));
        cmbStatusFilter.getSelectionModel().selectFirst();

        txtSearch.textProperty().addListener((obs, oldVal, newVal) -> applyFilter());
        cmbKategoriFilter.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (!updatingFilters) {
                applyFilter();
            }
        });
        cmbStatusFilter.valueProperty().addListener((obs, oldVal, newVal) -> applyFilter());
    }

    private void setupTable() {
        tblBuku.setFixedCellSize(54.0);
        tblBuku.setItems(tableData);
        tblBuku.setPlaceholder(new Label("Belum ada data buku yang cocok."));

        colCover.setCellValueFactory(param -> Bindings.createObjectBinding(param::getValue));
        colCover.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(Buku item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty || item == null ? null : buildCover(item));
            }
        });

        colKode.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().kodeBuku()));
        colKode.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                getStyleClass().remove("cell-kode");
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item);
                    getStyleClass().add("cell-kode");
                }
            }
        });

        colJudul.setCellValueFactory(param -> Bindings.createObjectBinding(param::getValue));
        colJudul.setCellFactory(column -> new TableCell<>() {
            private final VBox container = new VBox(2.0);
            private final Label lblJudul = new Label();
            private final Label lblMeta = new Label();

            {
                lblJudul.getStyleClass().add("cell-member-name");
                lblMeta.getStyleClass().add("cell-member-info");
                container.getChildren().addAll(lblJudul, lblMeta);
            }

            @Override
            protected void updateItem(Buku item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    lblJudul.setText(item.judul());
                    String isbnInfo = item.isbn().isBlank() ? "" : " · " + item.isbn();
                    lblMeta.setText(item.penulis() + isbnInfo);
                    setGraphic(container);
                }
            }
        });

        colKategori.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().kategori()));
        colPenerbit.setCellValueFactory(data -> {
            Buku b = data.getValue();
            String penerbit = b.penerbit().isBlank() ? "-" : b.penerbit();
            return new SimpleStringProperty(penerbit + " (" + b.tahunTerbit() + ")");
        });
        colRak.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().rak().isBlank() ? "-" : data.getValue().rak()
        ));
        colStok.setCellValueFactory(data -> {
            Buku b = data.getValue();
            return new SimpleStringProperty(b.jumlahTersedia() + " / " + b.jumlahTotal());
        });

        colStatus.setCellValueFactory(data -> Bindings.createObjectBinding(() -> data.getValue().status()));
        colStatus.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(BukuStatus status, boolean empty) {
                super.updateItem(status, empty);
                getStyleClass().removeAll(STATUS_CLASSES);
                if (empty || status == null) {
                    setText(null);
                } else {
                    setText(status.getDisplayText());
                    getStyleClass().add(status.getStyleClass());
                }
            }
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
                    Buku item = getItem();
                    if (item != null) {
                        openFormDialog(item);
                    }
                });
                btnHapus.setOnAction(e -> {
                    Buku item = getItem();
                    if (item != null) {
                        confirmAndDelete(item);
                    }
                });
            }

            @Override
            protected void updateItem(Buku item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty || item == null ? null : actions);
            }
        });
    }

    private static StackPane buildCover(Buku buku) {
        StackPane cover = new StackPane();
        cover.setPrefSize(COVER_WIDTH, COVER_HEIGHT);
        cover.setMinSize(COVER_WIDTH, COVER_HEIGHT);
        cover.setMaxSize(COVER_WIDTH, COVER_HEIGHT);
        cover.setStyle("-fx-background-color: " + coverGradient(buku) + ";"
                + "-fx-background-radius: 5;"
                + "-fx-border-color: rgba(15, 23, 42, 0.12);"
                + "-fx-border-radius: 5;"
                + "-fx-border-width: 1;");

        Rectangle clip = new Rectangle(COVER_WIDTH, COVER_HEIGHT);
        clip.setArcWidth(10.0);
        clip.setArcHeight(10.0);
        cover.setClip(clip);

        Region spine = new Region();
        spine.setPrefWidth(4.0);
        spine.setStyle("-fx-background-color: rgba(255, 255, 255, 0.32);");
        StackPane.setAlignment(spine, Pos.CENTER_LEFT);

        Label initials = new Label(coverInitials(buku.judul()));
        initials.setTextFill(Color.WHITE);
        initials.setFont(Font.font("System", FontWeight.BOLD, 12.0));

        cover.getChildren().addAll(spine, initials);
        return cover;
    }

    private static String coverGradient(Buku buku) {
        String key = buku.kategori() == null || buku.kategori().isBlank() ? buku.judul() : buku.kategori();
        int index = Math.floorMod(key == null ? 0 : key.hashCode(), COVER_GRADIENTS.length);
        return COVER_GRADIENTS[index];
    }

    private static String coverInitials(String judul) {
        if (judul == null || judul.isBlank()) {
            return "?";
        }
        StringBuilder initials = new StringBuilder();
        for (String word : judul.trim().split("\\s+")) {
            if (word.isBlank()) {
                continue;
            }
            char first = word.charAt(0);
            if (Character.isLetterOrDigit(first)) {
                initials.append(Character.toUpperCase(first));
            }
            if (initials.length() == 2) {
                break;
            }
        }
        return initials.isEmpty() ? "?" : initials.toString();
    }

    private void refreshData() {
        BukuSummary summary = bukuService.getSummary();
        lblTotalJudul.setText(summary.totalJudul() + " Judul");
        lblTotalEksemplar.setText(summary.totalEksemplar() + " Eksemplar");
        lblTersedia.setText(summary.eksemplarTersedia() + " Tersedia");
        lblDipinjam.setText(summary.eksemplarDipinjam() + " Dipinjam");

        refreshCategoryOptions();
        applyFilter();
    }

    private void refreshCategoryOptions() {
        String previousSelection = cmbKategoriFilter.getValue();
        List<String> options = new ArrayList<>();
        options.add(ALL_CATEGORIES);
        options.addAll(bukuService.getCategories());

        updatingFilters = true;
        try {
            cmbKategoriFilter.setItems(FXCollections.observableArrayList(options));
            if (previousSelection != null && options.contains(previousSelection)) {
                cmbKategoriFilter.setValue(previousSelection);
            } else {
                cmbKategoriFilter.getSelectionModel().selectFirst();
            }
        } finally {
            updatingFilters = false;
        }
    }

    private void applyFilter() {
        String keyword = txtSearch.getText();
        String selectedKategori = cmbKategoriFilter.getValue();
        String kategoriFilter = (selectedKategori == null || ALL_CATEGORIES.equals(selectedKategori))
                ? null
                : selectedKategori;

        BukuStatus statusFilter = switch (cmbStatusFilter.getValue()) {
            case "Tersedia" -> BukuStatus.TERSEDIA;
            case "Stok Menipis" -> BukuStatus.STOK_MENIPIS;
            case "Habis" -> BukuStatus.HABIS;
            case null, default -> null;
        };

        List<Buku> filtered = bukuService.search(keyword, kategoriFilter, statusFilter);
        tableData.setAll(filtered);
        lblResultCount.setText(filtered.size() + " buku ditampilkan");
    }

    @FXML
    private void handleTambahBuku(ActionEvent event) {
        openFormDialog(null);
    }

    private void openFormDialog(Buku bukuToEdit) {
        ViewFactory.LoadedView loaded = viewFactory.loadFxml(DIALOG_FXML);
        BukuFormDialogController controller = (BukuFormDialogController) loaded.controller();

        Stage dialogStage = new Stage();
        dialogStage.initModality(Modality.APPLICATION_MODAL);
        if (tblBuku.getScene() != null) {
            dialogStage.initOwner(tblBuku.getScene().getWindow());
        }
        dialogStage.setResizable(false);
        dialogStage.setTitle(bukuToEdit == null ? "Tambah Buku" : "Edit Buku");
        dialogStage.setScene(new Scene(loaded.root()));

        controller.configure(dialogStage, bukuToEdit, this::refreshData);
        dialogStage.showAndWait();
    }

    private void confirmAndDelete(Buku item) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Konfirmasi Hapus");
        confirm.setHeaderText("Hapus buku \"" + item.judul() + "\"?");
        confirm.setContentText("Data buku dengan kode " + item.kodeBuku() + " akan dihapus dari katalog.");
        if (tblBuku.getScene() != null) {
            confirm.initOwner(tblBuku.getScene().getWindow());
        }

        confirm.showAndWait()
                .filter(button -> button == ButtonType.OK)
                .ifPresent(button -> {
                    bukuService.delete(item.id());
                    refreshData();
                });
    }
}
