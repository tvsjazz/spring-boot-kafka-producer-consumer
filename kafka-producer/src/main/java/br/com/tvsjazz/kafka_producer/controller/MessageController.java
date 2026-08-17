package br.com.tvsjazz.kafka_producer.controller;

import br.com.tvsjazz.kafka_producer.service.KafkaProducerService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/mensagens")
public class MessageController {

    private final KafkaProducerService kafkaProducerService;

    public MessageController(KafkaProducerService kafkaProducerService) {
        this.kafkaProducerService = kafkaProducerService;
    }

    @PostMapping
    public ResponseEntity<String> enviar(@RequestBody String mensagem) {
        kafkaProducerService.enviar(mensagem);

        return ResponseEntity.ok(
                "Mensagem enviada para o Kafka"
        );
    }

}
