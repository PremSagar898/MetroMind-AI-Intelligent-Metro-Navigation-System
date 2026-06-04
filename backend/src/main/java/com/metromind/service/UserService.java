package com.metromind.service;

import com.metromind.exception.ResourceNotFoundException;
import com.metromind.model.*;
import com.metromind.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final TripRepository tripRepository;
    private final FavoriteRepository favoriteRepository;
    private final NotificationRepository notificationRepository;
    private final StationRepository stationRepository;

    public User getById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + id));
    }

    public List<Trip> getTripHistory(Long userId, int page) {
        return tripRepository.findByUserIdOrderByTripTimeDesc(userId, PageRequest.of(page, 10));
    }

    public List<Favorite> getFavorites(Long userId) {
        return favoriteRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public Favorite addFavorite(Long userId, Integer srcId, Integer dstId, String label) {
        favoriteRepository.findByUserIdAndSourceStationIdAndDestStationId(userId, srcId, dstId)
                .ifPresent(f -> { throw new IllegalArgumentException("Favorite already exists"); });

        User user = getById(userId);
        Station src = stationRepository.findById(srcId)
                .orElseThrow(() -> new ResourceNotFoundException("Station not found: " + srcId));
        Station dst = stationRepository.findById(dstId)
                .orElseThrow(() -> new ResourceNotFoundException("Station not found: " + dstId));

        return favoriteRepository.save(Favorite.builder()
                .user(user).sourceStation(src).destStation(dst).label(label).build());
    }

    @Transactional
    public void deleteFavorite(Long userId, Integer favId) {
        favoriteRepository.deleteByUserIdAndId(userId, favId);
    }

    public List<Notification> getNotifications(Long userId) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public void markNotificationRead(Long notifId) {
        notificationRepository.findById(notifId).ifPresent(n -> {
            n.setIsRead(true);
            notificationRepository.save(n);
        });
    }

    public long getUnreadCount(Long userId) {
        return notificationRepository.countByUserIdAndIsReadFalse(userId);
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }


    public void updateProfile(Long userId, String name, String phone) {
        User user = getById(userId);
        if (name  != null && !name.isBlank())  user.setName(name);
        if (phone != null && !phone.isBlank()) user.setPhone(phone);
        userRepository.save(user);
    }

    public void toggleUserActive(Long userId) {
        User user = getById(userId);
        user.setIsActive(!user.getIsActive());
        userRepository.save(user);
    }
}
// updateProfile added below via direct append
