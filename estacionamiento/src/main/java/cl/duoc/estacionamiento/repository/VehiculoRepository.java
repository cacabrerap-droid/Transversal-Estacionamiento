package cl.duoc.estacionamiento.repository;

import cl.duoc.estacionamiento.dao.*;
import cl.duoc.estacionamiento.model.Vehiculo;
import java.util.ArrayList;
import java.util.List;

public class VehiculoRepository {
    private final VehiculoDao dao;
    private final List<Vehiculo> vehiculos = new ArrayList<>();

    public VehiculoRepository(VehiculoDao dao) {
        this.dao = dao;
    }

    public void cargar() throws PersistenciaException {
        List<Vehiculo> leidos = dao.obtenerTodos();
        vehiculos.clear();
        vehiculos.addAll(leidos);
    }

    public void guardar(Vehiculo v) throws PersistenciaException {
        if (v.getId() == 0) {
            dao.insertar(v);
            vehiculos.add(v);
        } else {
            dao.actualizar(v);
            vehiculos.replaceAll(actual -> actual.getId() == v.getId() ? v : actual);
        }
    }

    public void eliminar(long id) throws PersistenciaException {
        dao.eliminar(id);
        vehiculos.removeIf(v -> v.getId() == id);
    }

    public List<Vehiculo> buscar(String texto) {
        return buscar(texto, null);
    }

    // Sobrecarga: permite filtrar además por tipo.
    public List<Vehiculo> buscar(String texto, String tipo) {
        String criterio = texto.trim().toLowerCase();
        return vehiculos.stream()
                .filter(v -> tipo == null || v.getTipo().equals(tipo))
                .filter(v -> v.getCodigo().toLowerCase().contains(criterio)
                        || v.getPatente().toLowerCase().contains(criterio))
                .toList();
    }
}
