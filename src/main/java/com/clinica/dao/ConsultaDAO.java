package com.clinica.dao;

import com.clinica.db.ConnectionFactory;
import com.clinica.model.Consulta;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ConsultaDAO {

    public Consulta inserir(Consulta consulta) {
        String sql = "INSERT INTO consulta (paciente_id, medico_id, data_hora, status) VALUES (?, ?, ?, ?)";
        Connection conn = ConnectionFactory.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, consulta.getPacienteId());
            stmt.setInt(2, consulta.getMedicoId());
            stmt.setTimestamp(3, Timestamp.valueOf(consulta.getDataHora()));
            stmt.setString(4, consulta.getStatus());
            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    consulta.setId(rs.getInt(1));
                }
            }
            return consulta;
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao agendar consulta: " + e.getMessage(), e);
        }
    }

    // Traz também o nome do paciente e do médico, via JOIN, só para facilitar a exibição
    private static final String SELECT_BASE =
            "SELECT c.*, p.nome AS nome_paciente, m.nome AS nome_medico " +
            "FROM consulta c " +
            "JOIN paciente p ON p.id = c.paciente_id " +
            "JOIN medico m ON m.id = c.medico_id ";

    public List<Consulta> listarTodas() {
        String sql = SELECT_BASE + "ORDER BY c.data_hora";
        List<Consulta> consultas = new ArrayList<>();
        Connection conn = ConnectionFactory.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                consultas.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar consultas: " + e.getMessage(), e);
        }
        return consultas;
    }

    public Optional<Consulta> buscarPorId(int id) {
        String sql = SELECT_BASE + "WHERE c.id = ?";
        Connection conn = ConnectionFactory.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapear(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar consulta: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    public boolean atualizarStatus(int id, String novoStatus) {
        String sql = "UPDATE consulta SET status = ? WHERE id = ?";
        Connection conn = ConnectionFactory.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, novoStatus);
            stmt.setInt(2, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao atualizar status da consulta: " + e.getMessage(), e);
        }
    }

    public boolean reagendar(int id, java.time.LocalDateTime novaDataHora) {
        String sql = "UPDATE consulta SET data_hora = ? WHERE id = ?";
        Connection conn = ConnectionFactory.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setTimestamp(1, Timestamp.valueOf(novaDataHora));
            stmt.setInt(2, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao reagendar consulta: " + e.getMessage(), e);
        }
    }

    public boolean remover(int id) {
        String sql = "DELETE FROM consulta WHERE id = ?";
        Connection conn = ConnectionFactory.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao remover consulta: " + e.getMessage(), e);
        }
    }

    private Consulta mapear(ResultSet rs) throws SQLException {
        Consulta consulta = new Consulta(
                rs.getInt("id"),
                rs.getInt("paciente_id"),
                rs.getInt("medico_id"),
                rs.getTimestamp("data_hora").toLocalDateTime(),
                rs.getString("status")
        );
        consulta.setNomePaciente(rs.getString("nome_paciente"));
        consulta.setNomeMedico(rs.getString("nome_medico"));
        return consulta;
    }
}
