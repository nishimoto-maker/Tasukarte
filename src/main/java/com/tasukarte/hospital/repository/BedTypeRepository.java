
package com.tasukarte.hospital.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.tasukarte.hospital.entity.BedType;

public interface BedTypeRepository extends JpaRepository<BedType, Integer> {
}
