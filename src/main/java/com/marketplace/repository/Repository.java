package com.marketplace.repository;

import java.util.List;
import java.util.Optional;

/**
 * Generic repository interface demonstrating Java Generics and Repository pattern.
 *
 * @param <T> The entity type
 * @param <ID> The entity primary key identifier type
 */
public interface Repository<T, ID> {
    T save(T entity);
    Optional<T> findById(ID id);
    List<T> findAll();
    boolean update(T entity);
    boolean deleteById(ID id);
}
