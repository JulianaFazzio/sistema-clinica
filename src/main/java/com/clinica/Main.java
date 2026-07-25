package com.clinica;

import com.clinica.dao.ConsultaDAO;
import com.clinica.dao.MedicoDAO;
import com.clinica.dao.PacienteDAO;
import com.clinica.db.ConnectionFactory;
import com.clinica.model.Consulta;
import com.clinica.model.Medico;
import com.clinica.model.Paciente;
import com.clinica.util.Leitor;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

/**
 * Sistema de Clínica - CRUD em Java puro com JDBC + H2.
 *
 * Menu principal que dá acesso ao cadastro de pacientes, médicos
 * e ao agendamento de consultas.
 */
public class Main {

    private static final Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);
    private static final Leitor leitor = new Leitor(scanner);

    static {
        // Garante que acentos apareçam corretamente independente do console/SO usado
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
    }

    private static final PacienteDAO pacienteDAO = new PacienteDAO();
    private static final MedicoDAO medicoDAO = new MedicoDAO();
    private static final ConsultaDAO consultaDAO = new ConsultaDAO();

    public static void main(String[] args) {
        // Força a criação da conexão e das tabelas logo no início
        ConnectionFactory.getConnection();

        boolean executando = true;
        while (executando) {
            exibirMenuPrincipal();
            int opcao = leitor.lerInteiro("Escolha uma opção: ");
            switch (opcao) {
                case 1 -> menuPacientes();
                case 2 -> menuMedicos();
                case 3 -> menuConsultas();
                case 0 -> executando = false;
                default -> System.out.println("Opção inválida!");
            }
        }

        ConnectionFactory.closeConnection();
        System.out.println("Até logo!");
    }

    private static void exibirMenuPrincipal() {
        System.out.println("\n==================================");
        System.out.println("   SISTEMA DE CLÍNICA - MENU");
        System.out.println("==================================");
        System.out.println("1. Pacientes");
        System.out.println("2. Médicos");
        System.out.println("3. Consultas");
        System.out.println("0. Sair");
    }

    // ==================== PACIENTES ====================

    private static void menuPacientes() {
        boolean voltar = false;
        while (!voltar) {
            System.out.println("\n--- Pacientes ---");
            System.out.println("1. Cadastrar");
            System.out.println("2. Listar todos");
            System.out.println("3. Buscar por CPF");
            System.out.println("4. Atualizar");
            System.out.println("5. Remover");
            System.out.println("0. Voltar");
            int opcao = leitor.lerInteiro("Escolha uma opção: ");
            switch (opcao) {
                case 1 -> cadastrarPaciente();
                case 2 -> listarPacientes();
                case 3 -> buscarPacientePorCpf();
                case 4 -> atualizarPaciente();
                case 5 -> removerPaciente();
                case 0 -> voltar = true;
                default -> System.out.println("Opção inválida!");
            }
        }
    }

    private static void cadastrarPaciente() {
        System.out.println("\n-- Cadastro de Paciente --");
        String nome = leitor.lerTexto("Nome: ");
        String cpf = leitor.lerTexto("CPF: ");

        if (pacienteDAO.buscarPorCpf(cpf).isPresent()) {
            System.out.println("Já existe um paciente cadastrado com esse CPF.");
            return;
        }

        String telefone = leitor.lerTexto("Telefone: ");
        LocalDate nascimento = leitor.lerData("Data de nascimento");

        Paciente paciente = new Paciente(nome, cpf, telefone, nascimento);
        pacienteDAO.inserir(paciente);
        System.out.println("Paciente cadastrado com sucesso! ID: " + paciente.getId());
    }

    private static void listarPacientes() {
        System.out.println("\n-- Lista de Pacientes --");
        List<Paciente> pacientes = pacienteDAO.listarTodos();
        if (pacientes.isEmpty()) {
            System.out.println("Nenhum paciente cadastrado.");
        } else {
            pacientes.forEach(System.out::println);
        }
    }

    private static void buscarPacientePorCpf() {
        String cpf = leitor.lerTexto("\nCPF do paciente: ");
        Optional<Paciente> paciente = pacienteDAO.buscarPorCpf(cpf);
        System.out.println(paciente.isPresent() ? paciente.get() : "Paciente não encontrado.");
    }

    private static void atualizarPaciente() {
        int id = leitor.lerInteiro("\nID do paciente a atualizar: ");
        Optional<Paciente> existente = pacienteDAO.buscarPorId(id);
        if (existente.isEmpty()) {
            System.out.println("Paciente não encontrado.");
            return;
        }

        Paciente paciente = existente.get();
        System.out.println("Deixe em branco para manter o valor atual.");

        String nome = leitor.lerTexto("Nome (" + paciente.getNome() + "): ");
        if (!nome.isBlank()) paciente.setNome(nome);

        String telefone = leitor.lerTexto("Telefone (" + paciente.getTelefone() + "): ");
        if (!telefone.isBlank()) paciente.setTelefone(telefone);

        boolean atualizado = pacienteDAO.atualizar(paciente);
        System.out.println(atualizado ? "Paciente atualizado com sucesso!" : "Não foi possível atualizar.");
    }

    private static void removerPaciente() {
        int id = leitor.lerInteiro("\nID do paciente a remover: ");
        boolean removido = pacienteDAO.remover(id);
        System.out.println(removido ? "Paciente removido com sucesso!" : "Paciente não encontrado.");
    }

    // ==================== MÉDICOS ====================

    private static void menuMedicos() {
        boolean voltar = false;
        while (!voltar) {
            System.out.println("\n--- Médicos ---");
            System.out.println("1. Cadastrar");
            System.out.println("2. Listar todos");
            System.out.println("3. Atualizar");
            System.out.println("4. Remover");
            System.out.println("0. Voltar");
            int opcao = leitor.lerInteiro("Escolha uma opção: ");
            switch (opcao) {
                case 1 -> cadastrarMedico();
                case 2 -> listarMedicos();
                case 3 -> atualizarMedico();
                case 4 -> removerMedico();
                case 0 -> voltar = true;
                default -> System.out.println("Opção inválida!");
            }
        }
    }

    private static void cadastrarMedico() {
        System.out.println("\n-- Cadastro de Médico --");
        String nome = leitor.lerTexto("Nome: ");
        String crm = leitor.lerTexto("CRM: ");
        String especialidade = leitor.lerTexto("Especialidade: ");

        Medico medico = new Medico(nome, crm, especialidade);
        medicoDAO.inserir(medico);
        System.out.println("Médico cadastrado com sucesso! ID: " + medico.getId());
    }

    private static void listarMedicos() {
        System.out.println("\n-- Lista de Médicos --");
        List<Medico> medicos = medicoDAO.listarTodos();
        if (medicos.isEmpty()) {
            System.out.println("Nenhum médico cadastrado.");
        } else {
            medicos.forEach(System.out::println);
        }
    }

    private static void atualizarMedico() {
        int id = leitor.lerInteiro("\nID do médico a atualizar: ");
        Optional<Medico> existente = medicoDAO.buscarPorId(id);
        if (existente.isEmpty()) {
            System.out.println("Médico não encontrado.");
            return;
        }

        Medico medico = existente.get();
        System.out.println("Deixe em branco para manter o valor atual.");

        String nome = leitor.lerTexto("Nome (" + medico.getNome() + "): ");
        if (!nome.isBlank()) medico.setNome(nome);

        String especialidade = leitor.lerTexto("Especialidade (" + medico.getEspecialidade() + "): ");
        if (!especialidade.isBlank()) medico.setEspecialidade(especialidade);

        boolean atualizado = medicoDAO.atualizar(medico);
        System.out.println(atualizado ? "Médico atualizado com sucesso!" : "Não foi possível atualizar.");
    }

    private static void removerMedico() {
        int id = leitor.lerInteiro("\nID do médico a remover: ");
        boolean removido = medicoDAO.remover(id);
        System.out.println(removido ? "Médico removido com sucesso!" : "Médico não encontrado.");
    }

    // ==================== CONSULTAS ====================

    private static void menuConsultas() {
        boolean voltar = false;
        while (!voltar) {
            System.out.println("\n--- Consultas ---");
            System.out.println("1. Agendar");
            System.out.println("2. Listar todas");
            System.out.println("3. Atualizar status");
            System.out.println("4. Reagendar");
            System.out.println("5. Cancelar/Remover");
            System.out.println("0. Voltar");
            int opcao = leitor.lerInteiro("Escolha uma opção: ");
            switch (opcao) {
                case 1 -> agendarConsulta();
                case 2 -> listarConsultas();
                case 3 -> atualizarStatusConsulta();
                case 4 -> reagendarConsulta();
                case 5 -> removerConsulta();
                case 0 -> voltar = true;
                default -> System.out.println("Opção inválida!");
            }
        }
    }

    private static void agendarConsulta() {
        System.out.println("\n-- Agendar Consulta --");

        listarPacientes();
        int pacienteId = leitor.lerInteiro("ID do paciente: ");
        if (pacienteDAO.buscarPorId(pacienteId).isEmpty()) {
            System.out.println("Paciente não encontrado.");
            return;
        }

        listarMedicos();
        int medicoId = leitor.lerInteiro("ID do médico: ");
        if (medicoDAO.buscarPorId(medicoId).isEmpty()) {
            System.out.println("Médico não encontrado.");
            return;
        }

        LocalDateTime dataHora = leitor.lerDataHora("Data e hora da consulta");

        Consulta consulta = new Consulta(pacienteId, medicoId, dataHora, "AGENDADA");
        consultaDAO.inserir(consulta);
        System.out.println("Consulta agendada com sucesso! ID: " + consulta.getId());
    }

    private static void listarConsultas() {
        System.out.println("\n-- Lista de Consultas --");
        List<Consulta> consultas = consultaDAO.listarTodas();
        if (consultas.isEmpty()) {
            System.out.println("Nenhuma consulta agendada.");
        } else {
            consultas.forEach(System.out::println);
        }
    }

    private static void atualizarStatusConsulta() {
        int id = leitor.lerInteiro("\nID da consulta: ");
        if (consultaDAO.buscarPorId(id).isEmpty()) {
            System.out.println("Consulta não encontrada.");
            return;
        }
        System.out.println("Status disponíveis: AGENDADA, CONFIRMADA, REALIZADA, CANCELADA");
        String status = leitor.lerTexto("Novo status: ").toUpperCase();
        boolean atualizado = consultaDAO.atualizarStatus(id, status);
        System.out.println(atualizado ? "Status atualizado com sucesso!" : "Não foi possível atualizar.");
    }

    private static void reagendarConsulta() {
        int id = leitor.lerInteiro("\nID da consulta: ");
        if (consultaDAO.buscarPorId(id).isEmpty()) {
            System.out.println("Consulta não encontrada.");
            return;
        }
        LocalDateTime novaDataHora = leitor.lerDataHora("Nova data e hora");
        boolean atualizado = consultaDAO.reagendar(id, novaDataHora);
        System.out.println(atualizado ? "Consulta reagendada com sucesso!" : "Não foi possível reagendar.");
    }

    private static void removerConsulta() {
        int id = leitor.lerInteiro("\nID da consulta a remover: ");
        boolean removido = consultaDAO.remover(id);
        System.out.println(removido ? "Consulta removida com sucesso!" : "Consulta não encontrada.");
    }
}
