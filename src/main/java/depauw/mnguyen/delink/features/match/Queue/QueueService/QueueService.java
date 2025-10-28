package depauw.mnguyen.delink.features.match.Queue.QueueService;

import depauw.mnguyen.delink.features.match.dto.MatchingRequestMessage;

public interface QueueService {
    void sendMatchingRequest(MatchingRequestMessage message);
}
