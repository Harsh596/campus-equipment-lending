package edu.sst.campusequipmentlending.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Full-replacement request DTO for PUT /api/listings/{id}.
 * Required fields must be supplied; omitted categories reset item categories to empty.
 */
public class EquipmentItemReplaceRequest {

    @NotBlank(message = "Asset name is required and must not be blank")
    @Size(min = 2, max = 150, message = "Asset name must be between 2 and 150 characters")
    @JsonAlias({"name", "title"})
    private String assetName;

    @NotBlank(message = "Description is required and must not be blank")
    @Size(max = 2000, message = "Description must not exceed 2000 characters")
    private String description;

    @JsonAlias({"tags", "equipmentCategories"})
    private List<String> categories;

    @NotNull(message = "Owner ID is required")
    @JsonAlias({"owningDeskId", "deskId"})
    private Long ownerId;

    public EquipmentItemReplaceRequest() {
    }

    public String getAssetName() {
        return assetName;
    }

    public void setAssetName(String assetName) {
        this.assetName = assetName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<String> getCategories() {
        return categories;
    }

    public void setCategories(List<String> categories) {
        this.categories = categories;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }
}
