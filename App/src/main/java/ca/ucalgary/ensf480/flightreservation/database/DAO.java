package ca.ucalgary.ensf480.flightreservation.database;

import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * This is the interface for all objects that modify the database. This implements the Data Access Object design pattern
 *
 *
 * @version 1.0
 * @date 2026-11-24
 * @since 1.0
 */

public interface DAO<T> {
    /**
     * common interface for pushing data to the database
     *
     * @param elem
     */
    void add(T elem);

    /**
     * common interface for updating data in the database
     *
     * @param elem
     */
    void update(T elem);

    /**
     * common interface for creating a result from the database
     *
     * @param result
     * @return T
     * @throws SQLException
     */
    T createFromResultSet(ResultSet result) throws SQLException;
}
