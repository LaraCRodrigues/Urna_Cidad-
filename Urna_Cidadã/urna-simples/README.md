# Urna Cidadã (versão simplificada)

Simulador educativo da urna eletrônica em Java + Swing + Firebase, para a oficina de extensão da disciplina de
Programação Orientada a Objetos (UNIJORGE). Candidatos e partidos são **fictícios**.

Para estudar e apresentar: veja `docs/guia-de-estudo.md`. Diagramas e modelo de dados: `docs/modelagem.md`.

## Funcionalidades
- Votação em vereador (5 dígitos) e prefeito (2 dígitos), com BRANCO, CORRIGE, CONFIRMA e voto nulo.
- Mesário: libera o voto (F2) e vê apuração e resultados do questionário, tudo com senha.
- Instruções na tela de espera e dica contra desinformação ao final de cada voto.
- Questionário anônimo antes e depois da oficina, com média e variação.
- Salva em arquivo local e no Firebase; sem internet, reenvia depois sem duplicar.
- Tela cheia (F11) para a oficina.

## Estrutura
```
src/main/java/br/unijorge/urna/
├── Main.java
├── model/          Cargo, Candidato (abstrata), CandidatoProporcional, CandidatoMajoritario, TipoVoto, Voto
├── persistencia/   Documento, ArquivoLocal, Firebase, Armazenamento
├── service/        Catalogo, UrnaService, QuestionarioService, Dicas
└── ui/             UrnaFrame, QuestionarioDialog
src/test/java/      testes JUnit 5
```

## Como executar
Requer JDK 17 ou superior.

```
./compilar.sh
./executar.sh
```

Com Maven (roda os testes e gera o `.jar`): `mvn clean package` e depois `java -jar target/urna-cidada.jar`.
Rode sempre na pasta do `config.properties`.

## Configuração
1. Copie `config.exemplo.properties` para `config.properties` (ele não vai para o GitHub).
2. Troque `mesario.senha` (a padrão é `1234`).
3. Para usar o Firebase, preencha `firebase.projectId` e `firebase.apiKey`. Sem isso, tudo fica só no arquivo
   `dados-urna.csv`.

### Firebase
1. No console do Firebase, crie um projeto e um banco Firestore.
2. Copie o ID do projeto e a chave de API da Web (Configurações do projeto).
3. Em Firestore > Regras, para a demonstração:

```
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /votos/{id}          { allow create, read: if true; }
    match /questionarios/{id}  { allow create, read: if true; }
  }
}
```

Essas regras são públicas: use só na oficina, com dados fictícios, e restrinja ou apague o projeto depois.

## Atalhos
0 a 9 digitam | Enter confirma | Backspace corrige | B branco | F2 libera voto (mesário) | F11 tela cheia
