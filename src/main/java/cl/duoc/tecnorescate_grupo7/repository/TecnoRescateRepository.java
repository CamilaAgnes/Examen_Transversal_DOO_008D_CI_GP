package cl.duoc.tecnorescate_grupo7.repository;

import cl.duoc.tecnorescate_grupo7.dao.OrdenRecuperacionDAO;
import cl.duoc.tecnorescate_grupo7.dao.SolicitanteDAO;
import cl.duoc.tecnorescate_grupo7.exception.PersistenciaException;
import cl.duoc.tecnorescate_grupo7.model.OrdenRecuperacion;
import cl.duoc.tecnorescate_grupo7.model.Solicitante;

import java.util.ArrayList;
import java.util.List;

public class TecnoRescateRepository {
    private final OrdenRecuperacionDAO ordenDAO;
    private final SolicitanteDAO solicitanteDAO;

    public TecnoRescateRepository(OrdenRecuperacionDAO ordenDAO, SolicitanteDAO solicitanteDAO) {
        this.ordenDAO = ordenDAO;
        this.solicitanteDAO = solicitanteDAO;
    }

    public List<OrdenRecuperacion> obtenerOrdenes() throws PersistenciaException {
        return ordenDAO.obtenerTodos();
    }

    public List<Solicitante> obtenerSolicitantes() throws PersistenciaException {
        return solicitanteDAO.obtenerTodos();
    }

    public OrdenRecuperacion buscar(String codigo) throws PersistenciaException {
        for (OrdenRecuperacion o : ordenDAO.obtenerTodos()) {
            if (o.getCodigo().equalsIgnoreCase(codigo)) {
                return o;
            }
        }
        return null;
    }

    public List<OrdenRecuperacion> buscar(Solicitante solicitante) throws PersistenciaException {
        List<OrdenRecuperacion> resultado = new ArrayList<>();
        for (OrdenRecuperacion o : ordenDAO.obtenerTodos()) {
            if (o.getSolicitante().getCodigo().equals(solicitante.getCodigo())) {
                resultado.add(o);
            }
        }
        return resultado;
    }

    public void registrar(OrdenRecuperacion orden, boolean solicitanteNuevo) throws PersistenciaException {
        if (buscar(orden.getCodigo()) != null) {
            throw new IllegalArgumentException("El código " + orden.getCodigo() + " ya está registrado.");
        }
        if (solicitanteNuevo) {
            for (Solicitante s : solicitanteDAO.obtenerTodos()) {
                if (s.getCodigo().equals(orden.getSolicitante().getCodigo())) {
                    throw new IllegalArgumentException("El solicitante " + s.getCodigo() + " ya existe.");
                }
            }
            solicitanteDAO.insertar(orden.getSolicitante());
        } else {
            verificarLimite(orden.getSolicitante());
        }
        ordenDAO.insertar(orden);
    }

    public void actualizar(OrdenRecuperacion orden, String codigoSolicitanteAnterior) throws PersistenciaException {
        if (!orden.getSolicitante().getCodigo().equals(codigoSolicitanteAnterior)) {
            verificarLimite(orden.getSolicitante());
        }
        ordenDAO.actualizar(orden);
    }

    public void eliminar(int id) throws PersistenciaException {
        ordenDAO.eliminar(id);
    }

    public double calcularValorTotal(List<OrdenRecuperacion> ordenes) {
        double total = 0;
        for (OrdenRecuperacion o : ordenes) {
            total += o.calcularValor();
        }
        return total;
    }

    private void verificarLimite(Solicitante solicitante) throws PersistenciaException {
        if (buscar(solicitante).size() >= 5) {
            throw new IllegalArgumentException("El solicitante " + solicitante.getNombre()
                    + " ya tiene 5 solicitudes, que es el máximo permitido.");
        }
    }
}
