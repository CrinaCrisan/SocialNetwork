package dto.report;

import domain.User;
/**
 * One line of the top report: a user and his number of friends.
 *
 * @param user        the user
 * @param friendCount the number of friends of the user
 */
public record UserStat(User user, long friendCount) {}
