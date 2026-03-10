package com.electrozone.api.controller;

import com.electrozone.api.dto.ApiResponse;
import com.electrozone.api.entity.Address;
import com.electrozone.api.entity.User;
import com.electrozone.api.exception.ResourceNotFoundException;
import com.electrozone.api.repository.AddressRepository;
import com.electrozone.api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserProfileController {

    private final UserRepository userRepository;
    private final AddressRepository addressRepository;

    @GetMapping("/profile")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getProfile(
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = getUser(userDetails);
        return ResponseEntity.ok(ApiResponse.success(mapUser(user)));
    }

    @PutMapping("/profile")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updateProfile(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody Map<String, String> request) {
        User user = getUser(userDetails);
        if (request.containsKey("fullName"))
            user.setFullName(request.get("fullName"));
        if (request.containsKey("phone"))
            user.setPhone(request.get("phone"));
        if (request.containsKey("avatarUrl"))
            user.setAvatarUrl(request.get("avatarUrl"));
        user = userRepository.save(user);
        return ResponseEntity.ok(ApiResponse.success("Profile updated", mapUser(user)));
    }

    // --- Address Management ---

    @GetMapping("/addresses")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getAddresses(
            @AuthenticationPrincipal UserDetails userDetails) {
        Long userId = getUser(userDetails).getId();
        List<Map<String, Object>> addresses = addressRepository.findByUserIdOrderByIsDefaultDesc(userId).stream()
                .map(this::mapAddress)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(addresses));
    }

    @PostMapping("/addresses")
    @Transactional
    public ResponseEntity<ApiResponse<Map<String, Object>>> addAddress(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody Map<String, Object> request) {
        User user = getUser(userDetails);

        boolean isDefault = request.containsKey("isDefault")
                && Boolean.parseBoolean(request.get("isDefault").toString());
        if (isDefault) {
            addressRepository.clearDefaultAddress(user.getId());
        }

        Address address = Address.builder()
                .label(request.getOrDefault("label", "Home").toString())
                .fullName(request.get("fullName").toString())
                .phone(request.get("phone").toString())
                .addressLine1(request.get("addressLine1").toString())
                .addressLine2(request.get("addressLine2") != null ? request.get("addressLine2").toString() : null)
                .city(request.get("city").toString())
                .state(request.get("state").toString())
                .zipCode(request.get("zipCode").toString())
                .country(request.getOrDefault("country", "India").toString())
                .isDefault(isDefault)
                .user(user)
                .build();

        address = addressRepository.save(address);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Address added", mapAddress(address)));
    }

    @PutMapping("/addresses/{id}")
    @Transactional
    public ResponseEntity<ApiResponse<Map<String, Object>>> updateAddress(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id,
            @RequestBody Map<String, Object> request) {
        Long userId = getUser(userDetails).getId();
        Address address = addressRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Address", "id", id));

        if (request.containsKey("label"))
            address.setLabel(request.get("label").toString());
        if (request.containsKey("fullName"))
            address.setFullName(request.get("fullName").toString());
        if (request.containsKey("phone"))
            address.setPhone(request.get("phone").toString());
        if (request.containsKey("addressLine1"))
            address.setAddressLine1(request.get("addressLine1").toString());
        if (request.containsKey("addressLine2"))
            address.setAddressLine2(request.get("addressLine2").toString());
        if (request.containsKey("city"))
            address.setCity(request.get("city").toString());
        if (request.containsKey("state"))
            address.setState(request.get("state").toString());
        if (request.containsKey("zipCode"))
            address.setZipCode(request.get("zipCode").toString());
        if (request.containsKey("isDefault") && Boolean.parseBoolean(request.get("isDefault").toString())) {
            addressRepository.clearDefaultAddress(userId);
            address.setIsDefault(true);
        }

        address = addressRepository.save(address);
        return ResponseEntity.ok(ApiResponse.success("Address updated", mapAddress(address)));
    }

    @DeleteMapping("/addresses/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteAddress(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id) {
        Long userId = getUser(userDetails).getId();
        Address address = addressRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Address", "id", id));
        addressRepository.delete(address);
        return ResponseEntity.ok(ApiResponse.success("Address deleted"));
    }

    private User getUser(UserDetails userDetails) {
        return userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", userDetails.getUsername()));
    }

    private Map<String, Object> mapUser(User user) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", user.getId());
        map.put("email", user.getEmail());
        map.put("fullName", user.getFullName());
        map.put("phone", user.getPhone());
        map.put("avatarUrl", user.getAvatarUrl());
        map.put("role", user.getRole().name());
        map.put("createdAt", user.getCreatedAt());
        return map;
    }

    private Map<String, Object> mapAddress(Address address) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", address.getId());
        map.put("label", address.getLabel());
        map.put("fullName", address.getFullName());
        map.put("phone", address.getPhone());
        map.put("addressLine1", address.getAddressLine1());
        map.put("addressLine2", address.getAddressLine2());
        map.put("city", address.getCity());
        map.put("state", address.getState());
        map.put("zipCode", address.getZipCode());
        map.put("country", address.getCountry());
        map.put("isDefault", address.getIsDefault());
        return map;
    }
}
