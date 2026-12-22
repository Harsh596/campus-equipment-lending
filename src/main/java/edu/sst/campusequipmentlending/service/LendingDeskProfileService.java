package edu.sst.campusequipmentlending.service;

import edu.sst.campusequipmentlending.dto.LendingDeskProfileCreateRequest;
import edu.sst.campusequipmentlending.dto.LendingDeskProfilePatchRequest;
import edu.sst.campusequipmentlending.dto.LendingDeskProfileReplaceRequest;
import edu.sst.campusequipmentlending.dto.LendingDeskProfileResponse;
import edu.sst.campusequipmentlending.entity.LendingDeskProfile;
import edu.sst.campusequipmentlending.repository.LendingDeskProfileRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class LendingDeskProfileService {

    private final LendingDeskProfileRepository profileRepository;

    public LendingDeskProfileService(LendingDeskProfileRepository profileRepository) {
        this.profileRepository = profileRepository;
    }

    @Transactional
    public LendingDeskProfileResponse create(LendingDeskProfileCreateRequest request) {
        String email = request.getEmail().trim();
        if (profileRepository.findByEmailIgnoreCase(email).isPresent()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A lending desk profile already exists with contact email: " + email
            );
        }

        LendingDeskProfile profile = new LendingDeskProfile();
        profile.setDeskName(request.getDeskName().trim());
        profile.setEmail(email);
        profile.setEquipmentSummary(request.getEquipmentSummary().trim());
        profile.setCategories(ServiceValidationHelper.normalizeTags(request.getCategories()));

        LendingDeskProfile saved = profileRepository.save(profile);
        return LendingDeskProfileResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public List<LendingDeskProfileResponse> findAll() {
        return profileRepository.findAll()
                .stream()
                .map(LendingDeskProfileResponse::from)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public LendingDeskProfileResponse findById(Long id) {
        LendingDeskProfile profile = profileRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Lending desk profile not found with id: " + id
                ));
        return LendingDeskProfileResponse.from(profile);
    }

    @Transactional
    public LendingDeskProfileResponse replace(Long id, LendingDeskProfileReplaceRequest request) {
        LendingDeskProfile existing = profileRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Lending desk profile not found with id: " + id
                ));

        String email = request.getEmail().trim();
        profileRepository.findByEmailIgnoreCase(email)
                .filter(other -> !other.getId().equals(id))
                .ifPresent(other -> {
                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT,
                            "Another lending desk profile already uses contact email: " + email
                    );
                });

        existing.setDeskName(request.getDeskName().trim());
        existing.setEmail(email);
        existing.setEquipmentSummary(request.getEquipmentSummary().trim());
        existing.setCategories(ServiceValidationHelper.normalizeTags(request.getCategories()));
        existing.setUpdatedAt(LocalDateTime.now());

        LendingDeskProfile saved = profileRepository.save(existing);
        return LendingDeskProfileResponse.from(saved);
    }

    @Transactional
    public LendingDeskProfileResponse patch(Long id, LendingDeskProfilePatchRequest request) {
        LendingDeskProfile existing = profileRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Lending desk profile not found with id: " + id
                ));

        if (request.getDeskName() != null) {
            existing.setDeskName(ServiceValidationHelper.requireNonBlankText(
                    request.getDeskName(), "Desk name"));
        }
        if (request.getEmail() != null) {
            String email = ServiceValidationHelper.requireNonBlankText(
                    request.getEmail(), "Contact email");
            profileRepository.findByEmailIgnoreCase(email)
                    .filter(other -> !other.getId().equals(id))
                    .ifPresent(other -> {
                        throw new ResponseStatusException(
                                HttpStatus.CONFLICT,
                                "Another lending desk profile already uses contact email: " + email
                        );
                    });
            existing.setEmail(email);
        }
        if (request.getEquipmentSummary() != null) {
            existing.setEquipmentSummary(ServiceValidationHelper.requireNonBlankText(
                    request.getEquipmentSummary(), "Equipment summary"));
        }
        if (request.getCategories() != null) {
            existing.setCategories(ServiceValidationHelper.normalizeTags(request.getCategories()));
        }

        existing.setUpdatedAt(LocalDateTime.now());
        LendingDeskProfile saved = profileRepository.save(existing);
        return LendingDeskProfileResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public List<LendingDeskProfileResponse> searchByTag(String tag) {
        if (tag == null || tag.trim().isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Search tag query parameter must not be blank"
            );
        }
        return profileRepository.findDistinctByTag(tag.trim())
                .stream()
                .map(LendingDeskProfileResponse::from)
                .collect(Collectors.toList());
    }
}
