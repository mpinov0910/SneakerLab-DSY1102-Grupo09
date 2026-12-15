package cl.duoc.sneakerlab.dao;

import cl.duoc.sneakerlab.model.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CalzadoDAOImpl implements ICalzadoDAO {

    @Override
    public void guardarOActualizarCliente(Cliente cliente) throws SQLException {
        String sql = "INSERT INTO cliente (rut, nombre_completo, telefono) VALUES (?, ?, ?) "
                   + "ON DUPLICATE KEY UPDATE nombre_completo = VALUES(nombre_completo), telefono = VALUES(telefono)";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombreCompleto());
            ps.setString(3, cliente.getTelefono());
            ps.executeUpdate();
        }
    }

    @Override
    public Cliente buscarClientePorRut(String rut) throws SQLException, NegocioException {
        String sql = "SELECT rut, nombre_completo, telefono FROM cliente WHERE rut = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rut.trim().toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Cliente(
                        rs.getString("rut"),
                        rs.getString("nombre_completo"),
                        rs.getString("telefono")
                    );
                }
            }
        }
        return null;
    }

    @Override
    public boolean insertar(Calzado calzado) throws SQLException {
        guardarOActualizarCliente(calzado.getCliente());
        String sql = "INSERT INTO calzado (codigo_orden, rut_cliente, tipo_servicio, marca, modelo, talla, color, estado, "
                   + "material, nivel_suciedad, tipo_trabajo, cantidad_insumos, descuento_aplicado, costo_final) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            setParametrosCalzado(ps, calzado, false);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean actualizar(Calzado calzado) throws SQLException {
        guardarOActualizarCliente(calzado.getCliente());
        String sql = "UPDATE calzado SET rut_cliente = ?, tipo_servicio = ?, marca = ?, modelo = ?, talla = ?, color = ?, "
                   + "estado = ?, material = ?, nivel_suciedad = ?, tipo_trabajo = ?, cantidad_insumos = ?, "
                   + "descuento_aplicado = ?, costo_final = ? WHERE codigo_orden = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            setParametrosCalzado(ps, calzado, true);
            return ps.executeUpdate() > 0;
        }
    }

    private void setParametrosCalzado(PreparedStatement ps, Calzado c, boolean esUpdate) throws SQLException {
        int idx = 1;
        if (!esUpdate) {
            ps.setString(idx++, c.getCodigoOrden());
        }
        ps.setString(idx++, c.getCliente().getRut());
        ps.setString(idx++, c.getTipoServicio());
        ps.setString(idx++, c.getMarca());
        ps.setString(idx++, c.getModelo());
        ps.setInt(idx++, c.getTalla());
        ps.setString(idx++, c.getColor());
        ps.setString(idx++, c.getEstado());

        if (c instanceof LimpiezaProfunda lp) {
            ps.setString(idx++, lp.getMaterial());
            ps.setString(idx++, lp.getNivelSuciedad());
            ps.setNull(idx++, Types.VARCHAR);
            ps.setNull(idx++, Types.INTEGER);
        } else if (c instanceof Restauracion r) {
            ps.setNull(idx++, Types.VARCHAR);
            ps.setNull(idx++, Types.VARCHAR);
            ps.setString(idx++, r.getTipoTrabajo());
            ps.setInt(idx++, r.getCantidadInsumos());
        }

        ps.setBoolean(idx++, c.isDescuentoAplicado());
        ps.setDouble(idx++, c.calcularCostoFinal());

        if (esUpdate) {
            ps.setString(idx, c.getCodigoOrden());
        }
    }

    @Override
    public boolean eliminar(String codigoOrden) throws SQLException {
        String sql = "DELETE FROM calzado WHERE codigo_orden = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigoOrden);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public List<Calzado> listarTodos() throws SQLException, NegocioException {
        List<Calzado> lista = new ArrayList<>();
        String sql = "SELECT c.*, cl.nombre_completo, cl.telefono "
                   + "FROM calzado c INNER JOIN cliente cl ON c.rut_cliente = cl.rut "
                   + "ORDER BY c.codigo_orden ASC";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Cliente cliente = new Cliente(
                    rs.getString("rut_cliente"),
                    rs.getString("nombre_completo"),
                    rs.getString("telefono")
                );
                String tipo = rs.getString("tipo_servicio");
                Calzado calzado;
                if ("Limpieza Profunda".equalsIgnoreCase(tipo)) {
                    calzado = new LimpiezaProfunda(
                        rs.getString("codigo_orden"), cliente,
                        rs.getString("marca"), rs.getString("modelo"),
                        rs.getInt("talla"), rs.getString("color"), rs.getString("estado"),
                        rs.getString("material"), rs.getString("nivel_suciedad")
                    );
                } else {
                    calzado = new Restauracion(
                        rs.getString("codigo_orden"), cliente,
                        rs.getString("marca"), rs.getString("modelo"),
                        rs.getInt("talla"), rs.getString("color"), rs.getString("estado"),
                        rs.getString("tipo_trabajo"), rs.getInt("cantidad_insumos")
                    );
                }
                calzado.aplicarDescuento(rs.getBoolean("descuento_aplicado"));
                lista.add(calzado);
            }
        }
        return lista;
    }
}