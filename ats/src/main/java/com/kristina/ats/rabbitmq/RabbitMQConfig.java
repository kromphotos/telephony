package com.kristina.ats.rabbitmq;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String QUEUE_NAME = "ats.events";
    private static final String EXCHANGE_NAME = "telephony.events";
    private static final String ROUTING_KEY = "call.event";

    @Bean
    public DirectExchange telephonyExchange() {
        return new DirectExchange(EXCHANGE_NAME, true, false);
    }

    @Bean
    public Queue atsEventsQueue() {
        return new Queue(QUEUE_NAME, true);
    }

    //отвечает за путь от обменника до очереди:
    //Сообщение с ключом call.event положить в ats.events
    @Bean
    public Binding atsEventsBinding(Queue atsEventsQueue,
                                   DirectExchange telephonyExchange) {
        return BindingBuilder.bind(atsEventsQueue) //взять очередь ats.events
                .to(telephonyExchange) //привязать её к telephony.events
                .with(ROUTING_KEY); //принимать сообщения с ключом call.event
    }
}