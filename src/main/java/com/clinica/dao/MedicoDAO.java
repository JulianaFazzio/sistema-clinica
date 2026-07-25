package com.clinica.dao;

import com.clinica.db.ConnectionFactory;
import com.clinica.model.Medico;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MedicoDAO {

    public Medico inserir(Medico medico) {
        String sql = "INSERT INTO medico (nome, crm, especialidade) VALUES (?, ?, ?)";
        Connection conn = ConnectionFactory.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, medico.getNome());
            stmt.setString(2, medico.getCrm());
            stmt.setString(3, medico.getEspecialidade());
            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    medico.setId(rs.getInt(1));
                }
            }
            return medico;
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao inserir médico: " + e.getMessage(), e);
        }
    }

    public List<Medico> listarTodos() {
        String sql = "SELECT * FROM medico ORDER BY nome";
        List<Medico> medicos = new ArrayList<>();
        Connection conn = ConnectionFactory.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                medicos.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar médicos: " + e.getMessage(), e);
        }
        return medicos;
    }

    public Optional<Medico> buscarPorId(int id) {
        String sql = "SELECT * FROM medico WHERE id = ?";
        Connection conn = ConnectionFactory.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapear(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar médico: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    public boolean atualizar(Medico medico) {
        String sql = "UPDATE medico SET nome = ?, crm = ?, especialidade = ? WHERE id = ?";
        Connection conn = ConnectionFactory.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, medico.getNome());
            stmt.setString(2, medico.getCrm());
            stmt.setString(3, medico.getEspecialidade());
            stmt.setInt(4, medico.getId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao atualizar médico: " + e.getMessage(), e);
        }
    }

    public boolean remover(int id) {
        String sql = "DELETE FROM medico WHERE id = ?";
        Connection conn = ConnectionFactory.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao remover médico: " + e.getMessage(), e);
        }
    }

    private Medico mapear(ResultSet rs) throws SQLException {
        return new Medico(
                rs.getInt("id"),
                rs.getString("nome"),
                rs.getString("crm"),
                rs.getString("especialidade")
        );
    }
}
