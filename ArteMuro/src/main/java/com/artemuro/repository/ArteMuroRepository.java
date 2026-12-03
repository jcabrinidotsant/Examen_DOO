package com.artemuro.repository;

import com.artemuro.dao.OrdenDecoracionDAO;
import com.artemuro.exception.ReglaNegocioException;
import com.artemuro.model.OrdenDecoracion;

import java.sql.SQLException;
import java.util.List;

public class ArteMuroRepository {
    private static final int MAX_ORDENES_ACTIVAS = 5;
    private final OrdenDecoracionDAO ordenDAO;

    public ArteMuroRepository(OrdenDecoracionDAO ordenDAO) {
        this.ordenDAO = ordenDAO;
    }

    public void registrarOrden(OrdenDecoracion nuevaOrden) throws ReglaNegocioException, SQLException {
        String codigoCliente = nuevaOrden.getCliente().getCodigo();
        long ordenesActivas = contarOrdenesActivasPorCliente(codigoCliente);

        if (ordenesActivas >= MAX_ORDENES_ACTIVAS) {
            throw new ReglaNegocioException(
                    "Regla R2: El cliente " + codigoCliente + " ya alcanzó el límite máximo de "
                            + MAX_ORDENES_ACTIVAS + " órdenes activas (Pendiente o En proceso)."
            );
        }

        ordenDAO.guardar(nuevaOrden);
    }

    public void actualizarOrden(OrdenDecoracion orden) throws SQLException {
        ordenDAO.actualizar(orden);
    }

    private long contarOrdenesActivasPorCliente(String codigoCliente) throws SQLException {
        List<OrdenDecoracion> todas = ordenDAO.listarTodas();
        return todas.stream()
                .filter(o -> o.getCliente().getCodigo().equals(codigoCliente))
                .filter(o -> o.getEstado().equals("Pendiente") || o.getEstado().equals("En proceso"))
                .count();
    }
}