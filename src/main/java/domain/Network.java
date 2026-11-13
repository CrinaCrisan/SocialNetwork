package domain;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * The social network, seen as a graph: the nodes are the users and the
 * edges are the friendships between them. It computes information about
 * communities (connected components of the graph).
 * <p>
 * The network is a snapshot: it is built from the users and friendships
 * given at construction and does not change afterwards.
 */
public class Network {
    private final Map<Long, List<Long>> adjacency;

    /**
     * Builds the network graph.
     *
     * @param users       all users of the network
     * @param friendships all friendships between them
     */
    public Network(List<User> users, List<Friendship> friendships) {
        List<Long> ids = users.stream().map(User::getId).collect(Collectors.toList());

        Set<Long> known = new HashSet<>(ids);

        // every friendship gives two directed edges: id1 -> id2 and id2 -> id1
        Map<Long, List<Long>> neighbours = friendships.stream().
                filter(f->known.contains(f.getIdUser1()) && known.contains(f.getIdUser2()))
                .flatMap( f-> Stream.of(Map.entry(f.getIdUser1(), f.getIdUser2()),
                        Map.entry(f.getIdUser2(), f.getIdUser1())))
                .collect(Collectors.groupingBy(Map.Entry::getKey, Collectors.mapping(Map.Entry::getValue,  Collectors.toList())));

        // users keep their order, users without friends get an empty list
        this.adjacency = ids.stream()
                .collect(Collectors.toMap(Function.identity(),
                        id -> neighbours.getOrDefault(id, List.of()),
                        (first, second) -> first,
                        LinkedHashMap::new));
    }

    /**
     * Computes the communities of the network, i.e. its connected components.
     * A user without friends forms a community by himself.
     *
     * @return a list of communities, each one a list of user ids
     */
    public List<List<Long>> communities() {
        return adjacency.keySet().stream().collect(ArrayList::new, this::addIfNew, List::addAll);
    }



    /**
     * Accumulator used by {@link #communities()}: if the user is not yet in
     * one of the found communities, his whole community is added.
     *
     * @param communities the communities found so far (updated)
     * @param id          the user to check
     */
    private void addIfNew(List<List<Long>> communities, Long id) {
        if(communities.stream().noneMatch(community -> community.contains(id))){
            communities.add(component(id));
        }
    }



    /**
     * Collects the connected component of a user, in depth-first order.
     *
     * @param start the user where the search starts
     * @return the ids of all the users reachable from {@code start}
     */
    private List<Long> component(Long start) {
        Set<Long> visited = new LinkedHashSet<>();
        dfs(start, visited);
        return new ArrayList<>(visited);
    }



    /**
     * Returns the number of communities of the network.
     *
     * @return the number of connected components
     */
    public int numberOfCommunities() {
        return communities().size();
    }

    /**
     * Finds the most sociable community, i.e. the connected component that
     * contains the longest path (a path without repeated users).
     *
     * @return the ids of the users of that community, or an empty list
     *         if the network has no users
     */
    public List<Long> mostSociableCommunity() {
        return communities().stream()
                .map(community -> Map.entry(longestRoadIn(community), community))
                .max(Map.Entry.comparingByKey())
                .map(Map.Entry::getValue)
                .orElseGet(ArrayList::new);
    }


    /**
     * Depth-first search. The neighbours are processed with a stream: the
     * filter is evaluated lazily, element by element, so a user reached
     * through a previous neighbour is already visited when his turn comes.
     *
     * @param id      the current user
     * @param visited the users visited so far, in visiting order (updated)
     */
    private void dfs(Long id, Set<Long> visited) {
        visited.add(id);
        adjacency.get(id).stream()
                        .filter(friend -> !visited.contains(friend))
                        .forEach(friend -> dfs(friend, visited));
    }



    /**
     * Length of the longest path that starts in any user of a community.
     *
     * @param community the ids of the users of the community
     * @return the number of edges of the longest path
     */
    private int longestRoadIn(List<Long> community) {
        return community.stream()
                .mapToInt(start -> longestRoad(start, Set.of()))
                .max()
                .orElse(0);
    }



    /**
     * Computes, using backtracking, the length of the longest simple path
     * (without repeated users) that starts in the given user.
     *
     * @param id   the current user
     * @param road the users already on the path, before {@code id}.
     * @return the number of edges of the longest path
     */
    private int longestRoad(Long id, Set<Long> road) {
        Set<Long> extended = new HashSet<>(road);
        extended.add(id);
        return  adjacency.get(id).stream()
                .filter(friend -> !extended.contains(friend))
                .mapToInt(friend -> 1 + longestRoad(friend, extended))
                .max()
                .orElse(0);
    }
}