package depauw.mnguyen.delink.features.match.Queue.QueueService;

import depauw.mnguyen.delink.config.RabbitMQConfig;
import depauw.mnguyen.delink.features.match.dto.MatchingRequestMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

/**
 * RabbitMQ implementation of QueueService for dev environment
 * Main service only sends matching requests
 */
@Service
@Profile("dev")
@RequiredArgsConstructor
@Slf4j
public class RabbitMQService implements QueueService {

    private final RabbitTemplate rabbitTemplate;

    @Override
    public void sendMatchingRequest(MatchingRequestMessage message) {
        log.info("Sending matching request to queue. BatchId: {}, Requests: {}, Alumni: {}",
                message.getBatchId(),
                message.getPendingRequests().size(),
                message.getAvailableAlumni().size());

        try {
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.MATCHING_EXCHANGE,
                    RabbitMQConfig.REQUEST_ROUTING_KEY,
                    message
            );
            log.info("Successfully sent matching request to queue. BatchId: {}", message.getBatchId());
        } catch (Exception e) {
            log.error("Failed to send matching request to queue. BatchId: {}", message.getBatchId(), e);
            throw new RuntimeException("Failed to send matching request to queue", e);
        }
    }
}
