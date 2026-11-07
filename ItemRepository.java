
package com.findora.findora.repository;

import com.findora.findora.model.Item;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ItemRepository extends JpaRepository<Item, Long> {

    List<Item> findByStatusOrderByCreatedAtDesc(String status);

    List<Item> findByTitleContainingIgnoreCase(String title);

    List<Item> findByOwner_IdOrderByCreatedAtDesc(Long studentId);
}
