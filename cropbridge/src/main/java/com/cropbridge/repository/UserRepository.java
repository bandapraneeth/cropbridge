package com.cropbridge.repository;

import com.cropbridge.entity.Role;
import com.cropbridge.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
    long countByRole(Role role);
    List<User> findByRoleNotOrderByCreatedAtDesc(Role role);

    @Query("select u from User u where u.role = com.cropbridge.entity.Role.BUYER and u.enabled = true "
            + "and u.market.id = :marketId order by u.businessName")
    List<User> findBuyersByMarket(@Param("marketId") Long marketId);

    /** Rows of [marketId, number of enabled buyers]. */
    @Query("select u.market.id, count(u) from User u where u.role = com.cropbridge.entity.Role.BUYER "
            + "and u.enabled = true and u.market is not null group by u.market.id")
    List<Object[]> countBuyersPerMarket();
}
