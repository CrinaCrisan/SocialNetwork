package service;

import domain.FriendRequest;
import domain.RequestStatus;
import domain.User;
import repository.FriendRequestPagingRepository;
import repository.Repository;
import util.observer.Observable;
import util.paging.Page;
import util.paging.Pageable;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * Application logic for friend requests: sending a request, answering it
 * and listing the requests received by a user.
 */
public class FriendRequestService extends Observable {
    private final Repository<Long, FriendRequest> requests;
    private final Repository<Long, User> users;
    private final NetworkService networkService;

    /**
     * Creates the service.
     *
     * @param friendRequests the repository of friend requests
     * @param users          the repository of users
     * @param networkService the service used to check and create friendships
     */
    public FriendRequestService(Repository<Long, FriendRequest> friendRequests, Repository<Long, User> users, NetworkService networkService) {
        this.requests = friendRequests;
        this.users = users;
        this.networkService = networkService;
    }

    /**
     * Sends a friend request. The status is {@code PENDING} and the date is the current time.
     *
     * @param fromId the id of the sender
     * @param toId   the id of the receiver
     * @return the saved request, with its id set
     * @throws ServiceException                      if a user doesn't exist, they are already
     *                                               friends or a pending request exists between them
     * @throws domain.validators.ValidationException if the request is invalid (e.g. sent to himself)
     */
    public FriendRequest sendRequest(Long fromId, Long toId){
        if (fromId != null && fromId.equals(toId)) {
            throw new ServiceException("You can't send a request to yourself");
        }
        verifyUser(fromId);
        verifyUser(toId);
        if(networkService.areFriends(fromId, toId)){
            throw new ServiceException("They are already friends");
        }
        if(existsPending(fromId, toId)){
            throw new ServiceException("There is already a request pending between them");
        }
        FriendRequest request = new FriendRequest(fromId, toId, RequestStatus.PENDING, LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS));
        requests.save(request);
        notifyObservers();
        return request;
    }


    /**
     * Approves a request and creates the friendship.
     *
     * @param requestId the id of the request
     * @param userId    the id of the user who answers (must be the receiver)
     * @return the updated request
     * @throws ServiceException if the request doesn't exist, the user is not the
     *                          receiver or the request was already answered
     */
    public FriendRequest approve(Long requestId, Long userId){
        FriendRequest request = verifyAnswer(requestId, userId);
        networkService.addFriendship(request.getFrom(), request.getTo());
        return changeStatus(request, RequestStatus.APPROVED);
    }


    /**
     * Rejects a request.
     *
     * @param requestId the id of the request
     * @param userId    the id of the user who answers (must be the receiver)
     * @return the updated request
     * @throws ServiceException if the request doesn't exist, the user is not the
     *                          receiver or the request was already answered
     */
    public FriendRequest reject(Long requestId, Long userId){
        FriendRequest request = verifyAnswer(requestId, userId);
        return changeStatus(request, RequestStatus.REJECTED);
    }


    /**
     * Returns one page of the requests received by a user, newest first.
     *
     * @param userId     the id of the receiver
     * @param pageNumber the number of the page, starting from 0
     * @param pageSize   the number of requests on a page
     * @return the requests on the page and the total number of received requests
     * @throws IllegalArgumentException if {@code pageNumber < 0} or {@code pageSize <= 0}
     * @throws ServiceException         if the user doesn't exist or pagination is not supported
     */
    public Page<FriendRequest> getReceivedOnPage(Long userId, int pageNumber, int pageSize){
        Pageable pageable = new Pageable(pageNumber, pageSize);
        if(!(requests instanceof FriendRequestPagingRepository pagingRequests)){
            throw new ServiceException("Pagination is available only for database");
        }
        verifyUser(userId);
        return pagingRequests.findReceivedOnPage(userId, pageable);
    }


    /**
     * Checks that a request can be answered by a user.
     *
     * @param requestId the id of the request
     * @param userId    the id of the user who answers
     * @return the request
     * @throws ServiceException if the request doesn't exist, the user is not the
     *                          receiver or the request is not pending
     */
    private FriendRequest verifyAnswer(Long requestId, Long userId){
        FriendRequest request = requests.findOne(requestId)
                .orElseThrow(() -> new ServiceException("Request doesn't exist"));
        if(!request.getTo().equals(userId)){
            throw new ServiceException("Only the receiver can answer");
        }
        if(request.getStatus() != RequestStatus.PENDING){
            throw new ServiceException("The request was already answered");
        }
        return request;
    }


    /**
     * Saves the new status of a request.
     *
     * @param request the request to change
     * @param status  the new status
     * @return the updated request
     * @throws ServiceException if the request doesn't exist anymore
     */
    private FriendRequest changeStatus(FriendRequest request, RequestStatus status){
        request.setStatus(status);
        if(requests.update(request).isPresent()){
            throw new ServiceException("Request doesn't exist");
        }
        notifyObservers();
        return request;
    }

    /**
     * Checks if there is a pending request between two users, in any direction.
     *
     * @param id1 the id of a user
     * @param id2 the id of the other user
     * @return {@code true} if a pending request exists
     */
    private boolean existsPending(Long id1, Long id2){
        return requests.findAll().stream()
                .filter(r->r.getStatus() == RequestStatus.PENDING)
                .anyMatch(r->(r.getFrom().equals(id1) && r.getTo().equals(id2))
                        || (r.getFrom().equals(id2) && r.getTo().equals(id1)));
    }



    /**
     * Checks that a user exists.
     *
     * @param id the id of the user
     * @throws ServiceException if the user doesn't exist
     */
    private void verifyUser(Long id){
        if(id == null || users.findOne(id).isEmpty()){
            throw new ServiceException("User doesn't exist");
        }
    }

}
