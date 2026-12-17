# Spring Boot + Apache Kafka: Producer e Consumer

Duas aplicações Spring Boot que trocam mensagens via Apache Kafka. O **producer** expõe uma API REST que publica mensagens em um tópico, e o **consumer** escuta esse tópico e processa as mensagens. O Kafka roda em Docker no modo **KRaft**, sem Zookeeper.

## Arquitetura

```mermaid
flowchart LR
    C[Cliente HTTP] -- POST /mensagens --> P[kafka-producer<br/>Spring Boot :8080]
    P -- KafkaTemplate --> T[(Tópico: mensagens<br/>3 partições)]
    T -- "@KafkaListener" --> K[kafka-consumer<br/>group: kafka-consumer-group]
```

## Tecnologias

- Java 21
- Spring Boot 4.1 (`spring-boot-starter-kafka`, `spring-boot-starter-webmvc`)
- Apache Kafka 4.3 (imagem oficial `apache/kafka`, modo KRaft)
- Docker Compose
- Maven (com Maven Wrapper)

## Estrutura

```
.
├── docker-compose.yml      # Broker Kafka (KRaft, broker + controller no mesmo nó)
├── kafka-producer/         # API REST que publica no tópico "mensagens"
│   ├── config/KafkaTopicConfig.java        # Cria o tópico (3 partições, RF 1)
│   ├── controller/MessageController.java   # POST /mensagens
│   └── service/KafkaProducerService.java   # Envio via KafkaTemplate
└── kafka-consumer/         # Listener do tópico "mensagens"
    └── service/KafkaConsumerService.java   # @KafkaListener
```

## Como executar

**Pré-requisitos:** Docker e Java 21.

1. Suba o Kafka:

   ```bash
   docker compose up -d
   ```

2. Em um terminal, inicie o consumer:

   ```bash
   cd kafka-consumer
   ./mvnw spring-boot:run        # Windows: mvnw.cmd spring-boot:run
   ```

3. Em outro terminal, inicie o producer:

   ```bash
   cd kafka-producer
   ./mvnw spring-boot:run        # Windows: mvnw.cmd spring-boot:run
   ```

4. Envie uma mensagem:

   ```bash
   curl -X POST http://localhost:8080/mensagens \
        -H "Content-Type: text/plain" \
        -d "Olá, Kafka!"
   ```

   No PowerShell:

   ```powershell
   Invoke-RestMethod -Method Post -Uri http://localhost:8080/mensagens -ContentType "text/plain" -Body "Olá, Kafka!"
   ```

5. O consumer imprime no log:

   ```
   Mensagem recebida do Kafka: Olá, Kafka!
   ```

## Inspecionando o Kafka pela CLI

Descrever o tópico (partições, líder, réplicas):

```bash
docker exec -it meu-kafka /opt/kafka/bin/kafka-topics.sh \
  --bootstrap-server localhost:9092 --describe --topic mensagens
```

Ler todas as mensagens do tópico desde o início:

```bash
docker exec -it meu-kafka /opt/kafka/bin/kafka-console-consumer.sh \
  --bootstrap-server localhost:9092 --topic mensagens --from-beginning
```

Ver o offset e o lag do consumer group:

```bash
docker exec -it meu-kafka /opt/kafka/bin/kafka-consumer-groups.sh \
  --bootstrap-server localhost:9092 --describe --group kafka-consumer-group
```

## Detalhes de configuração

| Item | Valor | Onde |
|---|---|---|
| Bootstrap server | `localhost:9092` | `application.yaml` dos dois serviços |
| Tópico | `mensagens`, 3 partições, replication factor 1 | `KafkaTopicConfig` |
| Serialização | `String` para chave e valor | `application.yaml` |
| Consumer group | `kafka-consumer-group` | `KafkaConsumerService` |
| `auto-offset-reset` | `earliest`: um grupo novo lê o tópico desde o início | `application.yaml` do consumer |

As mensagens são enviadas sem chave, então o Kafka as distribui entre as 3 partições. A ordem é garantida apenas dentro de cada partição, não no tópico inteiro.

## Parando o ambiente

```bash
docker compose down
```
