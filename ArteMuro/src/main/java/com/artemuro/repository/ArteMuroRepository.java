package com.artemuro.repository;

import com.artemuro.dao.ClienteDAO;
import com.artemuro.dao.OrdenDecoracionDAO;
import com.artemuro.exception.PersistenciaException;
import com.artemuro.exception.ReglaNegocioException;
import com.artemuro.model.Cliente;
import com.artemuro.model.OrdenDecoracion;

import java.util.List;

public class ArteMuroRepository {
    private static final int MAX_SOLICITUDES_POR_CLIENTE = 5;
    private final OrdenDecoracionDAO ordenDAO;
    private final ClienteDAO clienteDAO;

    public ArteMuroRepository(OrdenDecoracionDAO ordenDAO, ClienteDAO clienteDAO) {
        this.ordenDAO = ordenDAO;
        this.clienteDAO = clienteDAO;
    }

    public List<OrdenDecoracion> obtenerTodasLasOrdenes() throws PersistenciaException {
        return ordenDAO.listarTodas();
    }

    public List<Cliente> obtenerTodosLosClientes() throws PersistenciaException {
        return clienteDAO.listarTodos();
    }

    public void registrarOrden(OrdenDecoracion nuevaOrden, boolean esClienteNuevo)
            throws ReglaNegocioException, PersistenciaException {

        if (ordenDAO.buscarPorCodigo(nuevaOrden.getCodigo()).isPresent()) {
            throw new ReglaNegocioException("Ya existe una solicitud con el código " + nuevaOrden.getCodigo() + ".");
        }

        Cliente cliente = nuevaOrden.getCliente();
        if (esClienteNuevo) {
            if (clienteDAO.buscarPorCodigo(cliente.getCodigo()).isPresent()) {
                throw new ReglaNegocioException("Ya existe un cliente registrado con el código " + cliente.getCodigo() + ".");
            }
            clienteDAO.insertar(cliente);
        } else {
            long totalSolicitudesCliente = contarSolicitudesPorCliente(cliente.getCodigo());
            if (totalSolicitudesCliente >= MAX_SOLICITUDES_POR_CLIENTE) {
                throw new ReglaNegocioException(
                        "Regla R2: El cliente " + cliente.getCodigo() + " ya alcanzó el límite máximo de "
                                + MAX_SOLICITUDES_POR_CLIENTE + " solicitudes registradas."
                );
            }
        }

        ordenDAO.guardar(nuevaOrden);
    }

    public void actualizarOrden(OrdenDecoracion orden) throws PersistenciaException {
        ordenDAO.actualizar(orden);
    }

    public void eliminarOrden(String codigoOrden) throws PersistenciaException {
        ordenDAO.eliminar(codigoOrden);
    }

    private long contarSolicitudesPorCliente(String codigoCliente) throws PersistenciaException {
        return ordenDAO.listarTodas().stream()
                .filter(o -> o.getCliente().getCodigo().equals(codigoCliente))
                .count();
    }
}