
package login.front.end.view;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.MenuItem;
/**
 *
 * @author ismael
 */

public class MenuController implements Initializable {

    @FXML
    MenuItem menuSalir ;
    @Override
    public void initialize(URL url, ResourceBundle rb) {

    }

    @FXML
    private void handlePedidos(ActionEvent event) {
        
    }

    @FXML
    private void handleProductos(ActionEvent event) {

    }

    @FXML
    private void handleCerrarSesion(ActionEvent event) {
 
    }

    @FXML
    private void handleSalir(ActionEvent event) {
        new Alert(Alert.AlertType.WARNING,"ESO ES JEFE",ButtonType.OK).showAndWait();
    }

    @FXML
    private void handleCrear(ActionEvent event) {

    }

    @FXML
    private void handleBorrar(ActionEvent event) {

    }

    @FXML
    private void handleModificar(ActionEvent event) {

    }

    @FXML
    private void handleActualizar(ActionEvent event) {

    }

    @FXML
    private void handleExportarPDF(ActionEvent event) {

    }

    @FXML
    private void handleAyuda(ActionEvent event) {

    }
}