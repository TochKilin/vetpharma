package com.vetpharma.demo.Service;

import com.vetpharma.demo.DTO.PageResponse;
import com.vetpharma.demo.DTO.RequestSupplier;
import com.vetpharma.demo.DTO.ResponseSupplier;
import com.vetpharma.demo.Exceptions.DuplicateResourceException;
import com.vetpharma.demo.Exceptions.ResourceNotFoundException;
import com.vetpharma.demo.Mapper.SupplierMapper;
import com.vetpharma.demo.Model.Supplier;
import com.vetpharma.demo.Repository.SupplierRepository;
import com.vetpharma.demo.Util.PageUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SupplierService {

    private final SupplierRepository supplierRepository;
    private final SupplierMapper supplierMapper;

    public ResponseSupplier create(RequestSupplier dto) {
        if (supplierRepository.existsByNameIgnoreCase(dto.getName().trim())) {
            throw new DuplicateResourceException("Supplier " + dto.getName() + " already exists");
        }
        Supplier saved = supplierRepository.save(supplierMapper.toEntity(dto));
        return supplierMapper.toResponse(saved);
    }

    public ResponseSupplier getById(Long id) {
        return supplierMapper.toResponse(find(id));
    }

    public PageResponse<ResponseSupplier> filter(String name, String sortBy, String sortDir, int pageNumber, int pageSize) {
        Pageable pageable = PageUtil.of(pageNumber, pageSize, sortBy, sortDir, List.of("id", "name", "status", "createdAt"));
        Page<Supplier> page = supplierRepository.findByNameContainingIgnoreCase(name == null ? "" : name.trim(), pageable);
        return PageResponse.mapFrom(page, supplierMapper::toResponse);
    }

    public ResponseSupplier update(Long id, RequestSupplier dto) {
        Supplier supplier = find(id);
        if (!supplier.getName().equalsIgnoreCase(dto.getName().trim())
                && supplierRepository.existsByNameIgnoreCase(dto.getName().trim())) {
            throw new DuplicateResourceException("Supplier " + dto.getName() + " already exists");
        }
        supplierMapper.updateEntity(supplier, dto);
        return supplierMapper.toResponse(supplierRepository.save(supplier));
    }

    public void delete(Long id) {
        supplierRepository.delete(find(id));
    }

    private Supplier find(Long id) {
        return supplierRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found with id: " + id));
    }
}
