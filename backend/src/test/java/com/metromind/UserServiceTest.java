package com.metromind;

import com.metromind.exception.ResourceNotFoundException;
import com.metromind.model.*;
import com.metromind.repository.*;
import com.metromind.service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock UserRepository         userRepository;
    @Mock TripRepository         tripRepository;
    @Mock FavoriteRepository     favoriteRepository;
    @Mock NotificationRepository notificationRepository;
    @Mock StationRepository      stationRepository;
    @InjectMocks UserService     userService;

    User makeUser(Long id, String name) {
        return User.builder().id(id).name(name).email(name+"@test.com")
                .password("hashed").role(User.Role.USER).isActive(true).build();
    }

    @Test
    void getById_found() {
        User u = makeUser(1L, "Prem");
        when(userRepository.findById(1L)).thenReturn(Optional.of(u));
        assertEquals("Prem", userService.getById(1L).getName());
    }

    @Test
    void getById_notFound_throws() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> userService.getById(99L));
    }

    @Test
    void toggleUserActive_flipsFlag() {
        User u = makeUser(1L, "Prem");
        assertTrue(u.getIsActive());
        when(userRepository.findById(1L)).thenReturn(Optional.of(u));
        when(userRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        userService.toggleUserActive(1L);
        assertFalse(u.getIsActive());
    }

    @Test
    void updateProfile_updatesNameAndPhone() {
        User u = makeUser(1L, "Old Name");
        when(userRepository.findById(1L)).thenReturn(Optional.of(u));
        when(userRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        userService.updateProfile(1L, "New Name", "9876543210");
        assertEquals("New Name", u.getName());
        assertEquals("9876543210", u.getPhone());
    }

    @Test
    void getUnreadCount_returnsCount() {
        when(notificationRepository.countByUserIdAndIsReadFalse(1L)).thenReturn(5L);
        assertEquals(5L, userService.getUnreadCount(1L));
    }

    @Test
    void addFavorite_duplicateThrows() {
        MetroLine line = MetroLine.builder().id(1).name("Red Line").colorCode("#E53935").build();
        Station src = Station.builder().id(1).name("A").code("A1").line(line)
                .latitude(0.0).longitude(0.0).isInterchange(false).isActive(true).delayMinutes(0).build();
        Station dst = Station.builder().id(2).name("B").code("B1").line(line)
                .latitude(0.0).longitude(0.0).isInterchange(false).isActive(true).delayMinutes(0).build();

        User u = makeUser(1L, "Prem");
        when(favoriteRepository.findByUserIdAndSourceStationIdAndDestStationId(1L, 1, 2))
                .thenReturn(Optional.of(new Favorite()));

        assertThrows(IllegalArgumentException.class,
                () -> userService.addFavorite(1L, 1, 2, "Home"));
    }
}
