package depauw.mnguyen.delink.features.match.Queue.QueueListener;

import depauw.mnguyen.delink.config.RabbitMQConfig;
import depauw.mnguyen.delink.features.match.MatchService;
import depauw.mnguyen.delink.features.match.dto.MatchingResultMessage;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * RabbitMQ listener implementation for dev environment
 * Main service only receives matching results
 */
@Component
@Profile("dev")
@RequiredArgsConstructor
@Slf4j
public class RabbitMQListener implements QueueListener {
    private final MatchService matchingProcessService;

    @Override
    @RabbitListener(queues = RabbitMQConfig.MATCHING_RESPONSE_QUEUE)
    public void handleMatchingResults(MatchingResultMessage message) {
        log.info("Received matching results. BatchId: {}, Matches: {}",
                message.getBatchId(), message.getMatches().size());

        try {
            matchingProcessService.persistMatches(message);
            log.info("Successfully processed BatchId: {}", message.getBatchId());
        } catch (Exception e) {
            log.error("Error processing BatchId: {}", message.getBatchId(), e);
            throw e;
        }
    }
}