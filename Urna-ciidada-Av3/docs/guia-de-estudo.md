# Guia de estudo e apresentação: Urna Cidadã

Use este guia para se preparar para as perguntas do professor. Está em ordem de prioridade: o que mais provavelmente
será cobrado vem primeiro. Em cada item há o arquivo onde o assunto aparece no código.

---

## 1. Visão geral para falar nos primeiros 2 minutos

"A Urna Cidadã simula a votação da urna eletrônica em dois cargos, vereador e prefeito. Foi feita em Java com
interface Swing e guarda os dados em arquivo local e no Firebase. Ela é usada numa oficina com estudantes do ensino
médio, junto com uma conversa sobre desinformação. Todos os candidatos são fictícios."

Arquitetura em 3 camadas (desenhe isso no quadro):

```
 ui/            tela (Swing): desenha e repassa cliques      UrnaFrame, QuestionarioDialog
 service/       regras do negócio, sem Swing                 UrnaService, QuestionarioService
 model/         dados do domínio                             Candidato, Cargo, Voto
 persistencia/  onde os dados ficam guardados                Armazenamento, ArquivoLocal, Firebase
```

Pergunta provável: **"Por que o UrnaService não tem nenhum código de Swing?"**
Resposta: para separar responsabilidades. A tela pode mudar (Swing, web, celular) sem mexer nas regras, e as regras
podem ser testadas sem abrir janela (por isso tenho testes automáticos).

---

## 2. POO: estude com mais atenção (é a disciplina)

### Os 4 pilares, e onde cada um aparece

| Pilar | Onde está | Como explicar |
|---|---|---|
| **Abstração** | `Candidato` é `abstract` com o método abstrato `getCargo()` | "Candidato representa o que há de comum (número, nome, partido), mas não existe um candidato genérico. Só vereador ou prefeito." |
| **Herança** | `CandidatoProporcional` e `CandidatoMajoritario` estendem `Candidato` | "Reaproveitam atributos e métodos. O majoritário acrescenta o vice." |
| **Polimorfismo** | `getDescricao()` sobrescrito em `CandidatoMajoritario`; `getCargo()` implementado de formas diferentes | "O `Catalogo` guarda `Candidato`, e cada objeto responde do seu jeito." |
| **Encapsulamento** | Atributos `private final` com getters (`Voto`, `Candidato`); o estado da votação fica dentro do `UrnaService` | "A tela não altera os dígitos direto: ela chama `digitar()`, e o serviço valida as regras." |

Perguntas prováveis:

- **Diferença entre classe abstrata e interface?** Classe abstrata pode ter atributos e métodos prontos, e uma
  classe só herda de uma. Interface define um contrato (o que fazer), e uma classe pode implementar várias.
  Neste projeto usei classe abstrata porque `Candidato` tem atributos em comum.
- **Por que `Candidato` é abstrata?** Porque não faz sentido criar `new Candidato(...)` sem dizer o cargo.
- **O que é sobrescrita (`@Override`) e sobrecarga?** Sobrescrita é reescrever um método herdado (`getDescricao`).
  Sobrecarga é o mesmo nome com parâmetros diferentes (o construtor `Armazenamento` com 2 e com 3 parâmetros).
- **Herança ou composição?** `Armazenamento` *tem um* `ArquivoLocal` e *tem um* `Firebase` (composição). Candidatos
  *são* candidatos (herança). Regra prática: "é um" = herança; "tem um" = composição.
- **O que é um `enum` e por que usar em `Cargo`?** Conjunto fixo de valores com comportamento. `Cargo` guarda o
  título e a quantidade de dígitos (5 para vereador, 2 para prefeito), sem números "soltos" pelo código.
- **O que são os métodos `static` `Voto.nominal()`, `Voto.branco()`, `Voto.nulo()`?** São métodos de fábrica:
  deixam claro o tipo de voto criado e geram o id e o horário em um só lugar.
- **O que é `Optional` em `getCandidatoAtual()`?** Representa "pode ou não existir" sem usar `null`. Número
  inexistente devolve `Optional.empty()`, o que vira voto nulo.

---

## 3. Regras da urna (o professor pode testar na hora)

Estude o `UrnaService` com calma. Pontos que costumam ser perguntados:

