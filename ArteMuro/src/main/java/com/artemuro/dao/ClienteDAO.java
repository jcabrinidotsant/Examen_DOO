package com.artemuro.dao;

import com.artemuro.exception.PersistenciaException;
import com.artemuro.exception.ValidacionException;
import com.artemuro.model.Cliente;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ClienteDAO {

    public List<Cliente> listarTodos() throws PersistenciaException {
        List<Cliente> lista = new ArrayList<>();
        String sql = "SELECT CODIGO, NOMBRE, CORREO FROM CLIENTE ORDER BY CODIGO";

        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(new Cliente(
                        rs.getString("CODIGO"),
                        rs.getString("NOMBRE"),
                        rs.getString("CORREO")
                ));
            }
            return lista;
        } catch (SQLException | ValidacionException e) {
            throw new PersistenciaException("Error al listar clientes: " + e.getMessage(), e);
        }
    }

    public Optional<Cliente> buscarPorCodigo(String codigo) throws PersistenciaException {
        String sql = "SELECT CODIGO, NOMBRE, CORREO FROM CLIENTE WHERE CODIGO = ?";

        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new Cliente(
                            rs.getString("CODIGO"),
                            rs.getString("NOMBRE"),
                            rs.getString("CORREO")
                    ));
                }
            }
            return Optional.empty();
        } catch (SQLException | ValidacionException e) {
            throw new PersistenciaException("Error al buscar cliente: " + e.getMessage(), e);
        }
    }

    public void insertar(Cliente cliente) throws PersistenciaException {
        String sql = "INSERT INTO CLIENTE (CODIGO, NOMBRE, CORREO) VALUES (?, ?, ?)";

        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, cliente.getCodigo());
            ps.setString(2, cliente.getNombre());
            ps.setString(3, cliente.getCorreo());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al registrar cliente: " + e.getMessage(), e);
        }
    }
}