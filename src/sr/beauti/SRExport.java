package sr.beauti;

import beast.base.core.Description;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import java.nio.file.Files;
import java.nio.file.Path;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import java.util.Optional;

import javafx.stage.FileChooser;

import java.util.HashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Collections;

import java.io.File;
import java.io.FileReader;
import java.io.BufferedReader;

import beast.base.evolution.alignment.Taxon;
import sr.evolution.sranges.StratigraphicRange;

import sr.util.Tools;

@Description("Contains SR export functions.")
public class SRExport {

    public enum SRImportFileFormat {
      ONECOL, MULTICOL
    };

    private String exportFileName = "sranges_export.txt";

    /**
     * Export stratigraphic ranges to text file.
     *
     * @param sranges
     * @throws Exception
     */
    void exportFile (List<StratigraphicRange> sranges) throws Exception {
        String userHome = System.getProperty("user.home");
        Path homePath = Path.of(userHome);
        Path exportFile = homePath.resolve(exportFileName );

        if (Files.exists(exportFile)) {

            // show yes/no popup
            Alert alert = new Alert( Alert.AlertType.CONFIRMATION, "Export file already exist ("+exportFile+"),\noverwrite existing file ?", ButtonType.YES, ButtonType.NO);
            alert.setTitle("Confirm Action");
            alert.setHeaderText(null); //removes the default "Confirmation" header box
            Optional<ButtonType> result = alert.showAndWait();

            if (result.isPresent() && result.get() == ButtonType.YES) {
                Files.deleteIfExists(exportFile);
            } else {
                return;
            }
        }

        try (BufferedWriter writer = Files.newBufferedWriter(exportFile, StandardCharsets.UTF_8)) {

            // header row
            //writer.write("name\tfirst\tlast");
            //writer.newLine();

            for (StratigraphicRange sr: sranges) {
                writer.write(sr.getID() + "\t" + sr.getFirstOccurrenceID() + "\t" + sr.getLastOccurrenceID());
                writer.newLine();
            }

            // show export confirmation popup
            Alert alert = new Alert( Alert.AlertType.INFORMATION, "Export complete. File location: "+exportFile, ButtonType.OK);
            alert.setTitle("Information");
            alert.setHeaderText(null); // Removes the default "Confirmation" header box
            Optional<ButtonType> result = alert.showAndWait();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
