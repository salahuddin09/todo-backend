package com.todo.backend.todobackend.worker;

/*
import com.amazonaws.services.sqs.AmazonSQS;
import com.amazonaws.services.sqs.model.Message;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class TaskWorker {

    @Autowired
    private AmazonSQS sqsClient;

    @Scheduled(fixedDelay = 5000)
    public void pollTasks() {
        String queueUrl = "http://elasticmq:9324/queue/tasks";

        List<Message> messages = sqsClient.receiveMessage(queueUrl).getMessages();
        for (Message message : messages) {
            System.out.println("Processing task: " + message.getBody());
            sqsClient.deleteMessage(queueUrl, message.getReceiptHandle());
        }
    }
}
*/
