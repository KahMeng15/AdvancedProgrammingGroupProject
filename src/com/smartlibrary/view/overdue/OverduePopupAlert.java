package com.smartlibrary.view.overdue;

import com.smartlibrary.model.Loan;
import com.smartlibrary.observer.OverdueObserver;
import com.smartlibrary.view.UiComponents;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.util.List;

/**
 * Popup shown when the overdue checker reports overdue loans.
 * Registered as an observer so the background thread can reach the UI.
 */
public class OverduePopupAlert extends Stage implements OverdueObserver {

    @Override
    public void onOverdueDetected(List<Loan> overdueLoans) {
        javafx.stage.Window owner = null;
        for (javafx.stage.Window w : javafx.stage.Window.getWindows()) {
            if (w.isShowing()) {
                owner = w;
                break;
            }
        }
        initOwner(owner);
        initModality(Modality.APPLICATION_MODAL);

        Label heading = new Label(overdueLoans.size()
                + (overdueLoans.size() == 1 ? " loan is" : " loans are")
                + " overdue.");
        heading.getStyleClass().add("dialog-title");

        VBox list = new VBox(8);
        for (Loan loan : overdueLoans) {
            Label item = new Label("Loan " + loan.getLoanId() + " — "
                    + loan.getAssetNumber() + " (user " + loan.getUserId() + ")");
            item.setWrapText(true);
            list.getChildren().add(item);
        }
        Label fineNote = new Label("A fine of RM0.50 per day applies to each overdue loan.");
        fineNote.setWrapText(true);
        fineNote.getStyleClass().add("muted");

        Button close = new Button("OK");
        close.getStyleClass().add("secondary-button");

        VBox content = new VBox(16, heading, list, fineNote,
                UiComponents.dialogActions(close));
        content.setPadding(new Insets(20));
        content.getStyleClass().add("dialog-content");
        close.setOnAction(event -> close());
        Scene scene = new Scene(content, 440, 390);
        UiComponents.applyStylesheet(scene);
        setScene(scene);
        setMinWidth(440);
        setMinHeight(390);
        setTitle("Overdue alert");
        show();
    }
}
