package service;


import domain.*;
import dto.report.*;
import repository.FriendRequestReportRepository;
import repository.FriendshipReportRepository;
import repository.Repository;
import repository.UserLookupRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Month;
import java.time.YearMonth;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Reports on the social network, computed with streams.
 */
public class ReportService {
    private final FriendshipReportRepository friendshipReports;
    private final FriendRequestReportRepository requestReports;
    private final UserLookupRepository userLookup;

    /**
     * Creates the service.
     *
     * @param users       the repository of users
     * @param friendships the repository of friendships
     * @param requests    the repository of friend requests
     * @throws ServiceException if a repository doesn't support reports (not a database one)
     */
    public ReportService(Repository<Long, User> users,
                         Repository<Pair, Friendship> friendships,
                         Repository<Long, FriendRequest> requests) {
        if (!(users instanceof UserLookupRepository lookup))
            throw new ServiceException("Reports are available only for the database");
        if (!(friendships instanceof FriendshipReportRepository fr))
            throw new ServiceException("Reports are available only for the database");
        if (!(requests instanceof FriendRequestReportRepository rr))
            throw new ServiceException("Reports are available only for the database");
        this.userLookup = lookup;
        this.friendshipReports = fr;
        this.requestReports = rr;
    }


    /**
     * R1: the history of a user between two dates (both included): the
     * friendships created and the requests sent or received, in chronological order.
     *
     * @param userId the id of the current user
     * @param from   the first day of the period
     * @param to     the last day of the period
     * @return the events sorted by date, empty if there was no activity
     * @throws ServiceException if a date is missing or {@code from} is after {@code to}
     */
    public List<HistoryEntry> history(Long userId, LocalDate from, LocalDate to){
        if (from == null || to == null)
            throw new ServiceException("Choose both dates");
        if (from.isAfter(to))
            throw new ServiceException("The start date must not be after the end date");

        LocalDateTime start = from.atStartOfDay();
        LocalDateTime end = to.plusDays(1).atStartOfDay();

        List<Friendship> friendships = friendshipReports.findByUserAndPeriod(userId, start, end);
        List<FriendRequest> requests = requestReports.findByUserAndPeriod(userId, start, end);

        Set<Long> otherIds = Stream.concat(
                        friendships.stream().map(f -> otherOf(f.getIdUser1(), f.getIdUser2(), userId)),
                        requests.stream().map(r -> otherOf(r.getFrom(), r.getTo(), userId)))
                .collect(Collectors.toSet());
        Map<Long, User> usersById = userLookup.findByIds(otherIds).stream()
                .collect(Collectors.toMap(User::getId, Function.identity()));

        return Stream.concat(
                friendships.stream().map(f -> new HistoryEntry(f.getDate(), HistoryType.FRIENDSHIP,
                        usersById.get(otherOf(f.getIdUser1(), f.getIdUser2(), userId)), null)),
                requests.stream().map(r -> new HistoryEntry(r.getDate(),
                        r.getFrom().equals(userId) ? HistoryType.REQUEST_SENT : HistoryType.REQUEST_RECEIVED,
                        usersById.get(otherOf(r.getFrom(), r.getTo(), userId)), r.getStatus())))
                .sorted(Comparator.comparing(HistoryEntry::date)
                        .thenComparing(HistoryEntry::type))
                .toList();
    }

    /**
     * Returns the id of the other user from a pair of two users.
     *
     * @param a      the id of a user
     * @param b      the id of the other user
     * @param userId the id of the current user, one of {@code a} and {@code b}
     * @return the id that is not {@code userId}
     */
    private static Long otherOf(Long a, Long b, Long userId){
        return a.equals(userId) ? b : a;
    }


