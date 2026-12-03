# Urna Cidadã

**Simulação educativa do voto eletrônico e combate à desinformação em ano eleitoral**

Simulador da urna eletrônica em Java, com interface gráfica em Swing e persistência de dados em nuvem pelo Firebase (Cloud Firestore). Projeto de extensão curricular, usado em oficina educativa com estudantes, associando a demonstração do simulador a uma conversa sobre fake news e conteúdos gerados por inteligência artificial (deepfakes).

| | |
|---|---|
| **Instituição** | Centro Universitário Jorge Amado (UNIJORGE) |
| **Curso** | Ciência da Computação |
| **Disciplina** | Programação Orientada a Objetos (POO) |
| **Professor / orientador** | Nirton Afonso de Oliveira Filho |
| **Turma** | C |
| **Semestre** | 2026.2 |

> Todos os candidatos e partidos desta simulação são **fictícios**. O projeto é apartidário e não tem vínculo com pessoas, partidos ou candidaturas reais.

---

## Sobre o projeto

2026 é ano de eleições gerais no Brasil, e muitos jovens votam pela primeira vez. Esse público costuma chegar às urnas sem uma compreensão clara do processo eleitoral e convive com conteúdos falsos ou manipulados, inclusive imagens, áudios e vídeos gerados por inteligência artificial.

A Urna Cidadã une dois objetivos:

1. **Técnico:** desenvolver um software funcional aplicando Programação Orientada a Objetos, interface gráfica e banco de dados NoSQL.
2. **Social:** levar o simulador a uma oficina com estudantes, associando a votação simulada a uma roda de conversa sobre desinformação eleitoral.

### Objetivos específicos

- Desenvolver o simulador de urna com votação sequencial para dois cargos (um proporcional e um majoritário), com persistência em nuvem.
- Aplicar encapsulamento, herança, polimorfismo e abstração na arquitetura do sistema.
- Produzir material educativo sobre identificação de fake news e deepfakes em contexto eleitoral.
- Realizar oficina com votação simulada e roda de conversa.
- Avaliar o impacto da ação por meio de questionário antes e depois da oficina.

---

## Funcionalidades

- **Votação em dois cargos:** vereador (cargo proporcional, 5 dígitos) e prefeito (cargo majoritário, 2 dígitos).
- **Teclado da urna:** números, BRANCO, CORRIGE e CONFIRMA. Número inexistente vira voto nulo, e o branco só é aceito se nenhum dígito foi digitado.
- **Mesário:** a urna fica bloqueada até o mesário liberar o voto (F2, com senha). A apuração e os resultados do questionário também exigem a senha.
- **Instruções na tela** de espera, para quem nunca usou a urna.
- **Dicas contra desinformação** exibidas ao final de cada voto.
- **Questionário anônimo** antes e depois da oficina (escala de 1 a 5), com média por pergunta e variação.
- **Persistência dupla:** todo registro é salvo em arquivo local e enviado ao Firebase em segundo plano. Sem internet, os registros ficam pendentes e são reenviados automaticamente, sem duplicar.
- **Apuração consolidada:** com o Firebase ativo, lê os dados de todos os computadores usados na oficina.
- **Tela cheia** (F11) para uso em oficina.

---

## Tecnologias

- Java 17
- Java Swing (interface gráfica)
- Maven
- Cloud Firestore (Firebase), acessado pela API REST com `HttpClient`, sem bibliotecas externas
- JUnit 5 (testes automatizados)

---

## Estrutura do repositório