- **Estados:** `AGUARDANDO` (bloqueada), `VOTANDO` e `FINALIZADO`. O mesário libera com F2 e senha.
- **Branco** só funciona se nenhum dígito foi digitado (igual à urna real).
- **Nulo:** número completo que não existe no catálogo.
- **CONFIRMA** com número incompleto não faz nada (apita).
- **Ordem:** vereador (5 dígitos) e depois prefeito (2 dígitos).
- **Os votos só são gravados no fim**, depois dos dois cargos, em `confirma()`.
- **Anonimato:** o voto guarda só cargo, número/tipo, horário e um id aleatório. Nada liga os dois votos do mesmo
  eleitor nem identifica a pessoa.

Pergunta provável: **"E se o eleitor fechar o programa no meio?"** O voto parcial se perde, porque só gravamos ao
final. Isso evita registrar voto incompleto.

---

## 4. Swing (interface gráfica)

| Conceito | Onde | O que dizer |
|---|---|---|
| `JFrame` | `UrnaFrame` | Janela principal. |
| Layouts | `BorderLayout` (janela), `GridLayout` (teclado), `CardLayout` (troca de telas), layout nulo (tela de votação) | Cada layout organiza os componentes de um jeito. No layout nulo eu defino a posição de cada item à mão. |
| **Eventos** | `addActionListener(e -> ...)` nos botões | Quando o botão é clicado, o Swing chama o código. É o padrão **Observer**. |
| **Key Bindings** | método `criarAtalhos()` | Liga teclas do teclado às mesmas ações dos botões. |
| **EDT** | `SwingUtilities.invokeLater` em `Main` | Toda a interface Swing deve ser criada e alterada na thread de eventos. |
| **SwingWorker** | `mostrarEmSegundoPlano()` | A apuração pode demorar (usa a internet); faço em outra thread para a tela não congelar. |
| `Timer` (Swing) | tela de FIM e barra de status | Dispara uma ação depois de um tempo, já na thread certa. |
| `JOptionPane` | senha, mensagens, apuração | Caixas de diálogo prontas. |

Pergunta provável: **"Por que não colocar a regra de votação dentro do botão?"** Porque misturaria tela com regra
(código difícil de testar e de reaproveitar). O botão só chama `urna.confirma()` e depois redesenha a tela.

Pergunta provável: **"O que é a EDT e o que acontece se eu travar ela?"** É a thread que desenha a interface e
trata cliques. Se uma operação longa rodar nela (como uma chamada de internet), a janela congela.

---

## 5. Firebase e banco NoSQL (parte da proposta)

- **Cloud Firestore** é um banco **NoSQL orientado a documentos**: não há tabelas e linhas, mas **coleções** de
  **documentos**. Aqui há duas coleções: `votos` e `questionarios`.
- **Por que NoSQL?** A proposta cita a sincronização em nuvem e a facilidade de integração. Os dados são simples,
  sem relacionamentos complexos, e cada voto é independente.
- **SQL x NoSQL:** SQL tem esquema fixo e relacionamentos (JOIN). NoSQL tem esquema flexível e escala fácil, mas
  não faz JOIN.
- **Como me conecto?** Pela **API REST** do Firestore, com `HttpClient` do Java 11+ (classe `Firebase`). Enviar é
  um `POST`; ler é um `GET` que vem paginado (até 300 documentos por página).
- **Por que REST e não o SDK oficial?** Para não depender de bibliotecas e de chave de conta de serviço, o que
  simplifica a instalação nos computadores da oficina. O SDK oficial seria o caminho para um sistema em produção.
- **Idempotência (ponto forte para falar):** cada documento tem um id único (UUID), e o `POST` usa esse id. Se o
  mesmo voto for reenviado, o Firestore responde `409` (já existe) e eu trato como sucesso. Assim reenviar nunca
  duplica voto.
- **Funciona sem internet?** Sim. Todo registro vai primeiro para o arquivo local. O que não subiu fica com
  `enviado=false` e é reenviado a cada 20 segundos (ou pelo menu "Sincronizar agora").
- **Como leio a resposta?** Com expressões regulares (`Pattern` e `Matcher`) em `Firebase.listar()`. Funciona
  porque todos os campos são texto e eu controlo o formato.

### Limitações (o professor pode perguntar, e admitir é melhor que esconder)

