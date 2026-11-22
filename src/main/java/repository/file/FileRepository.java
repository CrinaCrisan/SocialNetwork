package repository.file;
import domain.Entity;
import domain.validators.ValidationException;
import domain.validators.Validator;
import repository.InMemoryRepository;
import repository.RepositoryException;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * Repository that keeps its entities in memory (it extends
 * {@link InMemoryRepository}) and also stores them in a text file, one
 * entity per line. The file is rewritten after every successful save,
 * delete or update.
 * <p>
 * Composition instead of inheritance: the conversion between a line and an
 * entity is received through the constructor as two functions, so one class
 * works for every entity type (no subclass per entity is needed).
 *
 * @param <ID> the type of the entity id
 * @param <E>  the type of the stored entity
 */
public class FileRepository<ID, E extends Entity<ID>> extends InMemoryRepository<ID,E>{
    private final Path path;
    private final Function<String, E> lineToEntity;
    private final Function<E, String> entityToLine;
    private final List<String> loadErrors = new ArrayList<>();


    /**
     * Creates the repository. The file is NOT read here, call {@link #load()}
     * after construction.
     *
     * @param validator    the validator used for saved and updated entities
     * @param fileName     the relative path of the text file
     * @param lineToEntity converts a line of the file into an entity. It may throw
     *                     {@link RepositoryException} (wrong number of fields),
     *                     {@link NumberFormatException} (a numeric field is not a number)
     *                     or {@link DateTimeParseException} (a date has a wrong format)
     * @param entityToLine converts an entity into the line that represents it
     */
    public FileRepository(Validator<E> validator, String fileName,
                          Function<String, E> lineToEntity, Function<E, String> entityToLine) {
        super(validator);
        this.path = Paths.get(fileName);
        this.lineToEntity = lineToEntity;
        this.entityToLine = entityToLine;
    }



    /**
     * Loads the entities from the file. If the file doesn't exist, the
     * repository stays empty and the file is created at the first save.
     * Corrupt or invalid lines are skipped and reported in {@link #getLoadErrors()}.
     *
     * @throws RepositoryException if the file exists but can't be read
     */
    public void load(){
        loadErrors.clear();
        if(!Files.exists(path)){
            return;
        }

        List<String> lines = readLines();
        // saving is a side effect, so it is done in forEach (terminal), not in map
        IntStream.range(0, lines.size())
                .filter(i -> !lines.get(i).isBlank())
                .forEach(i -> loadLine(lines.get(i), i + 1).ifPresent(loadErrors::add));
    }


    /**
     * Reads all the lines of the file. {@link Files#lines(Path, java.nio.charset.Charset)}
     * keeps the file open until the stream is closed, so it is used in a
     * try-with-resources.
     *
     * @return the lines of the file, in order
     * @throws RepositoryException if the file can't be read
     */
    private List<String> readLines() {
        try(Stream<String> lines = Files.lines(path, StandardCharsets.UTF_8)){
            return lines.collect(Collectors.toList());
        }catch (IOException | UncheckedIOException e){
            throw new RepositoryException("Can't read file "+path, e);
        }
    }


    /**
     * Returns the problems found by the last {@link #load()}, one message
     * per skipped line (with the line number and the reason).
     *
     * @return an unmodifiable list of messages, empty if all lines were valid
     */
    public List<String> getLoadErrors(){
        return List.copyOf(loadErrors);
    }


    /**
     * Converts a line into an entity and stores it in memory only (it uses
     * {@code super.save}, so the file is not rewritten).
     *
     * @param line       the line to load
     * @param lineNumber the number of the line in the file, starting from 1
     * @return the message that describes the problem, or an empty {@code Optional}
     *         if the line was loaded
     */
    private Optional<String> loadLine(String line, int lineNumber){
        try{
            E entity = lineToEntity.apply(line);
            return super.save(entity).isPresent()
                    ? Optional.of("Line " + lineNumber + ": duplicate entity, ignored")
                    : Optional.empty();
        }catch(ValidationException | RepositoryException | IllegalArgumentException
               | DateTimeParseException e) {
            return Optional.of("Line " + lineNumber + ": " + e.getMessage() + ", ignored");
        }
    }


    /**
     * {@inheritDoc}
     * The file is rewritten if the entity was saved.
     *
     * @throws RepositoryException if the file can't be written
     */
    @Override
    public Optional<E> save(E entity) {
        Optional<E> result = super.save(entity);
        if(result.isEmpty()){
            writeToFile();
        }
        return result;
    }


    /**
     * Rewrites the whole file with the current entities, one per line.
     *
     * @throws RepositoryException if the file can't be written
     */
    private void writeToFile() {
        try{
            Path parent = path.getParent();
            if(parent != null){
                Files.createDirectories(parent);
            }

            List<String> lines = findAll().stream()
                    .map(entityToLine)
                    .collect(Collectors.toList());
            Files.write(path, lines, StandardCharsets.UTF_8);
        }catch (IOException e) {
            throw new RepositoryException("Can't write file " + path, e);
        }
    }


    /**
     * {@inheritDoc}
     * The file is rewritten if an entity was removed.
     *
     * @throws RepositoryException if the file can't be written
     */
    @Override
    public Optional<E> delete(ID id) {
        Optional<E> result = super.delete(id);
        if(result.isPresent()){
            writeToFile();
        }
        return result;
    }

    /**
     * {@inheritDoc}
     * The file is rewritten if the entity was updated.
     *
     * @throws RepositoryException if the file can't be written
     */
    @Override
    public Optional<E> update(E entity) {
        Optional<E> result = super.update(entity);
        if(result.isEmpty()){
            writeToFile();
        }
        return result;
    }
}
