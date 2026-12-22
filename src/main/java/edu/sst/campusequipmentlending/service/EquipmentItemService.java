package edu.sst.campusequipmentlending.service;

import edu.sst.campusequipmentlending.dto.EquipmentItemCreateRequest;
import edu.sst.campusequipmentlending.dto.EquipmentItemPatchRequest;
import edu.sst.campusequipmentlending.dto.EquipmentItemReplaceRequest;
import edu.sst.campusequipmentlending.dto.EquipmentItemResponse;
import edu.sst.campusequipmentlending.entity.EquipmentItem;
import edu.sst.campusequipmentlending.entity.LendingDeskProfile;
import edu.sst.campusequipmentlending.repository.EquipmentItemRepository;
import edu.sst.campusequipmentlending.repository.LendingDeskProfileRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class EquipmentItemService {

    private final EquipmentItemRepository equipmentItemRepository;
    private final LendingDeskProfileRepository profileRepository;

    public EquipmentItemService(
            EquipmentItemRepository equipmentItemRepository,
            LendingDeskProfileRepository profileRepository) {
        this.equipmentItemRepository = equipmentItemRepository;
        this.profileRepository = profileRepository;
    }

    @Transactional
    public EquipmentItemResponse create(EquipmentItemCreateRequest request) {
        LendingDeskProfile owner = profileRepository.findById(request.getOwnerId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Owning lending desk profile not found with id: " + request.getOwnerId()
                ));

        EquipmentItem item = new EquipmentItem();
        item.setAssetName(request.getAssetName().trim());
        item.setDescription(request.getDescription().trim());
        item.setCategories(ServiceValidationHelper.normalizeTags(request.getCategories()));
        item.setOwner(owner);

        EquipmentItem saved = equipmentItemRepository.save(item);
        return EquipmentItemResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public List<EquipmentItemResponse> findAll() {
        return equipmentItemRepository.findAll()
                .stream()
                .map(EquipmentItemResponse::from)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public EquipmentItemResponse findById(Long id) {
        EquipmentItem item = equipmentItemRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Equipment item not found with id: " + id
                ));
        return EquipmentItemResponse.from(item);
    }

    @Transactional
    public EquipmentItemResponse replace(Long id, EquipmentItemReplaceRequest request) {
        EquipmentItem existing = equipmentItemRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Equipment item not found with id: " + id
                ));

        LendingDeskProfile owner = profileRepository.findById(request.getOwnerId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Owning lending desk profile not found with id: " + request.getOwnerId()
                ));

        existing.setAssetName(request.getAssetName().trim());
        existing.setDescription(request.getDescription().trim());
        existing.setCategories(ServiceValidationHelper.normalizeTags(request.getCategories()));
        existing.setOwner(owner);
        existing.setUpdatedAt(LocalDateTime.now());

        EquipmentItem saved = equipmentItemRepository.save(existing);
        return EquipmentItemResponse.from(saved);
    }

    @Transactional
    public EquipmentItemResponse patch(Long id, EquipmentItemPatchRequest request) {
        EquipmentItem existing = equipmentItemRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Equipment item not found with id: " + id
                ));

        if (request.getAssetName() != null) {
            existing.setAssetName(ServiceValidationHelper.requireNonBlankText(
                    request.getAssetName(), "Asset name"));
        }
        if (request.getDescription() != null) {
            existing.setDescription(ServiceValidationHelper.requireNonBlankText(
                    request.getDescription(), "Description"));
        }
        if (request.getCategories() != null) {
            existing.setCategories(ServiceValidationHelper.normalizeTags(request.getCategories()));
        }
        if (request.getOwnerId() != null) {
            LendingDeskProfile owner = profileRepository.findById(request.getOwnerId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Owning lending desk profile not found with id: " + request.getOwnerId()
                    ));
            existing.setOwner(owner);
        }

        existing.setUpdatedAt(LocalDateTime.now());
        EquipmentItem saved = equipmentItemRepository.save(existing);
        return EquipmentItemResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public List<EquipmentItemResponse> searchByTag(String tag) {
        if (tag == null || tag.trim().isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Search tag query parameter must not be blank"
            );
        }
        return equipmentItemRepository.findDistinctByTag(tag.trim())
                .stream()
                .map(EquipmentItemResponse::from)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<EquipmentItemResponse> findByOwnerId(Long ownerId) {
        if (!profileRepository.existsById(ownerId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Lending desk profile not found with id: " + ownerId
            );
        }
        return equipmentItemRepository.findByOwner_Id(ownerId)
                .stream()
                .map(EquipmentItemResponse::from)
                .collect(Collectors.toList());
    }
}
