# Modelagem do sistema

## 1. Casos de uso

```mermaid
flowchart LR
    E([Estudante / Eleitor])
    M([Mesário])
    E --> UC1(Votar em vereador e prefeito)
    E --> UC2(Votar em branco ou corrigir)
    E --> UC3(Responder questionário antes e depois)
    E --> UC4(Ler dicas contra desinformação)
    M --> UC5(Liberar voto)
    M --> UC6(Ver apuração)
    M --> UC7(Ver resultados do questionário)
    M --> UC8(Sincronizar com Firebase)
```

## 2. Diagrama de classes

```mermaid
classDiagram
    class Cargo {
        <<enumeration>>
        PROPORCIONAL
        MAJORITARIO
        +getTitulo() String
        +getDigitos() int
    }
    class Candidato {
        <<abstract>>
        -numero String
        -nome String
        -partido String
        +getCargo()* Cargo
        +getDescricao() String
    }
    class CandidatoProporcional
    class CandidatoMajoritario {
        -vice String
    }
    class Voto {
        -id String
        -cargo Cargo
        -tipo TipoVoto
        -numero String
        +paraDocumento() Documento
    }
    class Documento {
        -colecao String
        -id String
        -campos Map
        -enviado boolean
    }
    class ArquivoLocal
    class Firebase
    class Armazenamento {
        +salvar(Documento)
        +listar(String) List
        +sincronizar()
        +pendentes() int
    }
    class UrnaService {
        +digitar(char)
        +corrige()
        +branco()
        +confirma() boolean
        +liberar() boolean
        +apurar() Map
    }
    class QuestionarioService
    class Catalogo
    class UrnaFrame

    Candidato <|-- CandidatoProporcional
    Candidato <|-- CandidatoMajoritario
    Candidato ..> Cargo
    Voto ..> Documento : converte
    Armazenamento o-- ArquivoLocal
    Armazenamento o-- Firebase
    UrnaService --> Catalogo
    UrnaService --> Armazenamento
    UrnaService ..> Voto
    QuestionarioService --> Armazenamento
    UrnaFrame --> UrnaService
    UrnaFrame --> QuestionarioService
    UrnaFrame --> Armazenamento
```

## 3. Estados da urna

```mermaid
stateDiagram-v2
    [*] --> AGUARDANDO : exigirLiberacao = true
    [*] --> VOTANDO : exigirLiberacao = false
    AGUARDANDO --> VOTANDO : mesário libera (F2 + senha)
    VOTANDO --> VOTANDO : confirma vereador
    VOTANDO --> FINALIZADO : confirma prefeito (grava os votos)
    FINALIZADO --> AGUARDANDO : após alguns segundos
```

## 4. Gravação de um voto

```mermaid
sequenceDiagram
    participant U as UrnaService
    participant A as Armazenamento
    participant L as dados-urna.csv
    participant F as Firebase
    U->>A: salvar(documento do voto)
    A->>L: grava com enviado=false
    A-->>U: pronto (a tela não espera a rede)
    A->>F: envia em segundo plano (id do voto)
    alt sucesso ou 409 (já existe)
        A->>L: marca enviado=true
    else sem internet
        Note over A,L: continua pendente; nova tentativa a cada 20 s
    end
```

## 5. Modelo de dados no Firebase (Cloud Firestore)

O id do documento é o id do registro (UUID). Todos os campos são texto.

### Coleção `votos`

| Campo | Exemplo |
|---|---|
| (id do documento) | `0b6f...` |
| `cargo` | `PROPORCIONAL` ou `MAJORITARIO` |
| `tipo` | `NOMINAL`, `BRANCO` ou `NULO` |
| `numero` | `12345` (vazio no branco) |
| `momento` | `2026-11-26T12:00:00Z` |

Cada eleitor gera dois documentos (um por cargo), sem nenhum campo que os ligue ou identifique a pessoa.

### Coleção `questionarios`

| Campo | Exemplo |
|---|---|
| (id do documento) | `7c21...` |
| `fase` | `ANTES` ou `DEPOIS` |
| `serie` | `2º ano` |
| `q1` ... `q5` | `1` a `5` (`q6` só na fase `DEPOIS`) |
| `momento` | `2026-11-26T12:30:00Z` |
