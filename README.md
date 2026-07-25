# Sistema de Clínica — CRUD em Java

Aplicação de console em **Java puro (JDBC)** para gerenciar uma clínica básica:
cadastro de **pacientes**, **médicos** e **agendamento de consultas**. Projeto
pensado para portfólio, sem frameworks — só Java + SQL na mão.

## Tecnologias

- Java 17+
- JDBC puro (sem ORM/framework)
- Banco de dados **H2** embarcado (arquivo local, não precisa instalar servidor)
- Maven

## Arquitetura

```
src/main/java/com/clinica/
├── Main.java              # Menu e fluxo da aplicação
├── model/                 # Entidades (Paciente, Medico, Consulta)
├── dao/                   # Camada de acesso a dados (PreparedStatement, sem SQL Injection)
├── db/                    # Fábrica de conexão + criação automática das tabelas
└── util/                  # Leitura validada de dados no console
```

Padrão usado: **DAO (Data Access Object)**, separando o SQL da regra de negócio
e do menu — o mesmo princípio usado em aplicações profissionais maiores.

## Funcionalidades

**Pacientes:** cadastrar, listar, buscar por CPF, atualizar, remover.
**Médicos:** cadastrar, listar, atualizar, remover.
**Consultas:** agendar (vinculando paciente + médico), listar, atualizar status
(AGENDADA/CONFIRMADA/REALIZADA/CANCELADA), reagendar, remover.

O banco (`clinica.mv.db`) e as tabelas são criados automaticamente na primeira
execução — não é preciso configurar nada manualmente.

## Como executar

Pré-requisito: Java 17+ e Maven instalados.

```bash
# 1. Compilar e gerar o JAR (com todas as dependências dentro)
mvn clean package

# 2. Executar
java -jar target/clinica-crud.jar
```

Se preferir rodar direto pela IDE (IntelliJ/Eclipse/VS Code), basta importar
o projeto como Maven e rodar a classe `com.clinica.Main`.

## Possíveis evoluções

- Migrar para Spring Boot + REST API
- Adicionar camada de testes (JUnit + Mockito)
- Validações mais robustas (ex.: formato de CPF)
- Interface gráfica (JavaFX) ou web (Thymeleaf/React)

## Autor

Projeto de portfólio desenvolvido em Java para demonstrar fundamentos de
JDBC, SQL e organização em camadas (Model / DAO / Console).
