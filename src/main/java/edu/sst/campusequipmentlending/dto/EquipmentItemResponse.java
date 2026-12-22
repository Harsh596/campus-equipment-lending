package edu.sst.campusequipmentlending.dto;

import edu.sst.campusequipmentlending.entity.EquipmentItem;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

public class EquipmentItemResponse {

    private Long id;
    private String assetName;
    private String description;
    private List<String> categories;
    private Long ownerId;
    private String ownerDeskName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public EquipmentItemResponse() {
    }

    public static EquipmentItemResponse from(EquipmentItem item) {
        EquipmentItemResponse response = new EquipmentItemResponse();
        response.id = item.getId();
        response.assetName = item.getAssetName();
        response.description = item.getDescription();
        response.categories = item.getCategories() == null
                ? List.of()
                : item.getCategories().stream().sorted().collect(Collectors.toList());
        if (item.getOwner() != null) {
            response.ownerId = item.getOwner().getId();
            response.ownerDeskName = item.getOwner().getDeskName();
        }
        response.createdAt = item.getCreatedAt();
        response.updatedAt = item.getUpdatedAt();
        return response;
    }

    public Long getId() {
        return id;
    }

    public String getAssetName() {
        return assetName;
    }

    public String getDescription() {
        return description;
    }

    public List<String> getCategories() {
        return categories;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public String getOwnerDeskName() {
        return ownerDeskName;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
