package depauw.mnguyen.delink.features.match.Queue.QueueListener;


import depauw.mnguyen.delink.features.match.dto.MatchingResultMessage;

public interface QueueListener {

    /**
     * Handle incoming matching results from matching service
     * This is where we persist matches to the database
     */
    void handleMatchingResults(MatchingResultMessage message);
}