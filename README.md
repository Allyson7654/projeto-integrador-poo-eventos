# Agenda Cultural — Gestão de Eventos e Ingressos

Aplicação desktop em Java (**Swing + SQLite**) desenvolvida para o **Projeto Integrador de Programação Orientada a Objetos (POO)** — Curso de Análise e Desenvolvimento de Sistemas (ADS 2026/02), **IFMA Campus Grajaú** (Problema E).

## Sobre o Projeto
O sistema substitui o controle manual em papel na gestão de eventos culturais, oferecendo controle de capacidade por local e setor, validação de classificação etária, cálculo polimórfico de preços e reembolsos, controle de portaria (check-in único) e geração de relatórios financeiros e de ocupação.

### Funcionalidades Principais
* **Locais e Setores:** cadastro de locais com capacidade total e subdivisão em setores (composição) com adicional de preço.
* **Eventos:** agendamento e cancelamento de **Shows**, **Palestras** e **Oficinas**, com verificação de conflito de horário no mesmo local.
* **Bilheteria:** cadastro de participantes, venda de ingressos (**Inteira**, **Meia** e **Cortesia**) respeitando lotação e classificação etária, e cancelamento com cálculo automático de reembolso.
* **Check-in (Portaria):** validação única de ingressos por código para o evento selecionado, impedindo reutilização ou uso de ingressos cancelados.
* **Relatórios:** geração de relatórios por evento e por período, exibindo público, ocupação e arrecadação.

## Integrantes
* **Allyson Melo Rodrigues** — Modelagem, implementação da aplicação (Java, SQLite e Swing) e gestão do repositório
* **Alana Soares Sousa** — Diagrama UML de classes e documentação

## Conceitos de POO Aplicados
* **Encapsulamento e validação de estado:** atributos privados com validações nos construtores e *setters*.
* **Composição e agregação:** `Local` compõe `Setor`; `Evento` agrega `Local`; `Ingresso` referencia `Evento`, `Participante` e `Setor`.
* **Herança e classes abstratas:** `Evento` (`Show`, `Palestra`, `Oficina`) e `Ingresso` (`IngressoInteira`, `IngressoMeia`, `IngressoCortesia`).
* **Interfaces e polimorfismo:** `Cancelavel` (implementada por `Evento` e `Ingresso`) e `Relatavel` (implementada por `Evento` e `Ingresso`).
* **Exceções personalizadas:** `RegraNegocioException` (não verificada) para violações de domínio e `PersistenciaException` (verificada) para falhas de acesso ao banco.
* **Separação em camadas:** `modelo`, `excecao`, `persistencia`, `servico` e `visao`.

## Estrutura do Repositório
```text
projeto-integrador-poo-eventos/
├── docs/
│   └── UML.md                  # Diagrama UML de classes em Mermaid
├── img/
│   ├── UML.png                 # Diagrama UML em alta resolução
│   └── tela-principal.png      # Captura de tela da aplicação
├── lib/                        # Driver JDBC do SQLite (sqlite-jdbc)
└── src/br/ifma/eventos/
    ├── excecao/                # RegraNegocioException, PersistenciaException
    ├── modelo/                 # Entidades, classes abstratas e interfaces (Relatavel, Cancelavel)
    ├── persistencia/           # ConexaoSQLite, LocalDAO, ParticipanteDAO, EventoDAO, IngressoDAO
    ├── servico/                # AgendaCulturalService
    └── visao/                  # TelaPrincipal, PainelLocais, PainelEventos, PainelBilheteria, PainelCheckIn, PainelRelatorios
```

## Requisitos
* **Java JDK 17 ou superior**
* Driver **SQLite JDBC** (já incluso na pasta `lib/`)

## Como Compilar e Executar

### Pelo VS Code
1. Abra a pasta do projeto com a extensão **Extension Pack for Java** instalada.
2. Abra o arquivo `src/br/ifma/eventos/visao/TelaPrincipal.java`.
3. Clique em **Run** acima do método `main`.

### Pelo Terminal (Windows — PowerShell)
Na raiz do repositório:
```powershell
javac -encoding UTF-8 -cp "lib/*" -d bin (Get-ChildItem -Recurse src -Filter *.java | % FullName)
java -cp "bin;lib/*" br.ifma.eventos.visao.TelaPrincipal
```

### Pelo Terminal (Linux / macOS)
Na raiz do repositório:
```bash
javac -encoding UTF-8 -cp "lib/*" -d bin $(find src -name "*.java")
java -cp "bin:lib/*" br.ifma.eventos.visao.TelaPrincipal
```

> **Persistência:** o arquivo de banco de dados `agenda_cultural.db` é criado e inicializado automaticamente na raiz do projeto na primeira execução.

## Diagrama UML
* Versão interativa (Mermaid): [`docs/UML.md`](docs/UML.md)
* Versão em imagem: [`img/UML.png`](img/UML.png)

## Captura de Tela
![Tela Principal da Aplicação](img/tela-principal.png)