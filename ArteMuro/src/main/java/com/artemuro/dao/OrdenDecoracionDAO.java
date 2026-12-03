package com.artemuro.dao;

import com.artemuro.model.OrdenDecoracion;
import com.artemuro.model.Pintura;
import com.artemuro.model.Vinilo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class OrdenDecoracionDAO {

    public void guardar(OrdenDecoracion orden) throws SQLException {
        String sqlOrden = "INSERT INTO ORDEN_DECORACION (CODIGO, TIPO, DESCRIPCION, CANTIDAD_SECTORES, ESTADO, CLIENTE_CODIGO) VALUES (?, ?, ?, ?, ?, ?)";
        String sqlPintura = "INSERT INTO PINTURA (ORDEN_CODIGO, METROS_CUADRADOS, SUPERFICIE) VALUES (?, ?, ?)";
        String sqlVinilo = "INSERT INTO VINILO (ORDEN_CODIGO, MATERIAL, ACABADO) VALUES (?, ?, ?)";

        Connection conn = null;
        try {
            conn = ConexionDB.getConnection();
            conn.setAutoCommit(false);

            String tipo = (orden instanceof Pintura) ? "PINTURA" : "VINILO";

            try (PreparedStatement psOrden = conn.prepareStatement(sqlOrden)) {
                psOrden.setString(1, orden.getCodigo());
                psOrden.setString(2, tipo);
                psOrden.setString(3, orden.getDescripcion());
                psOrden.setInt(4, orden.getCantidadSectores());
                psOrden.setString(5, orden.getEstado());
                psOrden.setString(6, orden.getCliente().getCodigo());
                psOrden.executeUpdate();
            }

            if (orden instanceof Pintura p) {
                try (PreparedStatement psPintura = conn.prepareStatement(sqlPintura)) {
                    psPintura.setString(1, p.getCodigo());
                    psPintura.setInt(2, p.getMetrosCuadrados());
                    psPintura.setString(3, p.getTipoSuperficie());
                    psPintura.executeUpdate();
                }
            } else if (orden instanceof Vinilo v) {
                try (PreparedStatement psVinilo = conn.prepareStatement(sqlVinilo)) {
                    psVinilo.setString(1, v.getCodigo());
                    psVinilo.setString(2, v.getMaterial());
                    psVinilo.setString(3, v.getAcabado());
                    psVinilo.executeUpdate();
                }
            }

            conn.commit();
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    e.addSuppressed(ex);
                }
            }
            throw e;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    public void actualizar(OrdenDecoracion orden) throws SQLException {
        String sqlOrden = "UPDATE ORDEN_DECORACION SET DESCRIPCION = ?, CANTIDAD_SECTORES = ?, ESTADO = ?, CLIENTE_CODIGO = ? WHERE CODIGO = ?";
        String sqlPintura = "UPDATE PINTURA SET METROS_CUADRADOS = ?, SUPERFICIE = ? WHERE ORDEN_CODIGO = ?";
        String sqlVinilo = "UPDATE VINILO SET MATERIAL = ?, ACABADO = ? WHERE ORDEN_CODIGO = ?";

        Connection conn = null;
        try {
            conn = ConexionDB.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement psOrden = conn.prepareStatement(sqlOrden)) {
                psOrden.setString(1, orden.getDescripcion());
                psOrden.setInt(2, orden.getCantidadSectores());
                psOrden.setString(3, orden.getEstado());
                psOrden.setString(4, orden.getCliente().getCodigo());
                psOrden.setString(5, orden.getCodigo());
                psOrden.executeUpdate();
            }

            if (orden instanceof Pintura p) {
                try (PreparedStatement psPintura = conn.prepareStatement(sqlPintura)) {
                    psPintura.setInt(1, p.getMetrosCuadrados());
                    psPintura.setString(2, p.getTipoSuperficie());
                    psPintura.setString(3, p.getCodigo());
                    psPintura.executeUpdate();
                }
            } else if (orden instanceof Vinilo v) {
                try (PreparedStatement psVinilo = conn.prepareStatement(sqlVinilo)) {
                    psVinilo.setString(1, v.getMaterial());
                    psVinilo.setString(2, v.getAcabado());
                    psVinilo.setString(3, v.getCodigo());
                    psVinilo.executeUpdate();
                }
            }

            conn.commit();
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    e.addSuppressed(ex);
                }
            }
            throw e;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }
}
