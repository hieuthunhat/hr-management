package com.hieuthunhat.hrm.daos;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import com.hieuthunhat.hrm.models.Account;

/**
 * RowMapper implementation for mapping rows of a ResultSet to Account objects.
 * This class is used to convert the result of a SQL query into Account objects.
 * It implements the RowMapper interface provided by Spring JDBC.
 * The mapRow method is called for each row in the ResultSet, and it creates a new Account object, populates its fields with the data from the ResultSet, and returns it.
 * AccountRowMapper
 */
@Component
public class AccountRowMapper implements RowMapper<Account> {
  @Override
  public Account mapRow(ResultSet rs, int rowNum) throws SQLException {
    Account account = new Account();
    account.setId(rs.getLong("id"));
    account.setUsername(rs.getString("username"));
    account.setPassword(rs.getString("password"));
    account.setRole(rs.getString("role"));
    account.setActive(rs.getBoolean("is_active"));
    account.setLocked(rs.getBoolean("is_locked"));
    account.setEmail(rs.getString("email"));
    return account;
  }

}
