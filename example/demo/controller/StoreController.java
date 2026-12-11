package com.example.demo.controller;

import com.example.demo.dao.StoreDao;
import com.example.demo.model.DeliveryPartner;
import com.example.demo.model.LocalStore;
import com.example.demo.model.StoreProduct;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class StoreController {

    private final StoreDao storeDao;

    public StoreController(StoreDao storeDao) {
        this.storeDao = storeDao;
    }

    @GetMapping("/stores")
    public List<LocalStore> getAllStores() {
        return storeDao.getAllStores();
    }

    @GetMapping("/stores/{id}")
    public LocalStore getStoreById(@PathVariable int id) {
        return storeDao.getStoreById(id);
    }

    @GetMapping("/stores/{id}/products")
    public List<StoreProduct> getStoreProducts(@PathVariable int id) {
        return storeDao.getStoreProducts(id);
    }

    @GetMapping("/partners")
    public List<DeliveryPartner> getAllPartners() {
        return storeDao.getAllPartners();
    }
}
