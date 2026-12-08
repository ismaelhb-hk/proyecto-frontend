package login.front.end.view;

import jakarta.xml.bind.annotation.XmlRootElement;
import java.io.IOException;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;
import login.front.end.client.UserRESTClient;
import login.front.end.model.User;

/** Controlador de Windows Home, la ventana principal tras iniciar sesión. */
public class MainWindowController {

    private static final System.Logger LOGGER =
            System.getLogger(MainWindowController.class.getName());

    @FXML
    private Label lblWelcome;

    @FXML
    private Label lblUserRole;

    @FXML
    private Label lblOrdersTitle;

    @FXML
    private Label lblOrdersDescription;

    @FXML
    private VBox boxManageItems;

    @FXML
    private Button btnGoBuy;

    @FXML
    private Button btnMyOrders;

    @FXML
    private Hyperlink linkChangePassword;

    private Stage stage;
    private User user;
    private boolean administrator;

    @FXML
    private void initialize() {
        boxManageItems.managedProperty().bind(boxManageItems.visibleProperty());
        showRole(null);
        setSessionControlsDisabled(true);
    }

    public void setStage(Stage stage) {
        this.stage = stage;
        stage.addEventHandler(WindowEvent.WINDOW_SHOWN, event -> btnGoBuy.requestFocus());
    }

    public void setUser(User user) {
        this.user = user;
        setSessionControlsDisabled(user == null);
        showRole(null);

        if (user == null) {
            lblWelcome.setText("Bienvenido");
            return;
        }

        String name = Stream.of(user.getFirstName(), user.getLastName())
                .filter(Objects::nonNull)
                .map(String::strip)
                .filter(part -> !part.isEmpty())
                .collect(Collectors.joining(" "));
        lblWelcome.setText(name.isEmpty() ? "Bienvenido" : "Bienvenido, " + name);

        if (user.getId() != null) {
            loadRole(user);
        }
    }

    private void setSessionControlsDisabled(boolean disabled) {
        btnGoBuy.setDisable(disabled);
        btnMyOrders.setDisable(disabled);
        linkChangePassword.setDisable(disabled);
    }

    private void loadRole(User signedInUser) {
        String userId = signedInUser.getId().toString();
        // El modelo User del cliente todavía no recoge el rol devuelto por el servidor.
        Task<String> request = new Task<>() {
            @Override
            protected String call() {
                UserRESTClient client = new UserRESTClient();
                try {
                    UserRole profile = client.find_XML(UserRole.class, userId);
                    return profile == null ? null : profile.role;
                } finally {
                    client.close();
                }
            }
        };
        request.setOnSucceeded(event -> {
            if (user == signedInUser) {
                showRole(request.getValue());
            }
        });
        request.setOnFailed(event -> {
            if (user == signedInUser) {
                showRole(null);
                LOGGER.log(System.Logger.Level.WARNING,
                        "No se ha podido consultar el rol del usuario", request.getException());
            }
        });

        Thread worker = new Thread(request, "windows-home-role");
        worker.setDaemon(true);
        worker.start();
    }

    private void showRole(String role) {
        administrator = "ADMINISTRATOR".equals(role);
        boxManageItems.setVisible(administrator);
        lblOrdersTitle.setText(administrator ? "Gestionar órdenes" : "Mis órdenes");
        lblOrdersDescription.setText(administrator
                ? "Consulta y gestiona las órdenes de los clientes."
                : "Revisa el estado y el historial de tus pedidos.");
        btnMyOrders.setText(administrator ? "Gestionar órdenes" : "Ver mis órdenes");

        if (administrator) {
            lblUserRole.setText("Administrador");
        } else if ("CUSTOMER".equals(role)) {
            lblUserRole.setText("Cliente");
        } else {
            lblUserRole.setText("Usuario");
        }
    }

    @FXML
    private void handleGoBuy() {
        showMessage(Alert.AlertType.INFORMATION, "Comprar productos",
                "El catálogo de productos aún no está disponible.");
    }

    @FXML
    private void handleMyOrders() {
        showMessage(Alert.AlertType.INFORMATION, lblOrdersTitle.getText(),
                "La vista de órdenes aún no está disponible.");
    }

    @FXML
    private void handleManageItems() {
        if (!administrator) {
            showMessage(Alert.AlertType.WARNING, "Gestionar items",
                    "Tu cuenta no tiene permiso para gestionar productos y stock.");
            return;
        }

        showMessage(Alert.AlertType.INFORMATION, "Gestionar items",
                "La vista de stock aún no está disponible.");
    }

    @FXML
    private void handleChangePassword() {
        if (user == null) {
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("ChangePassword.fxml"));
            Parent root = loader.load();
            Stage dialog = new Stage();
            dialog.initOwner(stage);
            dialog.initModality(Modality.APPLICATION_MODAL);
            dialog.setScene(new Scene(root));

            ChangePasswordController controller = loader.getController();
            controller.setStage(dialog);
            controller.setUser(user);
            controller.init();
            dialog.show();
        } catch (IOException | RuntimeException ex) {
            LOGGER.log(System.Logger.Level.ERROR, "Error al abrir Change Password", ex);
            showMessage(Alert.AlertType.ERROR, "Cambiar contraseña",
                    "No se ha podido abrir el cambio de contraseña. Inténtalo de nuevo.");
        }
    }

    @FXML
    private void handleLogout() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("SignInView.fxml"));
            Parent root = loader.load();
            Stage signIn = new Stage();
            signIn.setTitle("Sign In");
            signIn.setScene(new Scene(root));

            SignInViewController controller = loader.getController();
            controller.setStage(signIn);
            controller.init();
            signIn.show();

            setUser(null);
            stage.close();
        } catch (IOException | RuntimeException ex) {
            LOGGER.log(System.Logger.Level.ERROR, "Error al volver a Sign In", ex);
            showMessage(Alert.AlertType.ERROR, "Cerrar sesión",
                    "No se ha podido cerrar la sesión. Inténtalo de nuevo.");
        }
    }

    private void showMessage(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.initOwner(stage);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /** Proyección XML del usuario limitada al campo necesario para Home. */
    @XmlRootElement(name = "user")
    public static class UserRole {
        public String role;
    }
}
