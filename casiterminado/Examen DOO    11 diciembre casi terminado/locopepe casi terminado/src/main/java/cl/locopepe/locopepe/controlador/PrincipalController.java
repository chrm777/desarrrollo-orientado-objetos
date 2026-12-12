package cl.locopepe.locopepe.controlador;
import cl.locopepe.locopepe.Aplicacion;
import cl.locopepe.locopepe.dao.PedidoDAO;
import cl.locopepe.locopepe.model.Pedido;
import cl.locopepe.locopepe.model.PedidoBebida;
import cl.locopepe.locopepe.model.PedidoPapas;
import cl.locopepe.locopepe.model.PedidoPromocion;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.Locale;


public class PrincipalController {

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");
    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cmbFiltro;
    @FXML private TableView<Pedido> tabla;
    @FXML private TableColumn<Pedido, String> colCodigo;
    @FXML private TableColumn<Pedido, String> colTipo;
    @FXML private TableColumn<Pedido, String> colCliente;
    @FXML private TableColumn<Pedido, String> colEstado;
    @FXML private TableColumn<Pedido, String> colValor;
    @FXML private Label lblResumen;


    private final PedidoDAO dao = new PedidoDAO();

    private final ObservableList<Pedido> datos = FXCollections.observableArrayList();
    private final FilteredList<Pedido> filtrados = new FilteredList<>(datos);
    @FXML


    private void initialize() {

        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colCliente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCliente().toString()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        colValor.setCellValueFactory(c -> new SimpleStringProperty(formatear(c.getValue().calcularValor())));
        tabla.setItems(filtrados);
        cmbFiltro.getItems().addAll("Todos ", PedidoPapas.tipos, PedidoBebida.TIPO, PedidoPromocion.tipo);
        cmbFiltro.setValue("Todos ");
        txtBuscar.textProperty().addListener((obs, antes, ahora) -> filtrar());
        cmbFiltro.valueProperty().addListener((obs, antes, ahora) -> filtrar());
        tabla.setRowFactory(tv -> new TableRow<Pedido>() {
            @Override
            protected void updateItem(Pedido pedido, boolean vacio) {
                super.updateItem(pedido, vacio);
                getStyleClass().removeIf(s -> s.startsWith("estado-"));
                if (!vacio && pedido != null) {
                    int posicion = Arrays.asList(Pedido.ESTADOS).indexOf(pedido.getEstado());
                    getStyleClass().add("estado-" + posicion);
                }
            }
        });
        cargar();
    }

    @FXML
    private void onNuevo() {
        abrirFormulario(null);
    }

    @FXML

    private void onEditar() {
        Pedido pedido = tabla.getSelectionModel().getSelectedItem();
        if (pedido == null) {
            mostrar(Alert.AlertType.WARNING, "Seleccione un pedido de la tabla ");
            return;
        }
        abrirFormulario(pedido);
    }

    @FXML

    private void onEliminar() {

        Pedido pedido = tabla.getSelectionModel().getSelectedItem();
        if (pedido == null) {
            mostrar(Alert.AlertType.WARNING, "Seleccione un pedido de la tabla ");
            return;
        }


        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Eliminar el pedido " + pedido.getCodigo() + "? ", ButtonType.YES, ButtonType.NO);
        if (confirmacion.showAndWait().orElse(ButtonType.NO) == ButtonType.YES) {
            try {
                dao.eliminar(pedido.getCodigo());
                cargar();
            } catch (SQLException e) {
                mostrar(Alert.AlertType.ERROR, "No fue posible eliminar: " + e.getMessage());
            }
        }


    }

    private void cargar() {

        try {

            datos.setAll(dao.obtenerTodos());
            int total = datos.stream().mapToInt(Pedido::calcularValor).sum();
            lblResumen.setText("Pedidos registrados: " + datos.size()
                    + " | Valor total: " + formatear(total));
        } catch (SQLException e) {
            mostrar(Alert.AlertType.ERROR, "No fue posible leer los pedidos: " + e.getMessage());
        }



    }

    private void filtrar() {

        String texto = txtBuscar.getText().trim().toLowerCase();
        String tipo = cmbFiltro.getValue();
        filtrados.setPredicate(p ->

                (tipo.equals("Todos ") || p.getTipo().equals(tipo))
                        && (p.getCodigo().toLowerCase().contains(texto)
                        || p.getCliente().toString().toLowerCase().contains(texto)));
    }

    private void abrirFormulario(Pedido pedido) {
        try {
            FXMLLoader loader = new FXMLLoader(Aplicacion.class.getResource("formulario.fxml"));
            Scene escena = new Scene(loader.load());
            FormularioController formulario = loader.getController();
            formulario.setPedido(pedido);
            Stage ventana = new Stage();
            ventana.setTitle(pedido == null ? "Nuevo pedido" : "Editar pedido");
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.setScene(escena);
            ventana.showAndWait();
            cargar();
        } catch (IOException e) {
            mostrar(Alert.AlertType.ERROR, "No fue posible abrir el formulario: " + e.getMessage());
        }
    }

    private String formatear(int valor) {
        return String.format(LOCALE_CL, "$%,d", valor);
    }

    private void mostrar(Alert.AlertType tipo, String mensaje) {
        Alert alerta = new Alert(tipo, mensaje);
        alerta.setHeaderText(null);
        alerta.showAndWait();
    }





}