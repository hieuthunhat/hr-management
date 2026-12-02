package com.hieuthunhat.hrm.daos;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import com.hieuthunhat.hrm.models.Account;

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
