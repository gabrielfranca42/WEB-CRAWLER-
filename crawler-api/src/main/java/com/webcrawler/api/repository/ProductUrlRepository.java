package com.webcrawler.api.repository;

import com.webcrawler.api.model.ProductUrl;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductUrlRepository extends JpaRepository<ProductUrl, Long> {
    List<ProductUrl> findByProductActiveTrue();
}
