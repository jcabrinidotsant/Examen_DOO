package com.artemuro.dao;

import com.artemuro.exception.PersistenciaException;
import com.artemuro.exception.ValidacionException;
import com.artemuro.model.Cliente;
import com.artemuro.model.OrdenDecoracion;
import com.artemuro.model.Pintura;
import com.artemuro.model.Vinilo;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class OrdenDecoracionDAO {

    public List<OrdenDecoracion> listarTodas() throws PersistenciaException {
        List<OrdenDecoracion> ordenes = new ArrayList<>();
        String sql = """
                SELECT o.CODIGO, o.TIPO, o.DESCRIPCION, o.CANTIDAD_SECTORES, o.ESTADO,
                       c.CODIGO AS CLI_COD, c.NOMBRE AS CLI_NOM, c.CORREO AS CLI_COR,
                       p.METROS_CUADRADOS, p.SUPERFICIE,
                       v.MATERIAL, v.ACABADO
                FROM ORDEN_DECORACION o
                INNER JOIN CLIENTE c ON o.CLIENTE_CODIGO = c.CODIGO
                LEFT JOIN PINTURA p ON o.CODIGO = p.ORDEN_CODIGO
                LEFT JOIN VINILO v ON o.CODIGO = v.ORDEN_CODIGO
                ORDER BY o.CODIGO
                """;

        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                ordenes.add(mapearOrden(rs));
            }
            return ordenes;
        } catch (SQLException | ValidacionException e) {
            throw new PersistenciaException("Error al consultar solicitudes: " + e.getMessage(), e);
        }
    }

    public Optional<OrdenDecoracion> buscarPorCodigo(String codigo) throws PersistenciaException {
        String sql = """
                SELECT o.CODIGO, o.TIPO, o.DESCRIPCION, o.CANTIDAD_SECTORES, o.ESTADO,
                       c.CODIGO AS CLI_COD, c.NOMBRE AS CLI_NOM, c.CORREO AS CLI_COR,
                       p.METROS_CUADRADOS, p.SUPERFICIE,
                       v.MATERIAL, v.ACABADO
                FROM ORDEN_DECORACION o
                INNER JOIN CLIENTE c ON o.CLIENTE_CODIGO = c.CODIGO
                LEFT JOIN PINTURA p ON o.CODIGO = p.ORDEN_CODIGO
                LEFT JOIN VINILO v ON o.CODIGO = v.ORDEN_CODIGO
                WHERE o.CODIGO = ?
                """;

        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearOrden(rs));
                }
            }
            return Optional.empty();
        } catch (SQLException | ValidacionException e) {
            throw new PersistenciaException("Error al buscar solicitud: " + e.getMessage(), e);
        }
    }

    public void guardar(OrdenDecoracion orden) throws PersistenciaException {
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
            throw new PersistenciaException("Error transaccional al guardar orden: " + e.getMessage(), e);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ignored) {
                }
            }
        }
    }

    public void actualizar(OrdenDecoracion orden) throws PersistenciaException {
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
            throw new PersistenciaException("Error transaccional al actualizar orden: " + e.getMessage(), e);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ignored) {
                }
            }
        }
    }

    public void eliminar(String codigo) throws PersistenciaException {
        String sql = "DELETE FROM ORDEN_DECORACION WHERE CODIGO = ?";

        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigo);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar solicitud: " + e.getMessage(), e);
        }
    }

    private OrdenDecoracion mapearOrden(ResultSet rs) throws SQLException, ValidacionException {
        Cliente cliente = new Cliente(
                rs.getString("CLI_COD"),
                rs.getString("CLI_NOM"),
                rs.getString("CLI_COR")
        );

        String codigo = rs.getString("CODIGO");
        String tipo = rs.getString("TIPO");
        String descripcion = rs.getString("DESCRIPCION");
        int sectores = rs.getInt("CANTIDAD_SECTORES");
        String estado = rs.getString("ESTADO");

        if ("PINTURA".equalsIgnoreCase(tipo)) {
            return new Pintura(
                    codigo,
                    descripcion,
                    sectores,
                    estado,
                    cliente,
                    rs.getInt("METROS_CUADRADOS"),
                    rs.getString("SUPERFICIE")
            );
        } else {
            return new Vinilo(
                    codigo,
                    descripcion,
                    sectores,
                    estado,
                    cliente,
                    rs.getString("MATERIAL"),
                    rs.getString("ACABADO")
            );
        }
    }
}