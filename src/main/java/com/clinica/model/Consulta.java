package com.clinica.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Consulta {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private Integer id;
    private Integer pacienteId;
    private Integer medicoId;
    private LocalDateTime dataHora;
    private String status;

    // Campos auxiliares só para exibição (não vão para o banco)
    private String nomePaciente;
    private String nomeMedico;

    public Consulta() {
    }

    public Consulta(Integer pacienteId, Integer medicoId, LocalDateTime dataHora, String status) {
        this.pacienteId = pacienteId;
        this.medicoId = medicoId;
        this.dataHora = dataHora;
        this.status = status;
    }

    public Consulta(Integer id, Integer pacienteId, Integer medicoId, LocalDateTime dataHora, String status) {
        this.id = id;
        this.pacienteId = pacienteId;
        this.medicoId = medicoId;
        this.dataHora = dataHora;
        this.status = status;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getPacienteId() {
        return pacienteId;
    }

    public void setPacienteId(Integer pacienteId) {
        this.pacienteId = pacienteId;
    }

    public Integer getMedicoId() {
        return medicoId;
    }

    public void setMedicoId(Integer medicoId) {
        this.medicoId = medicoId;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public void setDataHora(LocalDateTime dataHora) {
        this.dataHora = dataHora;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getNomePaciente() {
        return nomePaciente;
    }

    public void setNomePaciente(String nomePaciente) {
        this.nomePaciente = nomePaciente;
    }

    public String getNomeMedico() {
        return nomeMedico;
    }

    public void setNomeMedico(String nomeMedico) {
        this.nomeMedico = nomeMedico;
    }

    @Override
    public String toString() {
        String paciente = nomePaciente != null ? nomePaciente : "id=" + pacienteId;
        String medico = nomeMedico != null ? nomeMedico : "id=" + medicoId;
        return String.format("#%d | %s | Paciente: %-20s | Médico: %-20s | Status: %s",
                id, dataHora.format(FORMATO), paciente, medico, status);
    }
}
