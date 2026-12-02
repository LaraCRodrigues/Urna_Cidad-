# Urna Cidadã — Simulador de Urna Eletrônica

## 1. Equipe

**Integrantes:**
- [Aquiles Maciel Amaral]
- [Carlos Vinicius Dias Souza]
- [Lara Cibele Rodrigues de Jesus]
- [Ruan Alberto Santana Cirqueira]

**Instituição:** UNIJORGE  
**Disciplina:** Programação Orientada a Objetos (POO)  
**Projeto:** Oficina de Extensão — Urna Cidadã

---

## 2. Sobre o Projeto

A **Urna Cidadã** é um simulador educativo de urna eletrônica desenvolvido em Java, utilizando a biblioteca Swing para construção da interface gráfica e Firebase Cloud Firestore para armazenamento e sincronização dos dados.

O projeto foi desenvolvido como parte da oficina de extensão da disciplina de Programação Orientada a Objetos da UNIJORGE, com o objetivo de proporcionar uma experiência interativa sobre o processo de votação, cidadania e conscientização contra a desinformação.

Todos os candidatos e partidos utilizados no sistema são fictícios. O projeto possui finalidade exclusivamente educativa.

## 3. Tecnologias Utilizadas

- **Java:** linguagem principal de desenvolvimento.
- **Java Swing:** construção da interface gráfica.
- **Maven:** gerenciamento do projeto e execução dos testes.
- **JUnit 5:** testes automatizados.
- **Firebase Cloud Firestore:** banco de dados em nuvem.
- **API REST do Firestore:** comunicação entre a aplicação Java e o Firebase.
- **Git/GitHub:** versionamento e organização do código.

## 4. Funcionalidades

### Sistema de votação
- Votação para vereador, com números de 5 dígitos.
- Votação para prefeito, com números de 2 dígitos.
- Opções de voto em branco e voto nulo.
- Funções CORRIGE e CONFIRMA.
- Exibição das informações dos candidatos durante a votação.

### Área do mesário
- Liberação da votação utilizando a tecla F2.
- Proteção por senha.
- Acesso à apuração dos votos.
- Consulta aos resultados dos questionários.

### Conscientização e cidadania
- Instruções exibidas na tela de espera.
- Apresentação de dicas contra a desinformação ao final de cada votação.
- Questionário anônimo aplicado antes e depois da oficina.
- Cálculo da média e da variação das respostas para avaliação da atividade.

### Armazenamento e sincronização
- Armazenamento local dos votos em arquivo CSV.
- Integração com Firebase Cloud Firestore.
- Envio dos registros para o banco de dados em nuvem.
- Sincronização posterior dos registros quando a conexão com a internet estiver indisponível.
- Prevenção de duplicidade durante a sincronização.

## 5. Estrutura do Projeto

```text
urna-cidada/
│
├── docs/
│   ├── guia-de-estudo.md
│   └── modelagem.md
│
├── src/
│   ├── main/
│   │   └── java/br/unijorge/urna/
│   │       ├── Main.java
│   │       ├── model/
│   │       ├── persistencia/
│   │       ├── service/
│   │       └── ui/
│   │
│   └── test/
│       └── java/
│
├── config.exemplo.properties
├── config.properties
├── dados-urna.csv
├── pom.xml
├── compilar.sh
├── executar.sh
└── README.md
```

### Organização dos pacotes

- **model:** classes responsáveis pela representação dos dados e entidades do sistema.
- **persistencia:** armazenamento local, comunicação com Firebase e gerenciamento dos registros.
- **service:** regras de negócio, processamento da votação, catálogo de candidatos e questionários.
- **ui:** componentes gráficos e telas da aplicação.
- **docs:** documentação técnica, modelagem e material de estudo.

## 6. Integração com Firebase

O sistema utiliza o **Firebase Cloud Firestore** como banco de dados em nuvem, permitindo armazenar os registros de votação e os questionários.

A comunicação é realizada por meio da API REST do Firestore, diretamente pela aplicação Java, sem necessidade do Firebase Admin SDK.

### Configuração

1. Crie um projeto no [Firebase Console](https://console.firebase.google.com/).
2. Crie um banco de dados Cloud Firestore.
3. Obtenha o ID do projeto e a Web API Key nas configurações do Firebase.
4. Na raiz do projeto, copie o arquivo `config.exemplo.properties` e renomeie a cópia para `config.properties`.
5. Preencha as configurações:

```properties
firebase.projectId=urnacidada-ae62c
firebase.apiKey=AIzaSyBb-y9gnm1s6v9ACj5zVl8FZGboAQyos1E

mesario.senha=1234
mesario.exigirLiberacao=true

ui.telaCheia=false
ui.tempoFimSegundos=8
```

O arquivo `config.properties` deve permanecer na mesma pasta do `pom.xml` e não deve ser enviado ao GitHub.

### Coleções do Firestore

O sistema utiliza as seguintes coleções:

- **votos:** armazenamento dos registros de votação, incluindo cargo, número, tipo e momento do voto.
- **questionarios:** armazenamento das respostas dos questionários aplicados durante a oficina.

### Regras de acesso

Para uma demonstração educativa, as regras podem permitir operações de leitura e criação:

```javascript
rules_version = '2';

service cloud.firestore {
  match /databases/{database}/documents {
    match /votos/{id} {
      allow create, read: if true;
    }

    match /questionarios/{id} {
      allow create, read: if true;
    }
  }
}
```

**Atenção:** essas regras permitem acesso público aos dados e não são adequadas para produção. Utilize somente com dados fictícios e em ambiente controlado. Após a oficina, restrinja ou remova as permissões públicas.

## 7. Armazenamento Offline

A aplicação foi preparada para continuar funcionando mesmo quando não houver conexão com a internet.

Os registros são armazenados localmente em `dados-urna.csv`. Quando a conexão é restabelecida, o sistema tenta enviar os registros pendentes ao Firestore, evitando duplicações.

Dessa maneira, a votação pode continuar durante eventuais interrupções de conexão.

## 8. Como Executar

**Requisitos:**
- JDK 17 ou superior.
- Maven.
- IntelliJ IDEA ou outra IDE compatível com Java.

### Pelo IntelliJ IDEA

1. Abra o projeto no IntelliJ.
2. Confira o arquivo `config.properties`.
3. Localize a classe `Main.java`.
4. Execute o método `main()`.

### Pelo Maven

Para compilar o projeto e executar os testes:

```bash
mvn clean package
```

Para executar o arquivo JAR gerado:

```bash
java -jar target/urna-cidada.jar
```

Também é possível utilizar os scripts:

```bash
./compilar.sh
./executar.sh
```

Execute sempre na pasta principal do projeto, onde está localizado o `config.properties`.

## 9. Atalhos do Sistema

| Tecla | Função |
|---|---|
| 0 a 9 | Digitar número do candidato |
| Enter | Confirmar |
| Backspace | Corrigir |
| B | Votar em branco |
| F2 | Liberar votação (mesário) |
| F11 | Alternar tela cheia |

## 10. Documentação Complementar

Para conhecer melhor o funcionamento e a organização do projeto, consulte:

- `docs/guia-de-estudo.md` — material de apoio para compreender o funcionamento do sistema.
- `docs/modelagem.md` — diagramas e modelo de dados utilizados no desenvolvimento.

---

**Urna Cidadã — Educação, tecnologia e cidadania.**

Projeto acadêmico desenvolvido para a oficina de extensão da disciplina de Programação Orientada a Objetos — UNIJORGE.
