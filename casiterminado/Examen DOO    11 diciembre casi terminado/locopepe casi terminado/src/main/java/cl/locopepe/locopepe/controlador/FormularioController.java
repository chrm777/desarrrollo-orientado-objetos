package cl.locopepe.locopepe.controlador;
import cl.locopepe.locopepe.dao.PedidoDAO;
import cl.locopepe.locopepe.model.Cliente;
import cl.locopepe.locopepe.model.Pedido;
import cl.locopepe.locopepe.model.PedidoBebida;
import cl.locopepe.locopepe.model.PedidoPapas;
import cl.locopepe.locopepe.model.PedidoPromocion;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import java.sql.SQLException;
public class FormularioController {

    private static final int MAX_PEDIDOS_POR_CLIENTE = 5;
    @FXML private TextField txtCodigo;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtCantidad;
    @FXML private ComboBox<String> cmbEstado;
    @FXML private ComboBox<Cliente> cmbCliente;
    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private GridPane panePapas;
    @FXML private ComboBox<String> cmbTamano;
    @FXML private ComboBox<String> cmbTopping;
    @FXML private GridPane paneBebestible;
    @FXML private ComboBox<Integer> cmbVolumen;
    @FXML private ComboBox<String> cmbPromo;
    @FXML private CheckBox chkHielo;
    @FXML private GridPane panePromocion;
    @FXML private TextField txtDescuento;
    private final PedidoDAO dao = new PedidoDAO();
    private Pedido original;
    @FXML

    private void initialize() {

        cmbTipo.getItems().addAll(PedidoPapas.tipos, PedidoBebida.TIPO, PedidoPromocion.tipo);
        cmbEstado.getItems().addAll(Pedido.ESTADOS);
        cmbEstado.setValue(Pedido.ESTADOS[0]);
        cmbEstado.setDisable(true);
        cmbTamano.getItems().addAll(PedidoPapas.tamanos);
        cmbVolumen.getItems().addAll(PedidoBebida.VOLUMENES);
        cmbPromo.getItems().addAll(PedidoPromocion.PROMOS);
        cmbTopping.getItems().addAll(PedidoPapas.toppings);
        try {

            cmbCliente.getItems().addAll(dao.obtenerClientes());
        } catch (SQLException e) {

            mostrar(Alert.AlertType.ERROR, "No fue posible leer los clientes: " + e.getMessage());
        }

        cmbCliente.valueProperty().addListener((obs, antes, cliente) -> {
            if (cliente != null) {
                txtRut.setText(cliente.getRut());
                txtNombre.setText(cliente.getNombre());
            }
        });
        cmbTipo.valueProperty().addListener((obs, antes, tipo) -> habilitarPropios(tipo));
        habilitarPropios(null);
    }


    public void setPedido(Pedido pedido) {

        original = pedido;
        if (pedido == null) {
            return;
        }

        txtCodigo.setText(pedido.getCodigo());
        txtCodigo.setDisable(true);
        cmbTipo.setValue(pedido.getTipo());
        cmbTipo.setDisable(true);
        txtCantidad.setText(String.valueOf(pedido.getCantidad()));
        cmbEstado.setValue(pedido.getEstado());
        cmbEstado.setDisable(false);
        txtRut.setText(pedido.getCliente().getRut());
        txtNombre.setText(pedido.getCliente().getNombre());
        if (pedido instanceof PedidoPapas papas) {
            cmbTamano.setValue(papas.getTamano());
            cmbTopping.setValue(papas.getTopping());
        } else if (pedido instanceof PedidoBebida bebida) {
            cmbVolumen.setValue(bebida.getVolumenMl());
            chkHielo.setSelected(bebida.isConHielo());
        } else if (pedido instanceof PedidoPromocion promo) {
            cmbPromo.setValue(promo.getNombre());
            txtDescuento.setText(String.valueOf(promo.getDescuentoPct()));
        }

    }


    @FXML
    private void onGuardar() {


        try {

            Cliente cliente = new Cliente(txtRut.getText(), txtNombre.getText());
            String codigo = txtCodigo.getText().trim().toUpperCase();
            int cantidad = leerEntero(txtCantidad.getText(), "La cantidad");
            String tipo = cmbTipo.getValue();
            Pedido pedido;
            if (PedidoPapas.tipos.equals(tipo)) {
                pedido = new PedidoPapas(codigo, cliente, cantidad,
                        cmbTamano.getValue(), cmbTopping.getValue());
            } else if (PedidoBebida.TIPO.equals(tipo)) {
                pedido = new PedidoBebida(codigo, cliente, cantidad,
                        elegido(cmbVolumen.getValue(), "el volumen"), chkHielo.isSelected());
            } else if (PedidoPromocion.tipo.equals(tipo)) {
                pedido = new PedidoPromocion(codigo, cliente, cantidad,
                        cmbPromo.getValue(), leerEntero(txtDescuento.getText(), "El descuento"));
            } else {
                throw new IllegalArgumentException("Seleccione el tipo de pedido "); //ee
            }
            pedido.setEstado(cmbEstado.getValue());
            boolean esNuevo = original == null;
            if (esNuevo && dao.existeCodigo(codigo)) {
                throw new IllegalArgumentException("El codigo " + codigo + " ya existe. Use otro ");
            }

            boolean cambiaCliente = esNuevo || !original.getCliente().getRut().equals(cliente.getRut());
            if (cambiaCliente && dao.contarPorCliente(cliente.getRut()) >= MAX_PEDIDOS_POR_CLIENTE) {
                throw new IllegalArgumentException("El cliente " + cliente.getNombre() + " ya tiene "
                        + MAX_PEDIDOS_POR_CLIENTE + " pedidos, que es el maximo permitido");
            }

            if (esNuevo) {
                dao.insertar(pedido);
            } else {


                dao.actualizar(pedido);
            }
            onCerrar();
        } catch (IllegalArgumentException e) {

            mostrar(Alert.AlertType.WARNING, e.getMessage());
        } catch (SQLException e) {

            mostrar(Alert.AlertType.ERROR, "Error con la base de datos: " + e.getMessage());
        }


    }

    @FXML
    private void onCerrar() {

        ((Stage) txtCodigo.getScene().getWindow()).close();

    }

    private void habilitarPropios(String tipo) {

        panePapas.setDisable(!PedidoPapas.tipos.equals(tipo));
        paneBebestible.setDisable(!PedidoBebida.TIPO.equals(tipo));
        panePromocion.setDisable(!PedidoPromocion.tipo.equals(tipo));

    }



    private int leerEntero(String texto, String campo) {

        try {

            return Integer.parseInt(texto.trim());

        } catch (NumberFormatException e) {

            throw new IllegalArgumentException(campo + " debe ser un numero entero");

        }

    }

    private int elegido(Integer valor, String campo) {

        if (valor == null) {

            throw new IllegalArgumentException("Seleccione " + campo );

        }

        return valor;

    }

    private void mostrar(Alert.AlertType tipo, String mensaje) {

        Alert alerta = new Alert(tipo, mensaje);
        alerta.setHeaderText(null);
        alerta.showAndWait();


    }



}
