package com.clinica.db;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Responsável por criar/reaproveitar a conexão com o banco H2 e garantir
 * que as tabelas existam (executando o schema.sql na primeira execução).
 *
 * Banco de dados: arquivo local "clinica.mv.db", criado na pasta do projeto.
 * Não é necessário instalar nenhum servidor de banco de dados.
 */
public final class ConnectionFactory {

    private static final String URL = "jdbc:h2:file:./clinica;AUTO_SERVER=TRUE";
    private static final String USER = "sa";
    private static final String PASSWORD = "";

    private static Connection connection;

    private ConnectionFactory() {
    }

    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                Class.forName("org.h2.Driver");
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
                inicializarEsquema(connection);
            }
            return connection;
        } catch (ClassNotFoundException | SQLException e) {
            throw new RuntimeException("Erro ao conectar ao banco de dados: " + e.getMessage(), e);
        }
    }

    private static void inicializarEsquema(Connection conn) {
        try (InputStream in = ConnectionFactory.class.getClassLoader().getResourceAsStream("schema.sql")) {
            String sql;
            if (in != null) {
                sql = new String(in.readAllBytes());
            } else {
                // Fallback: caso o classpath não contenha o resource (execução fora do jar empacotado)
                Path fallback = Paths.get("src/main/resources/schema.sql");
                sql = Files.readString(fallback);
            }
            try (Statement stmt = conn.createStatement()) {
                for (String comando : sql.split(";")) {
                    if (!comando.isBlank()) {
                        stmt.execute(comando);
                    }
                }
            }
        } catch (IOException | SQLException e) {
            throw new RuntimeException("Erro ao inicializar o esquema do banco: " + e.getMessage(), e);
        }
    }

    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            System.err.println("Erro ao fechar conexão: " + e.getMessage());
        }
    }
}
