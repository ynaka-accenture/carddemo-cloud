package com.accenture.carddemo.repository;

import com.accenture.carddemo.domain.DisclosureGroup;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DisclosureGroupRepository
        extends JpaRepository<DisclosureGroup, DisclosureGroup.DisclosureGroupId> {
}
