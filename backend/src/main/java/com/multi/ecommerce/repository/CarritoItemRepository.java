package com.multi.ecommerce.repository;

import com.multi.ecommerce.entity.CarritoItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CarritoItemRepository extends JpaRepository<CarritoItem, Integer> {
}
