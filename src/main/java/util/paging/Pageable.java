package util.paging;
/**
 * A request for one page of a list: which page and how big it is.
 * The values are validated when the object is created.
 */
public class Pageable {
    private int pageNumber;
    private int pageSize;


    /**
     * Creates a page request.
     *
     * @param pageNumber the number of the page, starting from 0
     * @param pageSize   the number of elements on a page
     * @throws IllegalArgumentException if {@code pageNumber < 0} or {@code pageSize <= 0}
     */
    public Pageable(int pageNumber, int pageSize){
        if (pageNumber < 0)
            throw new IllegalArgumentException("Page number can't be negative");
        if (pageSize <= 0)
            throw new IllegalArgumentException("Page size must be positive");
        this.pageNumber = pageNumber;
        this.pageSize = pageSize;
    }

    /**
     * Returns the number of the requested page.
     *
     * @return the page number, starting from 0
     */
    public int getPageNumber(){
        return pageNumber;
    }

    /**
     * Returns the number of elements on a page.
     *
     * @return the page size
     */
    public int getPageSize(){
        return pageSize;
    }
}
