package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.PageResponseDTO;
import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;

import java.util.List;

public interface DeveloperService {

    // one page of developers; page is 0-indexed, order is "asc" or "desc"
    // throws IllegalArgumentException for a bad page/size/sortBy/order (-> 400)
    public PageResponseDTO<DeveloperResponseDTO> getAllDevelopers(
            int page, int size, String sortBy, String order);

    // throws ResourceNotFoundException when the developer does not exist
    public DeveloperResponseDTO getDeveloperById(Long developerId);

    public List<DeveloperResponseDTO> getDevelopersBySkill(String skill);

    // throws DuplicateResourceException when the email or phone is already taken
    public DeveloperResponseDTO createDeveloper(
            CreateDeveloperRequestDTO createDeveloperRequestDTO);

    // PUT: replaces every editable field.
    // throws ResourceNotFoundException (no such developer) or DuplicateResourceException (email/phone used by another)
    public DeveloperResponseDTO replaceDeveloper(Long developerId, UpdateDeveloperRequestDTO request);

    // PATCH: changes only the fields that are not null.
    // throws ResourceNotFoundException (no such developer) or DuplicateResourceException (email/phone used by another)
    public DeveloperResponseDTO updateDeveloper(Long developerId, PatchDeveloperRequestDTO request);

}