- A **API key** vai no `config.properties` (fora do GitHub) e as **regras do Firestore são públicas** durante a
  oficina. Em produção seria preciso autenticação e regras restritas.
- A **senha do mesário** está em texto simples no arquivo de configuração: serve para a oficina, não para uma
  eleição real.
- Ler JSON com **regex** é frágil: se o Firebase mudasse o formato, quebraria. O ideal seria uma biblioteca de
  JSON (Gson ou Jackson).
- Este simulador **não tem a segurança da urna real** (sem criptografia, sem boletim de urna, sem auditoria). É
  educativo.

---

## 6. Persistência local

- Arquivo `dados-urna.csv`, uma linha por documento: `colecao;id;enviado;campo=valor|campo=valor`.
- `ArquivoLocal` usa `synchronized` nos métodos porque a tela e a thread de sincronização podem acessar o arquivo
  ao mesmo tempo.
- **Por que `Armazenamento` existe?** Para esconder da regra da urna o "onde guardar". O `UrnaService` só chama
  `salvar()` e `listar()`, sem saber se é arquivo ou nuvem.

Pergunta provável: **"O que é `synchronized`?"** Garante que só uma thread por vez execute aquele trecho, evitando
que duas threads escrevam no arquivo ao mesmo tempo e o corrompam.

---

## 7. Tópicos de extensão (a proposta em PDF)

Revise o PDF, porque a banca de extensão costuma perguntar:

- **ODS 16** (Paz, Justiça e Instituições Eficazes), metas 16.6, 16.7 e 16.10; **ODS 4**, meta 4.7.
- **Público:** estudantes do 2º e 3º ano do ensino médio de escola pública em Salvador (15 a 18 anos).
- **Apartidária:** candidatos e partidos fictícios, sem relação com pessoas reais.
- **Impacto medido** com o questionário antes e depois (5 perguntas, escala de 1 a 5). A tela do mesário mostra as
  médias e a variação, que vão para o Relatório Final (Desafio 3).
- **Cuidado com menores:** o questionário é anônimo e a escola precisa autorizar a atividade.
- **Articulação ensino, pesquisa e extensão:** ensino (POO, Swing, NoSQL), pesquisa (levantamento sobre
  desinformação e deepfakes), extensão (oficina na escola).

---

## 8. Roteiro de demonstração (5 a 7 minutos)

1. Abrir o programa: mostrar a tela de espera e as instruções.
2. Mesário libera (F2 + senha) e você vota: vereador `12345`, mostrar nome e partido; CONFIRMA; prefeito `22`.
3. Mostrar a tela de FIM com a dica contra desinformação.
4. Fazer um voto em **branco** e um **nulo** (`99999`) para mostrar as regras.
5. **Mesário > Apuração**: mostrar a contagem e a "fonte dos dados" (nuvem ou local).
6. **Mesário > Resultados do questionário** (depois de responder um "antes" e um "depois").
7. Abrir o **console do Firebase** mostrando os documentos da coleção `votos`.
8. (Opcional, impressiona) Desligar o Wi-Fi, votar, e mostrar "aguardando envio" na barra de status; ligar de novo
   e mostrar que o voto sobe sozinho.
9. Mostrar a pasta `test/` e rodar `mvn test`.

**Dicas:** teste tudo no computador da apresentação antes; deixe o Firebase configurado e uma cópia do
`dados-urna.csv` de exemplo; tenha o diagrama de classes (`docs/modelagem.md`) aberto.

---

## 9. Se o professor pedir para alterar o código na hora

Os pedidos mais comuns e onde mexer:

| Pedido | Onde |
|---|---|
| Adicionar um candidato | `Catalogo` (um `add(...)`) |
| Mudar a quantidade de dígitos | `Cargo` (segundo parâmetro do enum) |
| Adicionar um terceiro cargo | `Cargo` (novo valor), `UrnaService.etapas`, nova subclasse de `Candidato` |
| Mudar o tempo da tela de FIM | `config.properties` (`ui.tempoFimSegundos`) |
| Trocar a senha | `config.properties` (`mesario.senha`) |
| Nova pergunta no questionário | `QuestionarioService.PERGUNTAS` |
| Nova dica | `Dicas.TODAS` |
