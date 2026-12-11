package cl.duoc.tecnorescate_grupo7.dao;

import cl.duoc.tecnorescate_grupo7.exception.PersistenciaException;
import cl.duoc.tecnorescate_grupo7.model.Solicitante;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SolicitanteMySQLDAO implements SolicitanteDAO {

    @Override
    public List<Solicitante> obtenerTodos() throws PersistenciaException {
        List<Solicitante> lista = new ArrayList<>();
        String sql = "SELECT codigo, nombre, correo FROM solicitante ORDER BY codigo";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Solicitante(rs.getString("codigo"), rs.getString("nombre"), rs.getString("correo")));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al leer los solicitantes: " + e.getMessage());
        }
        return lista;
    }

    @Override
    public void insertar(Solicitante s) throws PersistenciaException {
        String sql = "INSERT INTO solicitante (codigo, nombre, correo) VALUES (?, ?, ?)";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, s.getCodigo());
            ps.setString(2, s.getNombre());
            ps.setString(3, s.getCorreo());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al registrar el solicitante: " + e.getMessage());
        }
    }
}