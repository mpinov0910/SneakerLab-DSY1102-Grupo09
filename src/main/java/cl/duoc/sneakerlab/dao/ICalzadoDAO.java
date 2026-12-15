package cl.duoc.sneakerlab.dao;

import cl.duoc.sneakerlab.model.Calzado;
import cl.duoc.sneakerlab.model.Cliente;
import cl.duoc.sneakerlab.model.NegocioException;
import java.sql.SQLException;
import java.util.List;

public interface ICalzadoDAO {
    void guardarOActualizarCliente(Cliente cliente) throws SQLException;
    Cliente buscarClientePorRut(String rut) throws SQLException, NegocioException;
    boolean insertar(Calzado calzado) throws SQLException;
    boolean actualizar(Calzado calzado) throws SQLException;
    boolean eliminar(String codigoOrden) throws SQLException;
    List<Calzado> listarTodos() throws SQLException, NegocioException;
}