package com.datalabel.repository;

import com.datalabel.entity.Complaint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ComplaintRepository extends JpaRepository<Complaint, Long>, JpaSpecificationExecutor<Complaint> {

    List<Complaint> findByProjectId(Long projectId);

    List<Complaint> findByComplainantId(Long complainantId);

    List<Complaint> findByRespondentId(Long respondentId);

    List<Complaint> findByStatus(Integer status);
}
