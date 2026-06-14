package com.datalabel.service;

import com.datalabel.dto.ComplaintCreateDTO;
import com.datalabel.dto.PageQueryDTO;
import com.datalabel.vo.ComplaintVO;
import org.springframework.data.domain.Page;

import java.util.List;

public interface ComplaintService {

    Page<ComplaintVO> listComplaints(PageQueryDTO dto, Integer status);

    ComplaintVO createComplaint(ComplaintCreateDTO dto);

    ComplaintVO handleComplaint(Long id, String handleResult, Boolean uphold);

    List<ComplaintVO> getMyComplaints();
}
