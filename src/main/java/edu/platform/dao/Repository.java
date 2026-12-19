package edu.platform.dao;

import edu.platform.exception.DataAccessException;
import java.util.List;
import java.util.Optional;

/** Жалпыланған (generic) CRUD интерфейсі. */
public interface Repository<T> {
    T save(T entity) throws DataAccessException;                 // Create
    Optional<T> findById(int id) throws DataAccessException;     // Read
    List<T> findAll() throws DataAccessException;                // Read
    boolean update(T entity) throws DataAccessException;         // Update
    boolean delete(int id) throws DataAccessException;           // Delete
}
