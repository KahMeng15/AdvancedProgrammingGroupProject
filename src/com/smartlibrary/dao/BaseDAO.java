package com.smartlibrary.dao;

import java.util.List;
import java.util.Optional;

/**
 * Generic Data Access Object interface defining standard CRUD operations.
 * Assigned to: KM (Database Lead)
 *
 * @param <T> Model type
 * @param <K> Primary Key type
 */

public interface BaseDAO<T, K> {
    boolean insert(T entity);
    boolean update(T entity);
    boolean delete(K id);
    Optional<T> findById(K id);
    List<T> findAll();
}

