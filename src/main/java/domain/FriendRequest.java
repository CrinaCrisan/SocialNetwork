package domain;

import java.time.LocalDateTime;

public class Request extends Entity<Long>{
    private final Long from;
    private final Long to;
    private RequestStatus status;
    private final LocalDateTime date;

    
    public Request(Long from, Long to, RequestStatus status, LocalDateTime date) {
        this.from = from;
        this.to = to;
        this.status = status;
        this.date = date;
    }
}
