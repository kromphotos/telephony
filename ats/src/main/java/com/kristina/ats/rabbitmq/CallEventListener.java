package com.kristina.ats.rabbitmq;

import java.io.IOException;

import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kristina.ats.model.CallEvent;
import com.kristina.ats.service.HistoryService;

@Component
public class CallEventListener {
    private final ObjectMapper objectMapper;//Это объект библиотеки Jackson
    private final HistoryService historyService;

    public CallEventListener(ObjectMapper objectMapper,
                             HistoryService historyService) {
        this.objectMapper = objectMapper;
        this.historyService = historyService;
    }

    //отвечает за следующий участок — от очереди до Java-метода:
    //Сообщение из ats.events передать в receive(...)
    @RabbitListener(queues = RabbitMQConfig.QUEUE_NAME)
    public void receive(Message message) {
        CallEvent event;

        try {
            //читает JSON и создаёт CallEvent через конструктор @JsonCreator
            event = objectMapper.readValue(message.getBody(), CallEvent.class);
        } catch (IOException e) {
            throw new AmqpRejectAndDontRequeueException(
                    "Cannot read call event from RabbitMQ", e);
        }

        if (event == null || event.getType() == null
                || event.getPhoneNumber() == null || event.getTime() == null) {
            throw new AmqpRejectAndDontRequeueException(
                    "Call event is missing required data");
        }

        historyService.addEvent(event);
    }
}