package com.perpustakaan.aplikasi_perpus_digital.ui;

import javafx.beans.binding.Bindings;
import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.layout.VBox;

import java.util.function.Function;

/**
 * Helper factory sel tabel agar pola kode biru dan sel dua baris tidak terduplikasi di banyak controller.
 */
public final class TableCellHelpers {

    private TableCellHelpers() {
    }

    public static <T> void setupCodeColumn(TableColumn<T, String> column, Function<T, String> extractor) {
        column.setCellValueFactory(data -> new SimpleStringProperty(extractor.apply(data.getValue())));
        column.setCellFactory(col -> new TableCell<>() {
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
    }

    public static <T> void setupTwoLineColumn(
            TableColumn<T, T> column,
            Function<T, String> primaryExtractor,
            Function<T, String> secondaryExtractor
    ) {
        column.setCellValueFactory(param -> Bindings.createObjectBinding(param::getValue));
        column.setCellFactory(col -> new TableCell<>() {
            private final VBox container = new VBox(2.0);
            private final Label lblPrimary = new Label();
            private final Label lblSecondary = new Label();

            {
                lblPrimary.getStyleClass().add("cell-member-name");
                lblSecondary.getStyleClass().add("cell-member-info");
                container.getChildren().addAll(lblPrimary, lblSecondary);
            }

            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    lblPrimary.setText(primaryExtractor.apply(item));
                    String sec = secondaryExtractor.apply(item);
                    lblSecondary.setText(sec == null || sec.isBlank() ? "-" : sec);
                    setGraphic(container);
                }
            }
        });
    }
}
