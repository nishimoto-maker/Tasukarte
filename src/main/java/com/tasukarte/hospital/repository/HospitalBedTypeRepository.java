
package com.tasukarte.hospital.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.tasukarte.hospital.entity.HospitalBedType;
import com.tasukarte.hospital.entity.HospitalBedTypeId;

public interface HospitalBedTypeRepository
        extends JpaRepository<HospitalBedType, HospitalBedTypeId> {

    List<HospitalBedType> findByHospitalHospitalId(Integer hospitalId);
}
