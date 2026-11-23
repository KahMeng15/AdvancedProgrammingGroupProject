package com.smartlibrary.view.book;

import com.smartlibrary.model.Book;
import com.smartlibrary.model.enums.BookStatus;
import java.time.LocalDate;
import java.util.function.BiConsumer;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;
import com.smartlibrary.view.UiComponents;

/** Collects and validates input; the management view handles database writes. */
public class BookFormDialog extends Stage {
    private final VBox content;
    private final Label feedback = new Label();

    public BookFormDialog(Window owner, Book existing, BiConsumer<BookFormDialog, Book> saveBook) {
        initOwner(owner);
        initModality(Modality.WINDOW_MODAL);
        setTitle(existing == null ? "Add book" : "Edit book");

        TextField asset = new TextField(existing == null ? "" : existing.getAssetNumber());
        TextField title = new TextField(existing == null ? "" : existing.getTitle());
        TextField author = new TextField(existing == null ? "" : existing.getAuthor());
        TextField isbn = new TextField(existing == null ? "" : existing.getIsbn());
        TextField category = new TextField(existing == null ? "" : existing.getCategory());
        TextField publisher = new TextField(existing == null ? "" : existing.getPublisher());
        TextField rack = new TextField(existing == null ? "" : existing.getRackNumber());
        TextField shelf = new TextField(existing == null ? "" : existing.getShelfNumber());
        TextField publication = new TextField(existing == null || existing.getPublicationDate() == null
                ? "" : existing.getPublicationDate().toString());
        publication.setPromptText("YYYY-MM-DD");
        ComboBox<BookStatus> status = new ComboBox<>();
        BookStatus currentStatus = existing == null ? BookStatus.AVAILABLE : existing.getStatus();
        boolean loanStatus = currentStatus == BookStatus.BORROWED || currentStatus == BookStatus.RESERVED;
        if (loanStatus) {
            status.getItems().add(currentStatus);
            status.setDisable(true);
        } else {
            status.getItems().addAll(BookStatus.AVAILABLE, BookStatus.LOST);
        }
        status.setValue(currentStatus);
        asset.setEditable(existing == null);
        LocalDate added = existing == null ? LocalDate.now() : existing.getDateAdded();

        GridPane fields = new GridPane();
        fields.setHgap(16);
        fields.setVgap(8);
        fields.getStyleClass().add("dialog-form");
        addField(fields, 0, "Asset number *", asset);
        addField(fields, 1, "Title *", title);
        addField(fields, 2, "Author *", author);
        addField(fields, 3, "ISBN *", isbn);
        addField(fields, 4, "Category *", category);
        addField(fields, 5, "Publisher", publisher);
        addField(fields, 6, "Publication date", publication);
        addField(fields, 7, "Status", status);
        addField(fields, 8, "Rack number", rack);
        addField(fields, 9, "Shelf number", shelf);
        addField(fields, 10, "Date added", new Label(added.toString()));

        Button save = new Button("Save");
        Button cancel = new Button("Cancel");
        save.setDefaultButton(true);
        cancel.setCancelButton(true);
        cancel.setOnAction(event -> close());
        save.setOnAction(event -> {
            try {
                String dateText = publication.getText().trim();
                LocalDate published = dateText.isEmpty() ? null : LocalDate.parse(dateText);
                Book book = new Book(asset.getText(), title.getText(), author.getText(), isbn.getText(),
                        category.getText(), publisher.getText(), published, rack.getText(), shelf.getText(),
                        added, status.getValue());
                saveBook.accept(this, book);
            } catch (java.time.format.DateTimeParseException error) {
                feedback.setText("Enter the publication date as YYYY-MM-DD.");
            } catch (IllegalArgumentException error) {
                feedback.setText(error.getMessage());
            }
        });
        feedback.setWrapText(true);
        content = new VBox(12, fields, feedback, UiComponents.dialogActions(save, cancel));
        content.getStyleClass().add("dialog-content");
        save.getStyleClass().add("primary-button");
        cancel.getStyleClass().add("secondary-button");
        content.setPadding(new Insets(18));
        Scene scene = new Scene(content, 480, 600);
        UiComponents.applyStylesheet(scene);
        setScene(scene);
        setMinWidth(480);
        setMinHeight(600);
        setOnCloseRequest(event -> {
            if (content.isDisabled()) { event.consume(); }
        });
    }

    private void addField(GridPane fields, int row, String text, javafx.scene.Node field) {
        Label label = new Label(text);
        if (field instanceof Control control) {
            label.setLabelFor(control);
            control.setMaxWidth(Double.MAX_VALUE);
            GridPane.setHgrow(control, Priority.ALWAYS);
        }
        fields.addRow(row, label, field);
    }

    void showProgress() {
        feedback.setText("Saving book…");
        content.setDisable(true);
    }

    void showError(String message) {
        content.setDisable(false);
        feedback.setText(message);
    }
}
