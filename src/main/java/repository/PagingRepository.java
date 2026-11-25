package repository;

import domain.Entity;
import util.paging.Page;
import util.paging.Pageable;

/**
 * Repository that can return its entities page by page.
 *
 * @param <ID> the type of the entity id
 * @param <E>  the type of the stored entity
 */
public interface PagingRepository<ID, E extends Entity<ID>> extends Repository<ID, E>{
    /**
     * Returns one page of entities, ordered by id.
     *
     * @param pageable the requested page (number starts from 0) and its size
     * @return the entities on that page and the total number of entities;
     *         the list is empty if the page is after the last one
     * @throws IllegalArgumentException if {@code pageable} is null
     * @throws RepositoryException      if the data can't be read
     */
    Page<E> findAllOnPage(Pageable pageable);
}
