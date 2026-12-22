package edu.sst.campusequipmentlending.dto;

import edu.sst.campusequipmentlending.entity.LendingDeskProfile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

public class LendingDeskProfileResponse {

    private Long id;
    private String deskName;
    private String email;
    private String equipmentSummary;
    private List<String> categories;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public LendingDeskProfileResponse() {
    }

    public static LendingDeskProfileResponse from(LendingDeskProfile profile) {
        LendingDeskProfileResponse response = new LendingDeskProfileResponse();
        response.id = profile.getId();
        response.deskName = profile.getDeskName();
        response.email = profile.getEmail();
        response.equipmentSummary = profile.getEquipmentSummary();
        response.categories = profile.getCategories() == null
                ? List.of()
                : profile.getCategories().stream().sorted().collect(Collectors.toList());
        response.createdAt = profile.getCreatedAt();
        response.updatedAt = profile.getUpdatedAt();
        return response;
    }

    public Long getId() {
        return id;
    }

    public String getDeskName() {
        return deskName;
    }

    public String getEmail() {
        return email;
    }

    public String getEquipmentSummary() {
        return equipmentSummary;
    }

    public List<String> getCategories() {
        return categories;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
