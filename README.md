# Sistema de Atendimento de Clínica Médica

Projeto de Estrutura de Dados em Java que simula o fluxo de atendimento de uma clínica. As estruturas
(lista, fila com prioridade e pilha) foram implementadas do zero sobre arrays, sem usar `java.util.List`,
`Queue` ou `Stack`, para praticar Tipos Abstratos de Dados (TADs). O sistema pode ser usado pelo
**terminal** ou por uma **interface web** com API REST, sem nenhuma dependência além do JDK.

## Funcionalidades

- Cadastro de pacientes (ID manual ou gerado automaticamente).
- Fila de espera com prioridade: Emergência, depois Urgência, depois Normal. Na mesma prioridade, vale a ordem de chegada.
- Chamada do próximo paciente, com registro no histórico de atendimentos.
- Cancelamento do último atendimento (o paciente volta para a fila).
- Desfazer a última operação (cadastro, entrada na fila, chamada ou cancelamento).

## Validações e tratamento de erros

- Nome (até 80 caracteres) e motivo da consulta (até 120) são obrigatórios; o ID deve ser positivo e único.
- A prioridade aceita apenas Emergência, Urgência ou Normal (com ou sem acento).
- As regras lançam `ClinicaException` (`INVALIDO`, `NAO_ENCONTRADO` ou `CONFLITO`). O terminal mostra a mensagem
  e a API converte o tipo em status HTTP: 400, 404 e 409.

## Estruturas de dados

| Classe | TAD | Papel no sistema |
| --- | --- | --- |
| `ListaPacientes` | Lista (array dinâmico) | Cadastro de pacientes, busca e remoção por ID |
| `FilaDeAtendimento` | Fila com prioridade (array ordenado) | Ordem de chamada dos pacientes |
| `HistoricoAtendimentos` | Pilha (LIFO) | Atendimentos realizados; o último atendido é o primeiro a sair |
| `PilhaOperacoes` | Pilha (LIFO) | Operações realizadas, usada para desfazer |

Todas dobram a capacidade do array quando ficam cheias.

## Arquitetura

```text
ClinicaMedica/src/main/java/clinica/
├── ClinicaApp.java            # main: terminal (padrão) ou --web
├── model/                     # TADs e entidades, sem nenhuma impressão no console
│   ├── Paciente, Prioridade, Operacao, TipoOperacoes
│   └── ListaPacientes, FilaDeAtendimento, HistoricoAtendimentos, PilhaOperacoes
├── service/                   # regras de negócio (usadas pelo terminal e pela web)
│   ├── ClinicaService
│   └── ClinicaException
├── util/Menu.java             # interface de terminal
└── web/                       # servidor HTTP (com.sun.net.httpserver) e JSON
    ├── ClinicaWebServer
    └── Json
ClinicaMedica/src/main/resources/web/index.html   # interface web
ClinicaMedica/src/test/java/                      # testes JUnit 5
```

## Como executar

Pré-requisitos: JDK 17 ou superior e Maven.

```bash
cd ClinicaMedica
mvn package
```

Terminal:

```bash
java -jar target/clinica-medica-1.0.0.jar
```

Interface web (abra http://localhost:8080 no navegador):

```bash
java -jar target/clinica-medica-1.0.0.jar --web          # porta 8080
java -jar target/clinica-medica-1.0.0.jar --web 9090     # outra porta
```

Sem Maven, também é possível compilar direto com o JDK:

```bash
mkdir -p out
javac -encoding UTF-8 -d out $(find src/main/java -name '*.java')
cp -r src/main/resources/* out/
java -cp out clinica.ClinicaApp --web
```

No terminal do Windows, se os acentos aparecerem errados, rode `chcp 65001` antes.

## API REST

| Método | Rota | Descrição | Respostas |
| --- | --- | --- | --- |
| GET | `/api/pacientes` | Lista os pacientes | 200 |
| POST | `/api/pacientes` | Cadastra `{nome, motivoConsulta, prioridade, id?}` | 201, 400, 409 |
| GET | `/api/pacientes/{id}` | Busca um paciente | 200, 404 |
| GET | `/api/fila` | Fila na ordem de chamada | 200 |
| POST | `/api/fila/{id}` | Coloca o paciente na fila | 200, 404, 409 |
| POST | `/api/fila/chamar` | Chama o próximo da fila | 200, 404 |
| GET | `/api/historico` | Pacientes já atendidos | 200 |
| POST | `/api/historico/cancelar-ultimo` | Cancela o último atendimento | 200, 404 |
| POST | `/api/desfazer` | Desfaz a última operação | 200, 404 |

Erros retornam `{"erro": "mensagem"}`. Exemplo:

```bash
curl -X POST localhost:8080/api/pacientes -H 'Content-Type: application/json' \
  -d '{"nome":"Ana","motivoConsulta":"Dor de cabeça","prioridade":"Urgência"}'
curl -X POST localhost:8080/api/fila/1
curl -X POST localhost:8080/api/fila/chamar
```

Os dados ficam apenas em memória e são perdidos ao encerrar o programa.

## Testes

```bash
cd ClinicaMedica
mvn test
```

Os testes cobrem as estruturas de dados, as regras do serviço (incluindo todos os tipos de "desfazer"), o
leitor de JSON e a API HTTP de ponta a ponta (o teste sobe o servidor numa porta livre e faz requisições reais).

## Autor

Desenvolvido por Eilton Neto ([@eiltonneto](https://github.com/eiltonneto)).
