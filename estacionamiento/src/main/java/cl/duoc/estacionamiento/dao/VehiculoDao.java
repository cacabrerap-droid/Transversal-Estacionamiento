package cl.duoc.estacionamiento.dao;

import cl.duoc.estacionamiento.model.Vehiculo;
import java.util.List;

public interface VehiculoDao {
    List<Vehiculo> obtenerTodos() throws PersistenciaException;
    void insertar(Vehiculo vehiculo) throws PersistenciaException;
    void actualizar(Vehiculo vehiculo) throws PersistenciaException;
    void eliminar(long id) throws PersistenciaException;
}
