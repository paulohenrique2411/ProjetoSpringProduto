package com.primeiroprojetospring.ProjetoSpring.course.services;

import com.primeiroprojetospring.ProjetoSpring.course.entities.Product;
import com.primeiroprojetospring.ProjetoSpring.course.entities.User;
import com.primeiroprojetospring.ProjetoSpring.course.repositories.ProductRepository;
import com.primeiroprojetospring.ProjetoSpring.course.services.exceptions.DataBaseException;
import com.primeiroprojetospring.ProjetoSpring.course.services.exceptions.IntegrityConstraintViolationException;
import com.primeiroprojetospring.ProjetoSpring.course.services.exceptions.ResourceNotFoundException;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class ProductService {

    @Autowired
    private ProductRepository ProductRepository;

    public List<Product> findAll(){
        return ProductRepository.findAll();
    }

    public Product findById(Long id){
        Optional<Product> obj =  ProductRepository.findById(id);
        return obj.orElseThrow(() -> new ResourceNotFoundException(id));
    }

    public Product insert(Product obj){
        try{
            List<Product> products = new ArrayList<>();
            products =  ProductRepository.findAll();
            if(products.stream().anyMatch(x -> x.getName().equals(obj.getName())))
                throw new IntegrityConstraintViolationException("Have other product with the same name");

            ProductRepository.save(obj);
            return obj;
        } catch (IntegrityConstraintViolationException e) {
            throw new IntegrityConstraintViolationException(e.getMessage());
        }

    }

    public void delete(Long id) {
        try{
            if(!ProductRepository.existsById(id)) throw new EmptyResultDataAccessException("Id not found for delete: " + id,0);
            ProductRepository.deleteById(id);
        } catch (EmptyResultDataAccessException e) {
            throw new ResourceNotFoundException(e.getMessage());
        } catch (DataIntegrityViolationException e) {
            throw new DataBaseException(e.getMessage());
        }
    }

    public Product update(Long id, Product obj){
        try{
            if(!ProductRepository.existsById(id)) throw new EntityNotFoundException("This entity not exist : " + id);
            Product entity = ProductRepository.getReferenceById(id);
            updateData(entity, obj);
            return ProductRepository.save(entity);
        } catch (EntityNotFoundException e) {
            throw new ResourceNotFoundException(e.getMessage());
        } catch (DataIntegrityViolationException e) {
            throw new DataBaseException(e.getMessage());
        }
    }

    private void updateData(Product entity, Product obj) {
        entity.setName(obj.getName());
        entity.setDescription(obj.getDescription());
        entity.setPrice(obj.getPrice());
        entity.setImgUrl(obj.getImgUrl());
    }

}
