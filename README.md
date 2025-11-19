# Golden Raspberry Awards API

API RESTful para leitura de indicados e vencedores da categoria **Pior Filme** do Golden Raspberry Awards.

## 📋 Descrição

Esta aplicação fornece um endpoint REST que retorna informações sobre os produtores que obtiveram o maior e menor intervalo entre dois prêmios consecutivos do Golden Raspberry Awards na categoria Pior Filme.

## 🏗️ Arquitetura

O projeto segue a **Arquitetura Hexagonal (Ports and Adapters)** com as seguintes camadas:

```
├── domain/                 # Camada de Domínio (Core)
│   ├── model/             # Entidades de domínio
│   └── port/              # Interfaces (Ports)
│       ├── inbound/       # Use Cases
│       └── outbound/      # Repositories
├── application/           # Camada de Aplicação
│   └── service/          # Implementação dos Use Cases
├── infrastructure/        # Camada de Infraestrutura
│   ├── persistence/      # Adaptadores JPA
│   └── loader/           # Carregador de dados CSV
└── adapter/              # Adaptadores de entrada
    └── inbound/
        └── rest/         # Controllers REST
```

## 🛠️ Tecnologias Utilizadas

- **Java 21**
- **Spring Boot 3.2.0**
- **Spring Data JPA**
- **H2 Database** (banco de dados em memória)
- **Maven**
- **Lombok**
- **OpenCSV**
- **REST Assured** (testes de integração)
- **JUnit 5**

## 📦 Pré-requisitos

- Java 21 ou superior
- Maven 3.6+

## 🚀 Como Executar a Aplicação

### 1. Clone o repositório (se aplicável) ou navegue até o diretório do projeto:

```bash
cd apiPior
```

### 2. Compile o projeto:

```bash
mvn clean install
```

### 3. Execute a aplicação:

```bash
mvn spring-boot:run
```

Ou execute o JAR gerado:

```bash
java -jar target/awards-api-1.0.0.jar
```

A aplicação será iniciada na porta **8080**.

## 📊 Endpoints da API

### Obter Intervalos de Prêmios dos Produtores

**Endpoint:** `GET /api/v1/producers/awards/intervals`

**Descrição:** Retorna os produtores com maior e menor intervalo entre dois prêmios consecutivos.

**Exemplo de Request:**
```bash
curl http://localhost:8080/api/v1/producers/awards/intervals
```

**Exemplo de Response:**
```json
{
  "min": [
    {
      "producer": "Producer 1",
      "interval": 1,
      "previousWin": 2008,
      "followingWin": 2009
    }
  ],
  "max": [
    {
      "producer": "Producer 2",
      "interval": 10,
      "previousWin": 1980,
      "followingWin": 1990
    }
  ]
}
```

## 🧪 Executando os Testes de Integração

Os testes de integração garantem que os dados obtidos estão de acordo com os dados fornecidos na especificação.

### Executar todos os testes:

```bash
mvn test
```

### Executar apenas os testes de integração:

```bash
mvn test -Dtest=AwardsApiIntegrationTest
```

### Executar com relatório detalhado:

```bash
mvn clean test
```

## 📝 Testes Implementados

Os testes de integração verificam:

1. ✅ Status HTTP 200 na resposta
2. ✅ Estrutura JSON correta (campos `min` e `max`)
3. ✅ Presença de todos os campos obrigatórios (`producer`, `interval`, `previousWin`, `followingWin`)
4. ✅ Integridade dos dados (intervalo calculado corretamente)
5. ✅ Lógica de negócio (min ≤ max)
6. ✅ Validação com dados conhecidos do CSV

## 💾 Banco de Dados

- **SGBD:** H2 Database (em memória)
- **URL:** `jdbc:h2:mem:goldenraspberry`
- **Console H2:** Disponível em `http://localhost:8080/h2-console` (para debug)
  - Username: `sa`
  - Password: *(em branco)*

## 📂 Dados de Entrada

Os dados são carregados automaticamente do arquivo `src/main/resources/movielist.csv` ao iniciar a aplicação.

Formato do CSV:
```csv
year;title;studios;producers;winner
1980;Can't Stop the Music;Associated Film Distribution;Allan Carr;yes
```

## 🎯 Nível de Maturidade de Richardson

A API implementa o **Nível 2** do Modelo de Maturidade de Richardson:
- ✅ Recursos identificados por URIs
- ✅ Uso correto de métodos HTTP (GET)
- ✅ Uso correto de códigos de status HTTP (200, 404, 500, etc.)

## 📖 Especificações Técnicas

### Requisitos Funcionais
- [x] Leitura automática do arquivo CSV na inicialização
- [x] Inserção dos dados no banco H2
- [x] Endpoint para obter intervalos de prêmios dos produtores

### Requisitos Não Funcionais
- [x] API RESTful nível 2 de Richardson
- [x] Testes de integração completos
- [x] Banco de dados em memória (H2)
- [x] Sem necessidade de instalação externa
- [x] Documentação completa (README)

## 🏛️ Estrutura do Projeto

```
apiPior/
├── src/
│   ├── main/
│   │   ├── java/com/goldenraspberry/awards/
│   │   │   ├── adapter/inbound/rest/      # Controllers REST
│   │   │   ├── application/service/       # Use Cases
│   │   │   ├── domain/                    # Domain Layer
│   │   │   │   ├── model/                 # Entidades
│   │   │   │   └── port/                  # Interfaces
│   │   │   ├── infrastructure/            # Infraestrutura
│   │   │   │   ├── persistence/           # JPA
│   │   │   │   └── loader/                # CSV Loader
│   │   │   └── GoldenRaspberryAwardsApplication.java
│   │   └── resources/
│   │       ├── application.properties
│   │       └── movielist.csv
│   └── test/
│       ├── java/com/goldenraspberry/awards/
│       │   └── integration/               # Testes de Integração
│       └── resources/
│           ├── application-test.properties
│           └── movielist.csv
├── pom.xml
└── README.md
```

## 🤝 Contribuindo

Para adicionar mais filmes ao banco de dados, edite o arquivo `movielist.csv` seguindo o formato especificado.

## 📄 Licença

Este projeto foi desenvolvido como teste técnico.

---

**Desenvolvido com ☕ e Java 21**
