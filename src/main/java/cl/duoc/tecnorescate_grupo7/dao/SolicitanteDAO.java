package cl.duoc.tecnorescate_grupo7.dao;

import cl.duoc.tecnorescate_grupo7.exception.PersistenciaException;
import cl.duoc.tecnorescate_grupo7.model.Solicitante;
import java.util.List;

public interface SolicitanteDAO {
    List<Solicitante> obtenerTodos() throws PersistenciaException;
    void insertar(Solicitante s) throws PersistenciaException;
}