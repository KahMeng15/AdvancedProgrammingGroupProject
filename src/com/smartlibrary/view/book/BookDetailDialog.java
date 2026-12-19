package com.smartlibrary.view.book;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import com.smartlibrary.model.Book;
import com.smartlibrary.view.UiComponents;

/** Shows the catalog information for one physical copy. */
public class BookDetailDialog extends Stage {
    public BookDetailDialog(Window owner, Book book) {
        initOwner(owner);
        initModality(Modality.WINDOW_MODAL);
        setTitle("Book details");

        GridPane details = new GridPane();
        details.setHgap(16);
        details.setVgap(9);
        details.getStyleClass().add("dialog-grid");
        details.getColumnConstraints().addAll(
                new ColumnConstraints(140), new ColumnConstraints(250));
        addDetail(details, 0, "Asset number", book.getAssetNumber());
        addDetail(details, 1, "Title", book.getTitle());
        addDetail(details, 2, "Author", book.getAuthor());
        addDetail(details, 3, "ISBN", book.getIsbn());
        addDetail(details, 4, "Category", book.getCategory());
        addDetail(details, 5, "Publisher", book.getPublisher());
        addDetail(details, 6, "Publication date", book.getPublicationDate());
        addDetail(details, 7, "Rack number", book.getRackNumber());
        addDetail(details, 8, "Shelf number", book.getShelfNumber());
        addDetail(details, 9, "Date added", book.getDateAdded());
        addDetail(details, 10, "Status", book.getStatus());

        Button close = new Button("Close");
        close.setCancelButton(true);
        close.setOnAction(event -> close());
        VBox content = new VBox(16, details, UiComponents.dialogActions(close));
        content.getStyleClass().add("dialog-content");
        close.getStyleClass().add("secondary-button");
        content.setPadding(new Insets(18));
        content.setSpacing(16);
        Scene scene = new Scene(content, 440, 390);
        UiComponents.applyStylesheet(scene);
        setScene(scene);
        setMinWidth(440);
        setMinHeight(390);
    }

    private void addDetail(GridPane details, int row, String name, Object value) {
        String text = value == null || value.toString().isEmpty() ? "—" : value.toString();
        Label label = new Label(text);
        label.setWrapText(true);
        label.setMaxWidth(310);
        details.addRow(row, new Label(name), label);
    }
}
