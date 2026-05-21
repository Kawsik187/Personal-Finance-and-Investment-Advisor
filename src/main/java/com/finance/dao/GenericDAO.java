package com.finance.dao;

import java.sql.SQLException;
import java.util.List;

public interface GenericDAO<T> {
    boolean add(T t) throws SQLException;

    T getById(int id) throws SQLException;

    List<T> getAll() throws SQLException;

    boolean update(T t) throws SQLException;

    boolean delete(int id) throws SQLException;
}
