package edu.sst.campusequipmentlending.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Partial-update request DTO for PATCH /api/profiles/{id}.
 * Both omitted fields and explicit null values leave stored values unchanged.
 * Passing an empty list [] for categories clears existing categories.
 */
public class LendingDeskProfilePatchRequest {

    @Size(min = 2, max = 120, message = "Desk name must be between 2 and 120 characters")
    @JsonAlias("name")
    private String deskName;

    @Email(message = "Contact email must be a valid email address")
    @Size(max = 150, message = "Contact email must not exceed 150 characters")
    @JsonAlias("contactEmail")
    private String email;

    @Size(max = 2000, message = "Equipment summary must not exceed 2000 characters")
    @JsonAlias({"description", "summary"})
    private String equipmentSummary;

    @JsonAlias({"tags", "supportedCategories"})
    private List<String> categories;

    public LendingDeskProfilePatchRequest() {
    }

    public String getDeskName() {
        return deskName;
    }

    public void setDeskName(String deskName) {
        this.deskName = deskName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getEquipmentSummary() {
        return equipmentSummary;
    }

    public void setEquipmentSummary(String equipmentSummary) {
        this.equipmentSummary = equipmentSummary;
    }

    public List<String> getCategories() {
        return categories;
    }

    public void setCategories(List<String> categories) {
        this.categories = categories;
    }
}
