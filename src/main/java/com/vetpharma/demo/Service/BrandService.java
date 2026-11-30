package com.vetpharma.demo.Service;

import com.vetpharma.demo.DTO.RequestBrand;
import com.vetpharma.demo.DTO.ResponseBrand;
import com.vetpharma.demo.Exceptions.DuplicateResourceException;
import com.vetpharma.demo.Exceptions.ResourceNotFoundException;
import com.vetpharma.demo.Mapper.BrandMapper;
import com.vetpharma.demo.Model.Brand;
import com.vetpharma.demo.Repository.BrandRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BrandService {
    private final BrandRepository brandRepository;
    private final BrandMapper brandMapper;

    // Create
    public ResponseBrand save(RequestBrand dto){
        if (brandRepository.existsByCode(dto.getCode())){
            throw new DuplicateResourceException("Brand code already exist:" + dto.getCode());
        }
        Brand saved = brandRepository.save(brandMapper.toEntity(dto));
        return brandMapper.toResponse(saved);
    }

    // Get one
    public ResponseBrand getOne(Long id){
        Brand brand = brandRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Brand not found" + id));
        return brandMapper.toResponse(brand);
    }

    // Get all brands
    public List<ResponseBrand> getAll(){
        return brandRepository.findAll()
                .stream()
                .map(brandMapper::toResponse)
                .toList();
    }

    // Update brands
    public ResponseBrand update(Long id, RequestBrand dto){
        Brand existingBrand = brandRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Brand not found with id" + id));
        if (!existingBrand.getCode().equals(dto.getCode()) && brandRepository.existsByCode(dto.getCode())){
            throw new DuplicateResourceException("Brand code already exist:" + dto.getCode());
        }

        existingBrand.setName(dto.getName());
        existingBrand.setCode(dto.getCode());
        Brand updated = brandRepository.save(existingBrand);
        return brandMapper.toResponse(updated);
    }

    // Delete brands
    public void delete(Long id){
        if (!brandRepository.existsById(id)){
            throw new ResourceNotFoundException("Brand not found with id" + id);
        }

        brandRepository.deleteById(id);
    }


}
