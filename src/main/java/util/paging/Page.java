package util.paging;

/**
 * One page of results: the elements of the requested page and the total
 * number of elements that exist (on all pages).
 *
 * @param <E> the type of the elements
 */
public class Page<E> {
    private Iterable<E> elementsOnPage;
    private int totalNumberOfElements;

    /**
     * Creates a page.
     *
     * @param elementsOnPage        the elements of this page, empty if the page is after the last one
     * @param totalNumberOfElements the total number of elements, on all pages
     */
    public Page(Iterable<E> elementsOnPage, int totalNumberOfElements){
        this.elementsOnPage = elementsOnPage;
        this.totalNumberOfElements = totalNumberOfElements;
    }

    /**
     * Returns the elements of this page.
     *
     * @return the elements on the page
     */
    public Iterable<E> getElementsOnPage() {
        return elementsOnPage;
    }

    /**
     * Returns the total number of elements, on all pages.
     *
     * @return the total number of elements
     */
    public int getTotalNumberOfElements() {
        return totalNumberOfElements;
    }
}
