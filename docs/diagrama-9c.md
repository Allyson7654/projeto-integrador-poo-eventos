```mermaid
erDiagram

    locais {
        INTEGER id PK
        TEXT nome
        TEXT endereco
        INTEGER capacidade_total
    }

    setores {
        INTEGER id PK
        INTEGER local_id FK
        TEXT nome
        INTEGER capacidade
        REAL adicional_preco
    }

    participantes {
        INTEGER id PK
        TEXT nome
        TEXT cpf UK
        INTEGER idade
    }

    eventos {
        INTEGER id PK
        TEXT tipo
        TEXT titulo
        TEXT data_hora
        INTEGER local_id FK
        REAL valor_base
        INTEGER classificacao_etaria
        TEXT status
        TEXT atracao_principal
        TEXT instrutor
        INTEGER limite_vagas
        TEXT palestrante
    }

    ingressos {
        INTEGER id PK
        TEXT tipo
        TEXT codigo UK
        INTEGER evento_id FK
        INTEGER participante_id FK
        INTEGER setor_id FK
        TEXT data_compra
        TEXT status
        REAL valor_reembolso
    }

    locais ||--o{ setores : possui
    locais ||--o{ eventos : recebe
    eventos ||--o{ ingressos : disponibiliza
    participantes ||--o{ ingressos : adquire
    setores o|--o{ ingressos : recebe
```