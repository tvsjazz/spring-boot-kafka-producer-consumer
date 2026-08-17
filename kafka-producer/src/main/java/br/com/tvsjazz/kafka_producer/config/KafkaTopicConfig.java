package br.com.tvsjazz.kafka_producer.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class KafkaTopicConfig {

    @Bean
    public NewTopic mensagensTopic() {
        return new NewTopic(
                "mensagens",
                3,
                (short) 1
        );
    }
}
