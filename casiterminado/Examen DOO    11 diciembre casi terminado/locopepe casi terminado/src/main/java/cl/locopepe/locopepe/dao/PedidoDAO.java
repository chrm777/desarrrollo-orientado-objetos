package cl.locopepe.locopepe.dao;
import cl.locopepe.locopepe.conexion.ConexionBD;
import cl.locopepe.locopepe.model.Cliente;
import cl.locopepe.locopepe.model.Pedido;
import cl.locopepe.locopepe.model.PedidoBebida;
import cl.locopepe.locopepe.model.PedidoPapas;
import cl.locopepe.locopepe.model.PedidoPromocion;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;


public class PedidoDAO {

    private static final String INSERT =
                                    """
                                    INSERT INTO pedido (tipo, rut_cliente, estado, cantidad, tamano, topping,
                                    volumen_ml, con_hielo, nombre_promo, descuento_pct, codigo)
                                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                                    """;
    private static final String UPDATE =
        """
        UPDATE pedido
        SET tipo = ?, rut_cliente = ?, estado = ?, cantidad = ?, tamano = ?, topping = ?,
        volumen_ml = ?, con_hielo = ?, nombre_promo = ?, descuento_pct = ?
        WHERE codigo = ?
        """;

    public List<Pedido> obtenerTodos() throws SQLException {
        String sql = """ 
                      SELECT p.*, c.nombre
                      FROM pedido p JOIN cliente c ON p.rut_cliente = c.rut
                     ORDER BY p.codigo 
                     """;
        List<Pedido> lista = new ArrayList<>();
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Cliente cliente = new Cliente(rs.getString("rut_cliente"), rs.getString("nombre"));
                String codigo = rs.getString("codigo");
                int cantidad = rs.getInt("cantidad");
                String tipo = rs.getString("tipo");
                Pedido pedido;
                if (tipo.equals(PedidoPapas.tipos)) {
                    pedido = new PedidoPapas(codigo, cliente, cantidad,
                            rs.getString("tamano"), rs.getString("topping"));
                } else if (tipo.equals(PedidoBebida.TIPO)) {
                    pedido = new PedidoBebida(codigo, cliente, cantidad,
                            rs.getInt("volumen_ml"), rs.getBoolean("con_hielo"));  //quitar hielo despes
                } else {
                    pedido = new PedidoPromocion(codigo, cliente, cantidad,
                            rs.getString("nombre_promo"), rs.getInt("descuento_pct")); //yeah
                }
                pedido.setEstado(rs.getString("estado"));
                lista.add(pedido);
            }
        }
        return lista;

    }


    public List<Cliente> obtenerClientes() throws SQLException {
        List<Cliente> lista = new ArrayList<>();
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement("SELECT rut, nombre FROM cliente ORDER BY nombre");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Cliente(rs.getString("rut"), rs.getString("nombre")));
            }
        }
        return lista;
    }

    public void insertar(Pedido pedido) throws SQLException {
        guardar(INSERT, pedido);
    }

    public void actualizar(Pedido pedido) throws SQLException {
        guardar(UPDATE, pedido);
    }

    public void eliminar(String codigo) throws SQLException {
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement("DELETE FROM pedido WHERE codigo = ?")) {
            ps.setString(1, codigo);
            ps.executeUpdate();

        }
    }

    public boolean existeCodigo(String codigo) throws SQLException {
        return contar("SELECT COUNT(*) FROM pedido WHERE codigo = ?", codigo) > 0;
    }

    public int contarPorCliente(String rut) throws SQLException {
        return contar("SELECT COUNT(*) FROM pedido WHERE rut_cliente = ?", rut);
    }

    private int contar(String sql, String valor) throws SQLException {
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, valor);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }

    }

    private void guardar(String sql, Pedido pedido) throws SQLException {
        try (Connection cn = ConexionBD.getConnection()) {
            try (PreparedStatement ps = cn.prepareStatement(
                    "INSERT IGNORE INTO cliente (rut, nombre) VALUES (?, ?)")) {
                ps.setString(1, pedido.getCliente().getRut());
                ps.setString(2, pedido.getCliente().getNombre());
                ps.executeUpdate();
            }
            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                asignarParametros(ps, pedido);
                ps.executeUpdate();
            }
        }
    }



    private void asignarParametros(PreparedStatement ps, Pedido pedido) throws SQLException {
        ps.setString(1, pedido.getTipo());
        ps.setString(2, pedido.getCliente().getRut());
        ps.setString(3, pedido.getEstado());
        ps.setInt(4, pedido.getCantidad());
        ps.setNull(5, Types.VARCHAR);
        ps.setNull(6, Types.VARCHAR);
        ps.setNull(7, Types.INTEGER);
        ps.setNull(8, Types.BOOLEAN);
        ps.setNull(9, Types.VARCHAR);
        ps.setNull(10, Types.INTEGER);
        if (pedido instanceof PedidoPapas papas) {
            ps.setString(5, papas.getTamano());
            ps.setString(6, papas.getTopping());
        } else if (pedido instanceof PedidoBebida bebida) {
            ps.setInt(7, bebida.getVolumenMl());
            ps.setBoolean(8, bebida.isConHielo());
        } else if (pedido instanceof PedidoPromocion promo) {
            ps.setString(9, promo.getNombre());

            ps.setInt(10, promo.getDescuentoPct());
        }
        ps.setString(11, pedido.getCodigo());
    }



}