package com.example.aquasur_et.dao;

import java.sql.SQLException;
import java.util.ArrayList;

public interface ICrudable<T> {
    public void create(T t) throws SQLException;
    public ArrayList<T> read() throws SQLException;
    public void update(T t) throws SQLException;
    public void delete(T t) throws SQLException;
}