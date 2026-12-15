package cl.duoc.sneakerlab.repository;

import cl.duoc.sneakerlab.dao.ICalzadoDAO;
import cl.duoc.sneakerlab.model.Calzado;
import cl.duoc.sneakerlab.model.Cliente;
import cl.duoc.sneakerlab.model.NegocioException;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.sql.SQLException;
import java.util.List;
import java.util.stream.Collectors;

public class SneakerRepository {
    private final ICalzadoDAO calzadoDAO;
    private final ObservableList<Calzado> listaCalzados;

    public SneakerRepository(ICalzadoDAO calzadoDAO) {
        this.calzadoDAO = calzadoDAO;
        this.listaCalzados = FXCollections.observableArrayList();
    }

    public ObservableList<Calzado> obtenerTodos() throws SQLException, NegocioException {
        listaCalzados.setAll(calzadoDAO.listarTodos());
        recalcularDescuentosR4();
        return listaCalzados;
    }

    public Cliente buscarClientePorRut(String rut) throws SQLException, NegocioException {
        return calzadoDAO.buscarClientePorRut(rut);
    }

    public void registrarCalzado(Calzado nuevo) throws SQLException, NegocioException {
        boolean existe = listaCalzados.stream()
                .anyMatch(c -> c.getCodigoOrden().equalsIgnoreCase(nuevo.getCodigoOrden()));
        if (existe) {
            throw new NegocioException("Ya existe una orden registrada con el código " + nuevo.getCodigoOrden());
        }
        if (calzadoDAO.insertar(nuevo)) {
            listaCalzados.add(nuevo);
            recalcularDescuentosR4();
        }
    }

    public void actualizarCalzado(Calzado editado) throws SQLException, NegocioException {
        if (calzadoDAO.actualizar(editado)) {
            for (int i = 0; i < listaCalzados.size(); i++) {
                if (listaCalzados.get(i).getCodigoOrden().equals(editado.getCodigoOrden())) {
                    listaCalzados.set(i, editado);
                    break;
                }
            }
            recalcularDescuentosR4();
        }
    }

    public void eliminarCalzado(Calzado seleccionado) throws SQLException, NegocioException {
        if (calzadoDAO.eliminar(seleccionado.getCodigoOrden())) {
            listaCalzados.remove(seleccionado);
            recalcularDescuentosR4();
        }
    }

    private void recalcularDescuentosR4() throws SQLException {
        var agrupadoPorRut = listaCalzados.stream()
                .collect(Collectors.groupingBy(c -> c.getCliente().getRut()));

        for (var entrada : agrupadoPorRut.entrySet()) {
            List<Calzado> paresCliente = entrada.getValue();
            boolean aplicaDescuento = paresCliente.size() >= 3;

            for (Calzado c : paresCliente) {
                if (c.isDescuentoAplicado() != aplicaDescuento) {
                    c.aplicarDescuento(aplicaDescuento);
                    calzadoDAO.actualizar(c);
                }
            }
        }
    }
}