```
(raiz do repositório)
├── README.md
├── Desafio 1 – Cronograma (PDF)
├── Desafio 2 – Correlação com os ODS (PDF)
├── Desafio 3 – Relatório final (PDF)
└── Urna-ciidada-Av3/                  Projeto Java (Maven)
    ├── pom.xml
    ├── config.exemplo.properties      Modelo do arquivo de configuração
    ├── docs/modelagem.md              Casos de uso, classes e dados do Firebase
    └── src/
        ├── main/java/br/unijorge/urna/
        │   ├── Main.java              Inicia a aplicação e monta as dependências
        │   ├── model/                 Cargo, Candidato (abstrata), CandidatoProporcional,
        │   │                          CandidatoMajoritario, TipoVoto, Voto
        │   ├── persistencia/          Documento, ArquivoLocal, Firebase, Armazenamento
        │   ├── service/               Catalogo, UrnaService, QuestionarioService, Dicas
        │   └── ui/                    UrnaFrame, QuestionarioDialog
        └── test/java/                 Testes JUnit 5
```

### Programação Orientada a Objetos

| Conceito | Onde aparece |
|---|---|
| **Abstração** | `Candidato` é uma classe abstrata, com o método abstrato `getCargo()` |
| **Herança** | `CandidatoProporcional` e `CandidatoMajoritario` herdam de `Candidato` |
| **Polimorfismo** | `getDescricao()` é sobrescrito no candidato majoritário, e cada subclasse implementa `getCargo()` |
| **Encapsulamento** | Atributos privados com getters; o estado da votação fica dentro do `UrnaService` |

A tela (`ui`) não contém regras de votação: ela apenas chama o `UrnaService` e redesenha o resultado. Assim, as regras podem ser testadas sem abrir janela.

---

## Como executar

### Requisitos

- **JDK 17 ou superior** (é preciso o JDK completo, com o `javac`)
- **Maven 3.8+** (opcional, para empacotar e rodar os testes; o IntelliJ já traz um Maven embutido)

### No IntelliJ IDEA

1. Em *File > Open*, entre na pasta **`Urna-ciidada-Av3`** e selecione o arquivo **`pom.xml`**. Escolha *Open as Project*.
2. Aguarde a importação do Maven e confirme o JDK 17+ em *File > Project Structure > Project*.
3. Abra `src/main/java/br/unijorge/urna/Main.java` e clique no triângulo verde ao lado do método `main`.
4. Se o IntelliJ criar uma configuração de execução, confirme que o *Working directory* é a pasta `Urna-ciidada-Av3` (é lá que fica o `config.properties`).

### Pelo terminal

Dentro da pasta `Urna-ciidada-Av3`:

```bash
mvn clean package
java -jar target/urna-cidada.jar
```

Execute sempre a partir da pasta onde está o `config.properties`, pois é de lá que o programa lê a configuração e onde grava o arquivo `dados-urna.csv`.

---

## Configuração

1. Dentro de `Urna-ciidada-Av3`, copie `config.exemplo.properties` para `config.properties`.
2. Troque a senha do mesário (`mesario.senha`). A senha padrão é `1234`.
3. Para usar o Firebase, preencha `firebase.projectId` e `firebase.apiKey`. Se ficarem em branco, o programa funciona só em modo local.

| Chave | Descrição | Padrão |
|---|---|---|
| `firebase.projectId` | ID do projeto no Firebase | vazio (modo local) |
| `firebase.apiKey` | Chave de API da Web do projeto | vazio (modo local) |
| `mesario.senha` | Senha do mesário | `1234` |
| `mesario.exigirLiberacao` | A urna só vota depois que o mesário libera | `true` |
| `ui.telaCheia` | Abre em tela cheia | `false` |
| `ui.tempoFimSegundos` | Tempo da tela de FIM, com a dica | `8` |

> **Atenção:** o `config.properties` contém a chave de API e **não deve ser enviado ao GitHub**. Ele, o arquivo de dados `dados-urna.csv` e a pasta `target/` estão no `.gitignore`.

### Configurando o Firebase

