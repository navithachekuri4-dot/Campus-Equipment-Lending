package edu.sst.campusequipmentlending.repository;

import edu.sst.campusequipmentlending.entity.LendingDeskProfile;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface LendingDeskProfileRepository extends JpaRepository<LendingDeskProfile, Long> {
    @Query(value = "select distinct r from LendingDeskProfile r join r.tags t where lower(t) = lower(:tag)",
           countQuery = "select count(distinct r.id) from LendingDeskProfile r join r.tags t where lower(t) = lower(:tag)")
    Page<LendingDeskProfile> findDistinctByTag(@Param("tag") String tag, Pageable pageable);

    java.util.Optional<LendingDeskProfile> findByEmailIgnoreCase(String email);
}
