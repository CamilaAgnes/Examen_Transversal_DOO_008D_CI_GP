package cl.duoc.tecnorescate_grupo7.dao;

import cl.duoc.tecnorescate_grupo7.exception.PersistenciaException;
import cl.duoc.tecnorescate_grupo7.model.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrdenRecuperacionMySQLDAO implements OrdenRecuperacionDAO {

    @Override
    public List<OrdenRecuperacion> obtenerTodos() throws PersistenciaException {
        List<OrdenRecuperacion> lista = new ArrayList<>();
        String sql = "SELECT o.id, o.id_tipo, o.codigo, o.descripcion, o.cantidad_equipos, o.estado, " +
                "s.codigo AS cod_sol, s.nombre, s.correo, " +
                "d.gigabytes, d.prioridad, m.medio, m.entrega " +
                "FROM orden_recuperacion o " +
                "JOIN solicitante s ON o.codigo_solicitante = s.codigo " +
                "LEFT JOIN recuperacion_disco d ON o.id = d.id_orden " +
                "LEFT JOIN recuperacion_memoria m ON o.id = m.id_orden " +
                "ORDER BY o.id ASC";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Solicitante sol = new Solicitante(rs.getString("cod_sol"), rs.getString("nombre"), rs.getString("correo"));
                int id = rs.getInt("id");
                int idTipo = rs.getInt("id_tipo");
                String codigo = rs.getString("codigo");
                String descripcion = rs.getString("descripcion");
                int cantidad = rs.getInt("cantidad_equipos");
                String estado = rs.getString("estado");

                if (idTipo == 1) {
                    lista.add(new RecuperacionDisco(id, codigo, descripcion, cantidad, estado, sol,
                            rs.getInt("gigabytes"), rs.getString("prioridad")));
                } else if (idTipo == 2) {
                    lista.add(new RecuperacionMemoria(id, codigo, descripcion, cantidad, estado, sol,
                            rs.getString("medio"), rs.getString("entrega")));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al leer la información: No fue posible conectarse o consultar la base de datos.");
        }
        return lista;
    }

    @Override
    public void insertar(OrdenRecuperacion o) throws PersistenciaException {
        String sqlOrden = "INSERT INTO orden_recuperacion (id_tipo, codigo, descripcion, cantidad_equipos, estado, codigo_solicitante) VALUES (?, ?, ?, ?, ?, ?)";
        String sqlDisco = "INSERT INTO recuperacion_disco (id_orden, gigabytes, prioridad) VALUES (?, ?, ?)";
        String sqlMemoria = "INSERT INTO recuperacion_memoria (id_orden, medio, entrega) VALUES (?, ?, ?)";
        Connection conn = null;
        try {
            conn = ConexionBD.obtenerConexion();
            conn.setAutoCommit(false);
            int idTipo = (o instanceof RecuperacionDisco) ? 1 : 2;
            int idGenerado = 0;

            try (PreparedStatement ps = conn.prepareStatement(sqlOrden, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, idTipo);
                ps.setString(2, o.getCodigo());
                ps.setString(3, o.getDescripcion());
                ps.setInt(4, o.getCantidadEquipos());
                ps.setString(5, o.getEstado());
                ps.setString(6, o.getSolicitante().getCodigo());
                int filas = ps.executeUpdate();
                if (filas == 0) {
                    throw new SQLException("No se registró la solicitud.");
                }
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        idGenerado = rs.getInt(1);
                        o.setId(idGenerado);
                    }
                }
            }

            if (o instanceof RecuperacionDisco d) {
                try (PreparedStatement ps = conn.prepareStatement(sqlDisco)) {
                    ps.setInt(1, idGenerado);
                    ps.setInt(2, d.getGigabytes());
                    ps.setString(3, d.getPrioridad());
                    ps.executeUpdate();
                }
            } else if (o instanceof RecuperacionMemoria m) {
                try (PreparedStatement ps = conn.prepareStatement(sqlMemoria)) {
                    ps.setInt(1, idGenerado);
                    ps.setString(2, m.getMedio());
                    ps.setString(3, m.getEntrega());
                    ps.executeUpdate();
                }
            }
            conn.commit();
        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) {}
            }
            throw new PersistenciaException("Error al registrar la solicitud: " + e.getMessage());
        } finally {
            ConexionBD.cerrarConexion(conn);
        }
    }

    @Override
    public void actualizar(OrdenRecuperacion o) throws PersistenciaException {
        String sqlOrden = "UPDATE orden_recuperacion SET descripcion = ?, cantidad_equipos = ?, estado = ?, codigo_solicitante = ? WHERE id = ?";
        String sqlDisco = "UPDATE recuperacion_disco SET gigabytes = ?, prioridad = ? WHERE id_orden = ?";
        String sqlMemoria = "UPDATE recuperacion_memoria SET medio = ?, entrega = ? WHERE id_orden = ?";
        Connection conn = null;
        try {
            conn = ConexionBD.obtenerConexion();
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(sqlOrden)) {
                ps.setString(1, o.getDescripcion());
                ps.setInt(2, o.getCantidadEquipos());
                ps.setString(3, o.getEstado());
                ps.setString(4, o.getSolicitante().getCodigo());
                ps.setInt(5, o.getId());
                int filas = ps.executeUpdate();
                if (filas == 0) {
                    throw new SQLException("La solicitud no existe.");
                }
            }

            if (o instanceof RecuperacionDisco d) {
                try (PreparedStatement ps = conn.prepareStatement(sqlDisco)) {
                    ps.setInt(1, d.getGigabytes());
                    ps.setString(2, d.getPrioridad());
                    ps.setInt(3, d.getId());
                    ps.executeUpdate();
                }
            } else if (o instanceof RecuperacionMemoria m) {
                try (PreparedStatement ps = conn.prepareStatement(sqlMemoria)) {
                    ps.setString(1, m.getMedio());
                    ps.setString(2, m.getEntrega());
                    ps.setInt(3, m.getId());
                    ps.executeUpdate();
                }
            }
            conn.commit();
        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) {}
            }
            throw new PersistenciaException("Error al actualizar la solicitud: " + e.getMessage());
        } finally {
            ConexionBD.cerrarConexion(conn);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        String sql = "DELETE FROM orden_recuperacion WHERE id = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new SQLException("La solicitud no existe.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar la solicitud: " + e.getMessage());
        }
    }

    @Override
    public boolean existeCodigo(String codigo) throws PersistenciaException {
        String sql = "SELECT COUNT(*) FROM orden_recuperacion WHERE codigo = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al validar el código: " + e.getMessage());
        }
    }
    @Override
    public int contarPorSolicitante(String codigoSolicitante) throws PersistenciaException {
        String sql = "SELECT COUNT(*) FROM orden_recuperacion WHERE codigo_solicitante = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigoSolicitante);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al contar solicitudes: " + e.getMessage());
        }
    }
}