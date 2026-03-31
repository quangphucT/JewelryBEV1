package com.jewelry.jewelry_management_system.service.Product;

import com.jewelry.jewelry_management_system.entity.for_product.Color;
import com.jewelry.jewelry_management_system.entity.for_product.Size;
import com.jewelry.jewelry_management_system.exception.DuplicationException;
import com.jewelry.jewelry_management_system.repository.Product.ColorRepository;
import com.jewelry.jewelry_management_system.repository.Product.SizeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SizeService {
    @Autowired
    SizeRepository sizeRepository;
    public void createNewSize(Integer size) {
        Size sz = sizeRepository.findBySize(size);
        if(sz==null) {
            sz = new Size();
            sz.setSize(size);
            sizeRepository.save(sz);
        }else{
            throw new DuplicationException("Size already exists");
        }
    }
    public List<Size> getAllSize(){
        return sizeRepository.findSizesByIsDeletedFalse();
    }
}
