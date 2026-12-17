package br.com.tvsjazz.kafka_consumer.service;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class KafkaConsumerService {

    @KafkaListener(
            topics = "mensagens",
            groupId = "kafka-consumer-group"
    )
    public void consumir(String mensagem) {

        System.out.println(
                "Mensagem recebida do Kafka: " + mensagem
        );
    }

}
