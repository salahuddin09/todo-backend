package com.todo.backend.workerservice.worker;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.auth.credentials.AnonymousCredentialsProvider;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.*;
import software.amazon.awssdk.regions.Region;

import java.net.URI;
import java.util.List;

@Component
public class TodoQueueProcessor {

   /* private final SqsClient sqsClient = SqsClient.builder()
            .endpointOverride(java.net.URI.create("http://elasticmq:9324"))
            .region(Region.US_EAST_1)
            .credentialsProvider(AnonymousCredentialsProvider.create())  // anonymous credential
            .build();*/
   SqsClient sqsClient = SqsClient.builder()
           .endpointOverride(URI.create(System.getenv("ELASTICMQ_URL")))
           .region(Region.of(System.getenv("AWS_REGION")))
           .credentialsProvider(StaticCredentialsProvider.create(
                   AwsBasicCredentials.create(System.getenv("AWS_ACCESS_KEY_ID"), System.getenv("AWS_SECRET_ACCESS_KEY"))
           ))
           .build();

   // private static final String QUEUE_URL = "http://elasticmq:9324/000000000000/todo-queue";
  // private static final String QUEUE_URL = "http://elasticmq:9324/queue/todo-queue";
   private static final String QUEUE_URL = "http://elasticmq:9324/000000000000/todo-queue";

    @Scheduled(fixedDelay = 5000)
    public void pollQueue() {
        try {
            ReceiveMessageRequest receiveRequest = ReceiveMessageRequest.builder()
                    .queueUrl(QUEUE_URL)
                    .maxNumberOfMessages(5)
                    .waitTimeSeconds(2)
                    .visibilityTimeout(30)
                    .build();

            List<Message> messages = sqsClient.receiveMessage(receiveRequest).messages();

            for (Message message : messages) {
                System.out.println("Worker received: " + message.body());
                System.out.println("Attributes: " + message.messageAttributes());

                // Simulate processing
                processMessage(message);

                // Delete after processing
                sqsClient.deleteMessage(DeleteMessageRequest.builder()
                        .queueUrl(QUEUE_URL)
                        .receiptHandle(message.receiptHandle())
                        .build());

                System.out.println("Message processed and deleted");
            }

        } catch (Exception e) {
            System.err.println("Worker error: " + e.getMessage());
        }
    }

    private void processMessage(Message message) {
        String body = message.body();

        if (body.contains("TODO_CREATED")) {
            System.out.println("Worker: New todo created. Triggering analytics...");
        } else if (body.contains("TODO_UPDATED")) {
            System.out.println("Worker: Todo updated. Syncing to search index...");
        } else if (body.contains("TODO_DELETED")) {
            System.out.println("Worker: Todo deleted. Cleaning up attachments...");
        }

        // In future: send email, update Elasticsearch, call webhook, etc.
    }
}
