package com.sarafaraj.codemetrics;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface TrackedHandleRepository extends JpaRepository<TrackedHandle, Long> {

    List<TrackedHandle> findByAppUserUsernameIgnoreCase(String username);

    boolean existsByAppUserAndCfHandleIgnoreCase(AppUser appUser, String cfHandle);

    long deleteByAppUserAndCfHandleIgnoreCase(AppUser appUser, String cfHandle);

    @Query("select distinct tracked.cfHandle from TrackedHandle tracked")
    List<String> findDistinctCfHandles();
}
