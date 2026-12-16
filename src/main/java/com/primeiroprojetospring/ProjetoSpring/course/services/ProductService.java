package com.primeiroprojetospring.ProjetoSpring.course.services;

import com.primeiroprojetospring.ProjetoSpring.course.entities.Product;
import com.primeiroprojetospring.ProjetoSpring.course.repositories.ProductRepository;
import com.primeiroprojetospring.ProjetoSpring.course.services.exceptions.DataBaseException;
import com.primeiroprojetospring.ProjetoSpring.course.services.exceptions.IntegrityConstraintViolationException;
import com.primeiroprojetospring.ProjetoSpring.course.services.exceptions.ResourceNotFoundException;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    public List<Product> findAll(){
        return productRepository.findAll();
    }

    public Product findById(Long id){
        Optional<Product> obj =  productRepository.findById(id);
        return obj.orElseThrow(() -> new ResourceNotFoundException(id));
    }

    public Product insert(Product obj){

        if(productRepository.existsByName(obj.getName()))
            throw new IntegrityConstraintViolationException("Have other product with the same name");

        productRepository.save(obj);
        return obj;

    }

    public void delete(Long id) {
        try{
            if(!productRepository.existsById(id)) throw new EmptyResultDataAccessException("Id not found for delete: " + id,0);
            productRepository.deleteById(id);
        } catch (EmptyResultDataAccessException e) {
            throw new ResourceNotFoundException("Could not find a product with this ID.");
        } catch (DataIntegrityViolationException e) {
            throw new DataBaseException("Product is linked to an order.");
        }
    }

    public Product update(Long id, Product obj){
        try{
            if(!productRepository.existsById(id)) throw new EntityNotFoundException("This entity not exist : " + id);
            Product entity = productRepository.getReferenceById(id);
            updateData(entity, obj);
            return productRepository.save(entity);
        } catch (EntityNotFoundException e) {
            throw new ResourceNotFoundException("Could not find a product with this ID.");
        } catch (DataIntegrityViolationException e) {
            throw new DataBaseException("Product name is missing or already in use");
        }
    }

    private void updateData(Product entity, Product obj) {
        entity.setName(obj.getName());
        entity.setDescription(obj.getDescription());
        entity.setPrice(obj.getPrice());
        entity.setImgUrl(obj.getImgUrl());
    }

}
