package dto.report;

import java.util.List;

/**
 * The statistics report of a user.
 *
 * @param byStatus           the number of requests for each status (all statuses are present)
 * @param friendshipsByMonth the new friendships per month, in chronological order;
 *                           months without friendships are not included
 */
public record StatsReport(List<StatusCount> byStatus, List<MonthCount> friendshipsByMonth) {
    /**
     * Checks if there is nothing to show.
     *
     * @return {@code true} if the user has no requests and no friendships
     */
    public boolean isEmpty(){
        return friendshipsByMonth.isEmpty() && byStatus.stream().allMatch(s->s.count() == 0);
    }
}
