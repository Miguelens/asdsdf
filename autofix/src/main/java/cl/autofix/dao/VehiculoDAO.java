package cl.autofix.dao;

import java.sql.SQLException;
import java.util.List;

public interface VehiculoDAO<T> {

List<T> obtenerTodos() throws SQLException;

void insertar(T objeto) throws SQLException;

void actualizar(T objeto) throws SQLException;

void eliminar(int id) throws SQLException;
}
