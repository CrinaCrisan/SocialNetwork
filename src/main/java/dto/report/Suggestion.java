package dto.report;

import domain.User;

/**
 * One line of the suggestions report: a user that the current user may know.
 *
 * @param user          the suggested user
 * @param commonFriends the number of friends shared with the current user
 */
public record Suggestion(User user, long commonFriends) {}