    /**
     * R2: the N users with the most friends. Users with the same number of
     * friends are sorted by last name, then by first name. Users without
     * friends are not included.
     *
     * @param n how many users to return
     * @return at most {@code n} users, best first; empty if there are no friendships
     * @throws ServiceException if {@code n} is not positive
     */
    public List<UserStat> topByFriends(int n){
        if(n <= 0)
            throw new ServiceException("N must be positive");

        Map<Long, Long> counts = friendshipReports.findAllPairs().stream()
                .flatMap(p->Stream.of(p.getId1(), p.getId2()))
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));

        if(counts.isEmpty())
            return List.of();

        long cutoff = counts.values().stream()
                .sorted(Comparator.reverseOrder())
                .limit(n)
                .reduce((first, second)->second)  //keeps the last one = N-th
                .orElse(0L);

        Set<Long> candidates = counts.entrySet().stream()
                .filter(e->e.getValue() >= cutoff)
                .map(Map.Entry::getKey)
                .collect(Collectors.toSet());

        return userLookup.findByIds(candidates).stream()
                .map( u -> new UserStat(u, counts.get(u.getId())))
                .sorted(Comparator.comparing(UserStat::friendCount).reversed()
                        .thenComparing(s->s.user().getLastName())
                        .thenComparing(s->s.user().getFirstName())
                        .thenComparing(s->s.user().getId()))
                .limit(n)
                .toList();

    }


    /**
     * R3: friendship suggestions for a user. The suggested users are the friends
     * of his friends who are not already his friends. They are sorted by the
     * number of common friends (descending), then by last name and first name.
     *
     * @param userId the id of the current user
     * @return the suggestions, best first; empty if the user has no friends
     *         or his friends have no other friends
     * @throws ServiceException if {@code userId} is null
     */
    public List<Suggestion> suggestions(Long userId){
        if(userId == null)
            throw new ServiceException("Choose a user");

        Set<Long> friends = friendshipReports.findPairsInvolving(Set.of(userId)).stream()
                .map(p-> otherOf(p.getId1(), p.getId2(), userId))
                .collect(Collectors.toSet());

        if(friends.isEmpty())
            return List.of();

        Map<Long, Long> commomCounts = friendshipReports.findPairsInvolving(friends).stream()
                .flatMap(p-> Stream.of(Map.entry(p.getId1(), p.getId2()),
                                            Map.entry(p.getId2(), p.getId1())))
                .filter(e -> friends.contains(e.getKey()))
                .filter(e-> !friends.contains(e.getValue()))
                .filter(e -> !e.getValue().equals(userId))
                .map(Map.Entry::getValue)
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));

        return userLookup.findByIds(commomCounts.keySet()).stream()
                .map(u -> new Suggestion(u, commomCounts.get(u.getId())))
                .sorted(Comparator.comparing(Suggestion::commonFriends).reversed()
                        .thenComparing(s->s.user().getLastName())
                        .thenComparing(s->s.user().getFirstName())
                        .thenComparing(s->s.user().getId()))
                .toList();
    }



    /**
     * R4: statistics of a user: the number of requests (sent or received) for
     * each status and the number of new friendships for each month.
     *
     * @param userId the id of the current user
     * @return the report; all three statuses are always present, with 0 if needed
     * @throws ServiceException if {@code userId} is null
     */
    public StatsReport statistics(Long userId){
        if(userId == null)
            throw new ServiceException("Choose a user");

        Map<RequestStatus, Long> countsByStatus = requestReports.findStatusesByUser(userId).stream()
                .collect(Collectors.groupingBy(Function.identity(),Collectors.counting()));

        List<StatusCount> byStatus = Arrays.stream(RequestStatus.values())
                .map(s->new StatusCount(s, countsByStatus.getOrDefault(s, 0L)))
                .toList();

        List<MonthCount> byMonth = friendshipReports.findDatesByUser(userId).stream()
                .collect(Collectors.groupingBy(YearMonth::from, Collectors.counting()))
                .entrySet().stream()
                .map(e->new MonthCount(e.getKey(), e.getValue()))
                .sorted(Comparator.comparing(MonthCount::month))
                .toList();

        return new StatsReport(byStatus, byMonth);

    }

}
