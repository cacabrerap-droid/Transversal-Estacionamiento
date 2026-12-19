package cl.duoc.estacionamiento.dao;

import cl.duoc.estacionamiento.conexion.ConexionBD;
import cl.duoc.estacionamiento.model.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VehiculoDaoMySQL implements VehiculoDao {
    private static final int TIPO_AUTOMOVIL = 1;
    private static final int TIPO_MOTOCICLETA = 2;
    private static final String SQL_SELECT =
            "SELECT id, id_tipo, codigo, patente, puertas, cilindrada_cc FROM vehiculo ORDER BY id";
    private static final String SQL_INSERT =
            "INSERT INTO vehiculo (id_tipo, codigo, patente, puertas, cilindrada_cc) VALUES (?,?,?,?,?)";
    private static final String SQL_UPDATE =
            "UPDATE vehiculo SET id_tipo=?, codigo=?, patente=?, puertas=?, cilindrada_cc=? WHERE id=?";
    private static final String SQL_DELETE = "DELETE FROM vehiculo WHERE id=?";

    @Override
    public List<Vehiculo> obtenerTodos() throws PersistenciaException {
        List<Vehiculo> lista = new ArrayList<>();
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_SELECT);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String codigo = rs.getString("codigo");
                String patente = rs.getString("patente");
                Vehiculo v = switch (rs.getInt("id_tipo")) {
                    case TIPO_AUTOMOVIL -> new Automovil(codigo, patente, rs.getInt("puertas"));
                    case TIPO_MOTOCICLETA -> new Motocicleta(codigo, patente, rs.getInt("cilindrada_cc"));
                    default -> throw new IllegalArgumentException("tipo desconocido");
                };
                v.setId(rs.getLong("id"));
                lista.add(v);
            }
        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException("No se pudo listar: " + e.getMessage(), e);
        }
        return lista;
    }

    @Override
    public void insertar(Vehiculo v) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {
            asignar(ps, v);
            verificar(ps.executeUpdate());
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    v.setId(claves.getLong(1));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo insertar: " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(Vehiculo v) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_UPDATE)) {
            asignar(ps, v);
            ps.setLong(6, v.getId());
            verificar(ps.executeUpdate());
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo actualizar: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(long id) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_DELETE)) {
            ps.setLong(1, id);
            verificar(ps.executeUpdate());
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo eliminar: " + e.getMessage(), e);
        }
    }

    private void verificar(int filas) throws PersistenciaException {
        if (filas != 1) {
            throw new PersistenciaException("La operación no afectó ningún registro.");
        }
    }

    private void asignar(PreparedStatement ps, Vehiculo v) throws SQLException {
        ps.setString(2, v.getCodigo());
        ps.setString(3, v.getPatente());
        ps.setNull(4, Types.INTEGER);
        ps.setNull(5, Types.INTEGER);
        if (v instanceof Automovil a) {
            ps.setInt(1, TIPO_AUTOMOVIL);
            ps.setInt(4, a.getPuertas());
        } else if (v instanceof Motocicleta m) {
            ps.setInt(1, TIPO_MOTOCICLETA);
            ps.setInt(5, m.getCilindradaCc());
        }
    }
}
