package com.jewelry.jewelry_management_system.service.Product;

import com.jewelry.jewelry_management_system.entity.for_product.Color;
import com.jewelry.jewelry_management_system.exception.DuplicationException;
import com.jewelry.jewelry_management_system.repository.Product.ColorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ColorService {
    @Autowired
    ColorRepository colorRepository;
    public void createNewColor(String color){
        Color cl = colorRepository.findColorByColor(color);
        if(cl==null) {
            cl = new Color();
            cl.setColor(color);
            colorRepository.save(cl);
        }else{
            throw new DuplicationException("color already exists");
        }
    }
    public List<Color> getAllColors(){
        return colorRepository.findColorsByIsDeletedFalse();
    }
}
