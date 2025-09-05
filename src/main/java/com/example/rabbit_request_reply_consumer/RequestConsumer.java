package com.example.rabbit_request_reply_consumer;

import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class RequestConsumer {

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @RabbitListener(queues = RabbitConfig.REQUEST_QUEUE)
    public void handleMessage(Message request) {
        String body = new String(request.getBody());
        String correlationId = request.getMessageProperties().getCorrelationId();
        String replyTo = request.getMessageProperties().getReplyTo();

        System.out.println("Consumer received: " + body);

        String result = "Processed: " + body.toUpperCase();

        // Build reply message with same correlationId
        MessageProperties replyProps = new MessageProperties();
        replyProps.setCorrelationId(correlationId);
        Message reply = new Message(result.getBytes(), replyProps);

        rabbitTemplate.send(replyTo, reply);
    }
}

