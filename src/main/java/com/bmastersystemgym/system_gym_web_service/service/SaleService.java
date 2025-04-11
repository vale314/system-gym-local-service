package com.bmastersystemgym.system_gym_web_service.service;

import com.bmastersystemgym.system_gym_web_service.modelo.Sale;

import java.util.List;
import java.util.Optional;

public interface SaleService {
    List<Sale> getAllSales();

    Optional<Sale> getSaleById(Integer id);

    Sale saveSale(Sale sale);

    void deleteSale(Integer id);
}
