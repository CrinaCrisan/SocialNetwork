package dto.report;

import java.time.YearMonth;

/**
 * The number of friendships created in a given month.
 *
 * @param month the month
 * @param count how many friendships were created in that month
 */
public record MonthCount(YearMonth month, long count) {}
