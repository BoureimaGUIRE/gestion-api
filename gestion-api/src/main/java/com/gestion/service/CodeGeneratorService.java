package com.gestion.service;

import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Types;

@Service
public class CodeGeneratorService {

    private final DataSource dataSource;

    public CodeGeneratorService(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public String generateCode(String entityName) {
        try (Connection connection = dataSource.getConnection();
             CallableStatement statement = connection.prepareCall("{call generate_code(?, ?)}")) {
            statement.setString(1, entityName);
            statement.registerOutParameter(2, Types.VARCHAR);
            statement.execute();
            return statement.getString(2);
        } catch (SQLException e) {
            throw new IllegalStateException("Impossible de generer le code pour " + entityName, e);
        }
    }
}
