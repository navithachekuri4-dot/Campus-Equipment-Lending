package edu.sst.campusequipmentlending.repository;

import edu.sst.campusequipmentlending.entity.EquipmentItem;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EquipmentItemRepository extends JpaRepository<EquipmentItem, Long> {
    @Query(value = "select distinct r from EquipmentItem r join r.tags t where lower(t) = lower(:tag)",
           countQuery = "select count(distinct r.id) from EquipmentItem r join r.tags t where lower(t) = lower(:tag)")
    Page<EquipmentItem> findDistinctByTag(@Param("tag") String tag, Pageable pageable);

    Page<EquipmentItem> findByOwner_Id(Long ownerId, Pageable pageable);
}
