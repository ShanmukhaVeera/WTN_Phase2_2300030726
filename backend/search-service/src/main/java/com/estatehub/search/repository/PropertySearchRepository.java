package com.estatehub.search.repository;

import com.estatehub.search.entity.PropertySearchDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface PropertySearchRepository extends JpaRepository<PropertySearchDocument, Long>,
        JpaSpecificationExecutor<PropertySearchDocument> {

    @Query("SELECT d.city, COUNT(d) FROM PropertySearchDocument d WHERE d.status = 'AVAILABLE' GROUP BY d.city ORDER BY COUNT(d) DESC")
    List<Object[]> countAvailableByCity();
}