1. No [console do Firebase](https://console.firebase.google.com), crie um projeto e um banco **Cloud Firestore** (edição Standard).
2. Em *Configurações do projeto*, copie o **ID do projeto** e a **Chave de API da Web**.
3. Em *Firestore > Regras*, para a demonstração, publique:

```
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /votos/{id}          { allow create, read: if true; }
    match /questionarios/{id}  { allow create, read: if true; }
  }
}
```

Essas regras permitem criar e ler documentos, mas não alterar nem apagar. Mesmo assim, elas são **públicas**: use apenas durante a oficina, com dados fictícios, e restrinja as regras ou apague o projeto depois.

### Dados gravados

O Firestore é um banco NoSQL orientado a documentos. O projeto usa duas coleções, e em ambas o id do documento é um UUID gerado pelo programa (o que torna o reenvio seguro: um mesmo voto nunca é gravado duas vezes).

- **`votos`**: `cargo`, `tipo` (NOMINAL, BRANCO ou NULO), `numero` e `momento`. Cada eleitor gera dois documentos (um por cargo), sem nenhum dado que o identifique. O tipo NOMINAL é o voto em um candidato.
- **`questionarios`**: `fase` (ANTES ou DEPOIS), `serie`, `momento` e as respostas `q1` a `q5` (e `q6` apenas no questionário "depois").

---

## Atalhos do teclado

| Tecla | Ação |
|---|---|
| `0` a `9` | Digitar o número |
| `Enter` | CONFIRMA |
| `Backspace` | CORRIGE |
| `B` | BRANCO |
| `F2` | Liberar voto (mesário, pede senha) |
| `F11` | Tela cheia |

---

## Testes

Dentro da pasta `Urna-ciidada-Av3`:

```bash
mvn test
```

Os 17 testes automatizados cobrem as regras da urna, o questionário, a persistência (inclusive queda de internet e reenvio) e a comunicação com o Firebase, esta última contra um servidor HTTP simulado, sem precisar de internet.

---

## Privacidade

- O voto é **anônimo**: guarda apenas o cargo, o número ou tipo, o horário e um identificador aleatório. Os dois votos de um mesmo eleitor não têm ligação entre si.
- O questionário também é anônimo: guarda a série e as notas, sem nome.
- A participação na oficina é voluntária.

## Limitações conhecidas

Este é um simulador **educativo**, e não um sistema de votação real:

- Não reproduz a segurança da urna eletrônica oficial (sem criptografia, boletim de urna ou auditoria).
- As regras de segurança sugeridas para o Firestore são públicas e adequadas apenas à demonstração.
- A senha do mesário fica em texto simples no arquivo de configuração.
- A leitura das respostas do Firebase usa expressões regulares. Em produção, o ideal seria uma biblioteca de JSON.

---

## Objetivos de Desenvolvimento Sustentável

- **ODS 16 – Paz, Justiça e Instituições Eficazes**, metas 16.6, 16.7 e 16.10: ajuda os participantes a compreender uma das principais instituições democráticas e fortalece a capacidade crítica diante de informações falsas.
- **ODS 4 – Educação de Qualidade**, meta 4.7: leva conteúdo prático sobre processo eleitoral e alfabetização midiática para a comunidade acadêmica.

---

## Equipe

**Turma C** (Ciência da Computação, UNIJORGE)

- Aquiles Maciel Amaral
- Carlos Vinicius Dias Souza
- Lara Cibele Rodrigues de Jesus
- Ruan Alberto Santana Cirqueira

**Professor / orientador:** Nirton Afonso de Oliveira Filho

---

## Referências

- BRASIL. Tribunal Superior Eleitoral. *Simulador de votação*. https://www.tse.jus.br/hotsites/simulador-de-votacao/
- BRASIL. Ministério da Educação. *Base Nacional Comum Curricular (BNCC)*. Brasília: MEC, 2018.
- NAÇÕES UNIDAS NO BRASIL. *ODS 16* e *ODS 4*. https://brasil.un.org/pt-br
- GOOGLE. *Documentação oficial do Firebase*. https://firebase.google.com/docs
- ORACLE. *Java Platform, Standard Edition: API Swing*. https://docs.oracle.com/javase/

---

Projeto desenvolvido para fins acadêmicos e educativos.
