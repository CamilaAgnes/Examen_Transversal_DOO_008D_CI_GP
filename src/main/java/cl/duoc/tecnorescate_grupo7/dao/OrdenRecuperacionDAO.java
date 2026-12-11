package cl.duoc.tecnorescate_grupo7.dao;

import cl.duoc.tecnorescate_grupo7.exception.PersistenciaException;
import cl.duoc.tecnorescate_grupo7.model.OrdenRecuperacion;
import java.util.List;

public interface OrdenRecuperacionDAO {
    List<OrdenRecuperacion> obtenerTodos() throws PersistenciaException;
    void insertar(OrdenRecuperacion o) throws PersistenciaException;
    void actualizar(OrdenRecuperacion o) throws PersistenciaException;
    void eliminar(int id) throws PersistenciaException;
    boolean existeCodigo(String codigo) throws PersistenciaException;
    int contarPorSolicitante(String codigoSolicitante) throws PersistenciaException;
}