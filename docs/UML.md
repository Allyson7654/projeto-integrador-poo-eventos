```mermaid
classDiagram
    direction TB

    namespace modelo {
        %% abstract
        class Evento {
            <<abstract>>
            +String STATUS_AGENDADO$
            +String STATUS_ADIADO$
            +String STATUS_CANCELADO$
            +String STATUS_REALIZADO$
            -int id
            -String titulo
            -LocalDateTime dataHora
            -Local local
            -double valorBase
            -int classificacaoEtaria
            -String status
            +Evento(String titulo, LocalDateTime dataHora, Local local, double valorBase, int classificacaoEtaria)
            +Evento(int id, String titulo, LocalDateTime dataHora, Local local, double valorBase, int classificacaoEtaria, String status)
            +getId() int
            +setId(int id) void
            +getTitulo() String
            +setTitulo(String titulo) void
            +getDataHora() LocalDateTime
            +setDataHora(LocalDateTime dataHora) void
            +getLocal() Local
            +setLocal(Local local) void
            +getValorBase() double
            +setValorBase(double valorBase) void
            +getClassificacaoEtaria() int
            +setClassificacaoEtaria(int classificacaoEtaria) void
            +getStatus() String
            +setStatus(String status) void
            +isCancelado() boolean
            +cancelar(LocalDateTime dataCancelamento) double
            +gerarResumo() String
            +getTipoEvento() String*
            +getCapacidadeMaxima() int*
            +toString() String
        }

        class Show {
            -String atracaoPrincipal
            +Show(String titulo, LocalDateTime dataHora, Local local, double valorBase, int classificacaoEtaria, String atracaoPrincipal)
            +Show(int id, String titulo, LocalDateTime dataHora, Local local, double valorBase, int classificacaoEtaria, String status, String atracaoPrincipal)
            +getAtracaoPrincipal() String
            +setAtracaoPrincipal(String atracaoPrincipal) void
            +getTipoEvento() String
            +getCapacidadeMaxima() int
            +gerarResumo() String
        }
        class Palestra {
            -String palestrante
            +Palestra(String titulo, LocalDateTime dataHora, Local local, double valorBase, int classificacaoEtaria, String palestrante)
            +Palestra(int id, String titulo, LocalDateTime dataHora, Local local, double valorBase, int classificacaoEtaria, String status, String palestrante)
            +getPalestrante() String
            +setPalestrante(String palestrante) void
            +getTipoEvento() String
            +getCapacidadeMaxima() int
            +gerarResumo() String
        }
        class Oficina {
            -String instrutor
            -int limiteVagas
            +Oficina(String titulo, LocalDateTime dataHora, Local local, double valorBase, int classificacaoEtaria, String instrutor, int limiteVagas)
            +Oficina(int id, String titulo, LocalDateTime dataHora, Local local, double valorBase, int classificacaoEtaria, String status, String instrutor, int limiteVagas)
            +getInstrutor() String
            +setInstrutor(String instrutor) void
            +getLimiteVagas() int
            +setLimiteVagas(int limiteVagas) void
            +getTipoEvento() String
            +getCapacidadeMaxima() int
            +gerarResumo() String
        }

        %% abstract
        class Ingresso {
            <<abstract>>
            +String STATUS_VALIDO$
            +String STATUS_USADO$
            +String STATUS_CANCELADO$
            -int id
            -String codigo
            -Evento evento
            -Participante participante
            -Setor setor
            -LocalDateTime dataCompra
            -String status
            -double valorReembolso
            +Ingresso(String codigo, Evento evento, Participante participante, Setor setor)
            +Ingresso(int id, String codigo, Evento evento, Participante participante, Setor setor, LocalDateTime dataCompra, String status, double valorReembolso)
            +getId() int
            +setId(int id) void
            +getCodigo() String
            +getEvento() Evento
            +setEvento(Evento evento) void
            +getParticipante() Participante
            +setParticipante(Participante participante) void
            +getSetor() Setor
            +setSetor(Setor setor) void
            +getDataCompra() LocalDateTime
            +getStatus() String
            +setStatus(String status) void
            +getValorReembolso() double
            +realizarCheckIn(Evento eventoAtual) void
            +isCancelado() boolean
            +cancelar(LocalDateTime dataCancelamento) double
            +gerarResumo() String
            +getTipoIngresso() String*
            +calcularPreco() double*
            +calcularReembolso(LocalDateTime dataCancelamento) double*
        }

        class IngressoInteira {
            +IngressoInteira(String codigo, Evento evento, Participante participante, Setor setor)
            +IngressoInteira(int id, String codigo, Evento evento, Participante participante, Setor setor, LocalDateTime dataCompra, String status, double valorReembolso)
            +getTipoIngresso() String
            +calcularPreco() double
            +calcularReembolso(LocalDateTime dataCancelamento) double
        }
        class IngressoMeia {
            +IngressoMeia(String codigo, Evento evento, Participante participante, Setor setor)
            +IngressoMeia(int id, String codigo, Evento evento, Participante participante, Setor setor, LocalDateTime dataCompra, String status, double valorReembolso)
            +getTipoIngresso() String
            +calcularPreco() double
            +calcularReembolso(LocalDateTime dataCancelamento) double
        }
        class IngressoCortesia {
            +IngressoCortesia(String codigo, Evento evento, Participante participante, Setor setor)
            +IngressoCortesia(int id, String codigo, Evento evento, Participante participante, Setor setor, LocalDateTime dataCompra, String status, double valorReembolso)
            +getTipoIngresso() String
            +calcularPreco() double
            +calcularReembolso(LocalDateTime dataCancelamento) double
        }

        class Local {
            -int id
            -String nome
            -String endereco
            -int capacidadeTotal
            -List~Setor~ setores
            +Local(String nome, String endereco, int capacidadeTotal)
            +Local(int id, String nome, String endereco, int capacidadeTotal)
            +getId() int
            +setId(int id) void
            +getNome() String
            +setNome(String nome) void
            +getEndereco() String
            +setEndereco(String endereco) void
            +getCapacidadeTotal() int
            +setCapacidadeTotal(int capacidadeTotal) void
            +getSetores() List~Setor~
            +adicionarSetor(String nome, int capacidade, double adicionalPreco) void
            +adicionarSetor(Setor setor) void
            +toString() String
        }

        class Setor {
            -int id
            -String nome
            -int capacidade
            -double adicionalPreco
            +Setor(String nome, int capacidade, double adicionalPreco)
            +Setor(int id, String nome, int capacidade, double adicionalPreco)
            +getId() int
            +setId(int id) void
            +getNome() String
            +setNome(String nome) void
            +getCapacidade() int
            +setCapacidade(int capacidade) void
            +getAdicionalPreco() double
            +setAdicionalPreco(double adicionalPreco) void
            +toString() String
        }

        class Participante {
            -int id
            -String nome
            -String cpf
            -int idade
            +Participante(String nome, String cpf, int idade)
            +Participante(int id, String nome, String cpf, int idade)
            +getId() int
            +setId(int id) void
            +getNome() String
            +setNome(String nome) void
            +getCpf() String
            +getIdade() int
            +setIdade(int idade) void
            +toString() String
        }

        %% interfaces
        class Cancelavel {
            <<interface>>
            +cancelar(LocalDateTime dataCancelamento) double*
            +isCancelado() boolean*
        }
        class Relatavel {
            <<interface>>
            +gerarResumo() String*
        }
    }

    namespace servico {
        class AgendaCulturalService {
            -LocalDAO localDAO
            -ParticipanteDAO participanteDAO
            -EventoDAO eventoDAO
            -IngressoDAO ingressoDAO
            +AgendaCulturalService()
            +cadastrarLocal(Local local) void
            +listarLocais() List~Local~
            +cadastrarParticipante(Participante participante) void
            +listarParticipantes() List~Participante~
            +buscarParticipantePorCpf(String cpf) Participante
            +cadastrarEvento(Evento evento) void
            +listarEventos() List~Evento~
            +buscarEventoPorId(int id) Evento
            +cancelarEvento(int eventoId) void
            +venderIngresso(int eventoId, int participanteId, Integer setorId, String tipoIngresso) Ingresso
            +cancelarIngresso(String codigo, LocalDateTime dataCancelamento) double
            +listarIngressosPorEvento(int eventoId) List~Ingresso~
            +listarTodosIngressos() List~Ingresso~
            +realizarCheckIn(String codigoIngresso, int eventoId) Ingresso
            +gerarResumo(Relatavel objeto) String
            +gerarRelatorioEvento(int eventoId) String
            +gerarRelatorioPeriodo(LocalDateTime inicio, LocalDateTime fim) String
        }
    }

    namespace persistencia {
        class ConexaoSQLite {
            -String URL$
            +conectar() Connection$
            +inicializarBanco() void$
        }

        class LocalDAO {
            +inserir(Local local) void
            +listarTodos() List~Local~
            +buscarPorId(int id) Local
            +buscarSetorPorId(int setorId) Setor
            -carregarSetores(Connection conn, Local local) void
        }

        class EventoDAO {
            -LocalDAO localDAO
            +inserir(Evento evento) void
            +atualizar(Evento evento) void
            +listarTodos() List~Evento~
            +buscarPorId(int id) Evento
            +existeConflitoHorario(int localId, LocalDateTime dataHora) boolean
            -montarEvento(ResultSet rs) Evento
        }

        class ParticipanteDAO {
            +inserir(Participante participante) void
            +listarTodos() List~Participante~
            +buscarPorId(int id) Participante
            +buscarPorCpf(String cpf) Participante
        }

        class IngressoDAO {
            -EventoDAO eventoDAO
            -ParticipanteDAO participanteDAO
            -LocalDAO localDAO
            +inserir(Ingresso ingresso) void
            +atualizar(Ingresso ingresso) void
            +buscarPorCodigo(String codigo) Ingresso
            +listarPorEvento(int eventoId) List~Ingresso~
            +listarTodos() List~Ingresso~
            +contarAtivosPorEvento(int eventoId) int
            +contarAtivosPorSetor(int eventoId, int setorId) int
            -montarIngresso(ResultSet rs) Ingresso
        }
    }

    %% Excecoes
    namespace excecao {
        class RegraNegocioException {
            +RegraNegocioException(String mensagem)
        }

        class PersistenciaException {
            +PersistenciaException(String mensagem)
            +PersistenciaException(String mensagem, Throwable causa)
        }
    }

    %% Telas / Paineis
    namespace visao {
        class TelaPrincipal {
            +TelaPrincipal(AgendaCulturalService service)
            +main(String[] args) void$
        }

        class PainelLocais {
            -AgendaCulturalService service
            -List~Setor~ setoresTemporarios
            +PainelLocais(AgendaCulturalService service)
            -adicionarSetorTemporario() void
            -salvarLocal() void
            -limparFormulario() void
            -atualizarLabelSetores() void
            +atualizarDados() void
        }
        class PainelEventos {
            -DateTimeFormatter FORMATADOR_DATA$
            -AgendaCulturalService service
            +PainelEventos(AgendaCulturalService service)
            -atualizarCamposPorTipo() void
            -cadastrarEvento() void
            -cancelarEvento() void
            -limparFormulario() void
            +atualizarDados() void
        }
        class PainelBilheteria {
            -AgendaCulturalService service
            +PainelBilheteria(AgendaCulturalService service)
            -atualizarSetoresDoEvento() void
            -cadastrarParticipante() void
            -venderIngresso() void
            -cancelarIngresso() void
            +atualizarDados() void
        }
        class PainelCheckIn {
            -AgendaCulturalService service
            +PainelCheckIn(AgendaCulturalService service)
            -realizarCheckIn() void
            -carregarIngressosDoEvento() void
            +atualizarDados() void
        }
        class PainelRelatorios {
            -DateTimeFormatter FORMATADOR_DATA$
            -AgendaCulturalService service
            +PainelRelatorios(AgendaCulturalService service)
            -gerarRelatorioEvento() void
            -gerarRelatorioPeriodo() void
            +atualizarDados() void
        }
    }


    %%==========================%%
    %%==========================%%

    
    %% HERANCA -- MODELO
    Evento <|-- Show
    Evento <|-- Palestra
    Evento <|-- Oficina

    Ingresso <|-- IngressoInteira
    Ingresso <|-- IngressoMeia
    Ingresso <|-- IngressoCortesia


    %%INTERFACES
    Cancelavel <|.. Evento
    Cancelavel <|.. Ingresso

    Relatavel <|.. Evento
    Relatavel <|.. Ingresso

    AgendaCulturalService ..> Cancelavel
    AgendaCulturalService ..> Relatavel


    %% ASSOCIACOES & COMPOSICAO
    Local "1" *-- "0..*" Setor : setores
    Evento "0..*" --> "1" Local : local
    Ingresso "0..*" --> "1" Evento : evento
    Ingresso "0..*" --> "1" Participante : participante
    Ingresso "0..*" --> "0..1" Setor : setor


    %% EXCECOES -- HERANCA
    RuntimeException <|-- RegraNegocioException
    Exception <|-- PersistenciaException


    %% EXCECOES
    Evento ..> RegraNegocioException
    Ingresso ..> RegraNegocioException

    AgendaCulturalService ..> RegraNegocioException
    AgendaCulturalService ..> PersistenciaException
    ConexaoSQLite ..> PersistenciaException


    %% SERVICO & PERSISTENCIA
    AgendaCulturalService --> "1" LocalDAO : localDAO
    AgendaCulturalService --> "1" EventoDAO : eventoDAO
    AgendaCulturalService --> "1" ParticipanteDAO : participanteDAO
    AgendaCulturalService --> "1" IngressoDAO : ingressoDAO
    AgendaCulturalService ..> ConexaoSQLite


    %% ASSOCIACOES ENTRE OS DAOS
    EventoDAO --> "1" LocalDAO : localDAO

    IngressoDAO --> "1" EventoDAO : eventoDAO
    IngressoDAO --> "1" ParticipanteDAO : participanteDAO
    IngressoDAO --> "1" LocalDAO : localDAO


    %% PERSISTENCIA - MODELO
    LocalDAO ..> Local
    LocalDAO ..> Setor
    EventoDAO ..> Evento
    ParticipanteDAO ..> Participante
    IngressoDAO ..> Ingresso


    %% SQLITE - CONEXAO
    LocalDAO ..> ConexaoSQLite
    EventoDAO ..> ConexaoSQLite
    ParticipanteDAO ..> ConexaoSQLite
    IngressoDAO ..> ConexaoSQLite


    %% INTERFACE GRAFICA - HERANCA
    JFrame <|-- TelaPrincipal
    JPanel <|-- PainelLocais
    JPanel <|-- PainelEventos
    JPanel <|-- PainelBilheteria
    JPanel <|-- PainelCheckIn
    JPanel <|-- PainelRelatorios


    %% CRIACAO DOS PAINEIS
    TelaPrincipal ..> PainelLocais : cria
    TelaPrincipal ..> PainelEventos : cria
    TelaPrincipal ..> PainelBilheteria : cria
    TelaPrincipal ..> PainelCheckIn : cria
    TelaPrincipal ..> PainelRelatorios : cria


    %% INTERFACE GRAFICA - SERVICO
    TelaPrincipal ..> AgendaCulturalService
    TelaPrincipal ..> ConexaoSQLite
    TelaPrincipal ..> PersistenciaException

    PainelLocais --> "1" AgendaCulturalService : service
    PainelEventos --> "1" AgendaCulturalService : service
    PainelBilheteria --> "1" AgendaCulturalService : service
    PainelCheckIn --> "1" AgendaCulturalService : service
    PainelRelatorios --> "1" AgendaCulturalService : service
```