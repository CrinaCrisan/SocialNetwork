package repository.factory;

/**
 * The kinds of persistence supported by the application. The value used
 * at runtime is read from {@code config.properties} (key {@code repository.type})
 */
public enum RepositoryType {
    /** Data is kept only in memory and it is lost when the application closes */
    MEMORY,
    /** Data is kept in text files */
    FILE,
    /** Data is kept in a database */
    DATABASE
}
