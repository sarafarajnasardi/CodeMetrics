package com.sarafaraj.codemetrics.model;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(
    name = "tracked_handles",
    uniqueConstraints = @UniqueConstraint(columnNames = {"app_user_id", "cf_handle"})
)
public class TrackedHandle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "app_user_id", nullable = false)
    public AppUser appUser;

    @Column(name = "cf_handle", nullable = false)
    public String cfHandle;

    @Column(name = "added_at", nullable = false)
    public Instant addedAt;
}
