package com.smartlibrary.dao;

import java.util.List;

/**
 * Generic Data Access Object interface defining standard CRUD operations.
 * Assigned to: KM (Database Lead)
 *
 * @param <T> Model type
 * @param <K> Primary Key type
 */
public interface BaseDAO<T, K> {
    // Methods to define:
    // boolean insert(T entity);
    // boolean update(T entity);
    // boolean delete(K id);
    // T findById(K id);
    // List<T> findAll();
}

