package com.kirito.salonapp.service;

import com.kirito.salonapp.dto.ServiceRequest;
import com.kirito.salonapp.dto.ServiceResponse;
import com.kirito.salonapp.entity.ServiceItem;
import com.kirito.salonapp.exception.ResourceNotFoundException;
import com.kirito.salonapp.repository.ServiceItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ServiceItemService {

    private final ServiceItemRepository serviceItemRepository;

    public List<ServiceResponse> getActiveServices() {
        return serviceItemRepository.findByIsActiveTrue().stream()
                .map(this::toResponse)
                .toList();
    }

    public List<ServiceResponse> getAllServices() {
        return serviceItemRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    public ServiceResponse getById(Long id) {
        return toResponse(findEntity(id));
    }

    public ServiceResponse create(ServiceRequest request) {
        ServiceItem item = ServiceItem.builder()
                .name(request.getName())
                .description(request.getDescription())
                .price(request.getPrice())
                .category(request.getCategory())
                .imageUrl(request.getImageUrl())
                .isActive(request.getIsActive() == null || request.getIsActive())
                .build();
        return toResponse(serviceItemRepository.save(item));
    }

    public ServiceResponse update(Long id, ServiceRequest request) {
        ServiceItem item = findEntity(id);
        item.setName(request.getName());
        item.setDescription(request.getDescription());
        item.setPrice(request.getPrice());
        item.setCategory(request.getCategory());
        item.setImageUrl(request.getImageUrl());
        if (request.getIsActive() != null) {
            item.setIsActive(request.getIsActive());
        }
        return toResponse(serviceItemRepository.save(item));
    }

    public void delete(Long id) {
        ServiceItem item = findEntity(id);
        serviceItemRepository.delete(item);
    }

    private ServiceItem findEntity(Long id) {
        return serviceItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Service not found with id: " + id));
    }

    private ServiceResponse toResponse(ServiceItem item) {
        return ServiceResponse.builder()
                .id(item.getId())
                .name(item.getName())
                .description(item.getDescription())
                .price(item.getPrice())
                .category(item.getCategory())
                .imageUrl(item.getImageUrl())
                .isActive(item.getIsActive())
                .build();
    }
}
