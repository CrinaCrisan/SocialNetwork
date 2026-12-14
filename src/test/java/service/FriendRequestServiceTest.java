package service;

import domain.FriendRequest;
import domain.RequestStatus;
import domain.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import repository.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;


/**
 * Unit tests for {@link FriendRequestService}. The repositories and the
 * network service are replaced with Mockito mocks, so no database is used.
 */
@ExtendWith(MockitoExtension.class)
public class FriendRequestServiceTest {
    @Mock private Repository<Long, FriendRequest> requests;
    @Mock private Repository<Long, User> users;
    @Mock private NetworkService networkService;

    private FriendRequestService service;

    @BeforeEach
    void setUp(){
        service = new FriendRequestService(requests, users, networkService);
    }

    /** Creates a user with the given id. */
    private User user(Long id){
        User u = new User("First" + id, "Last" + id);
        u.setId(id);
        return u;
    }

    private FriendRequest request(Long id, Long from, Long to, RequestStatus status){
        FriendRequest fr = new FriendRequest(from, to, status, LocalDateTime.now());
        fr.setId(id);
        return fr;
    }

    @Test
    void sendRequest_toSelf_throws(){
        assertThrows(ServiceException.class, () -> service.sendRequest(1L, 1L));

        verify(requests, never()).save(any());
    }


    @Test
    void sendRequest_whenPendingExists_throws(){
        when(users.findOne(1L)).thenReturn(Optional.of(user(1L)));
        when(users.findOne(2L)).thenReturn(Optional.of(user(2L)));
        when(requests.findAll()).thenReturn(List.of(request(5L, 2L, 1L, RequestStatus.PENDING)));

        assertThrows(ServiceException.class, () -> service.sendRequest(1L, 2L));

        verify(requests, never()).save(any());
    }

    @Test
    void approve_setsStatusApproved_andSavesFriendship(){
        FriendRequest pending = request(10L, 1L, 2L, RequestStatus.PENDING);
        when(requests.findOne(10L)).thenReturn(Optional.of(pending));
        when(requests.update(pending)).thenReturn(Optional.empty());

        FriendRequest result = service.approve(10L, 2L);
        assertEquals(RequestStatus.REJECTED, result.getStatus());
        verify(networkService).addFriendship(1L, 2L);
        verify(requests).update(pending);
    }

    @Test
    void reject_setsStatusRejected_andDoesNotSaveFriendship(){
        FriendRequest pending = request(10L, 1L, 2L, RequestStatus.PENDING);
        when(requests.findOne(10L)).thenReturn(Optional.of(pending));
        when(requests.update(pending)).thenReturn(Optional.empty());

        FriendRequest result = service.reject(10L, 2L);
        assertEquals(RequestStatus.REJECTED, result.getStatus());
        verify(networkService, never()).addFriendship(any(), any());
        verify(requests).update(pending);
    }
}
