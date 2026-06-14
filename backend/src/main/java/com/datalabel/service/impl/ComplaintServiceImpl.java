package com.datalabel.service.impl;

import com.datalabel.common.ResultCode;
import com.datalabel.dto.ComplaintCreateDTO;
import com.datalabel.dto.PageQueryDTO;
import com.datalabel.entity.Complaint;
import com.datalabel.entity.Project;
import com.datalabel.entity.User;
import com.datalabel.enums.MessageTypeEnum;
import com.datalabel.exception.BusinessException;
import com.datalabel.repository.ComplaintRepository;
import com.datalabel.repository.UserRepository;
import com.datalabel.service.ComplaintService;
import com.datalabel.service.NotificationService;
import com.datalabel.service.ProjectService;
import com.datalabel.service.UserService;
import com.datalabel.vo.ComplaintVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import javax.persistence.criteria.Predicate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ComplaintServiceImpl implements ComplaintService {

    private static final int COMPLAINT_PENDING = 0;
    private static final int COMPLAINT_RESOLVED = 1;

    @Autowired
    private ComplaintRepository complaintRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private ProjectService projectService;

    @Autowired
    private NotificationService notificationService;

    @Override
    public Page<ComplaintVO> listComplaints(PageQueryDTO dto, Integer status) {
        Pageable pageable = PageRequest.of(
                dto.getPageNum() - 1,
                dto.getPageSize(),
                Sort.by(Sort.Direction.DESC, "createTime")
        );

        Specification<Complaint> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (status != null) {
                predicates.add(criteriaBuilder.equal(root.get("status"), status));
            }

            if (StringUtils.hasText(dto.getKeyword())) {
                String keyword = "%" + dto.getKeyword() + "%";
                predicates.add(criteriaBuilder.like(root.get("reason"), keyword));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };

        Page<Complaint> page = complaintRepository.findAll(spec, pageable);
        return page.map(this::convertToVO);
    }

    @Override
    @Transactional
    public ComplaintVO createComplaint(ComplaintCreateDTO dto) {
        if (dto.getProjectId() == null) {
            throw new BusinessException("项目ID不能为空");
        }
        if (dto.getTaskId() == null) {
            throw new BusinessException("任务ID不能为空");
        }
        if (dto.getRespondentId() == null) {
            throw new BusinessException("被投诉人ID不能为空");
        }
        if (!StringUtils.hasText(dto.getReason())) {
            throw new BusinessException("投诉原因不能为空");
        }

        User currentUser = getCurrentUserEntity();

        Complaint complaint = new Complaint();
        complaint.setProjectId(dto.getProjectId());
        complaint.setTaskId(dto.getTaskId());
        complaint.setComplainantId(currentUser.getId());
        complaint.setRespondentId(dto.getRespondentId());
        complaint.setReason(dto.getReason());
        complaint.setStatus(COMPLAINT_PENDING);
        complaint = complaintRepository.save(complaint);

        notificationService.sendNotification(
                dto.getRespondentId(),
                MessageTypeEnum.COMPLAINT,
                "投诉通知",
                "您被投诉了，投诉原因：" + dto.getReason(),
                complaint.getId()
        );

        return convertToVO(complaint);
    }

    @Override
    @Transactional
    public ComplaintVO handleComplaint(Long id, String handleResult, Boolean uphold) {
        Complaint complaint = complaintRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ResultCode.NOT_FOUND));

        if (complaint.getStatus() == COMPLAINT_RESOLVED) {
            throw new BusinessException("该投诉已处理");
        }

        User currentUser = getCurrentUserEntity();
        complaint.setHandlerId(currentUser.getId());
        complaint.setHandleResult(handleResult);
        complaint.setStatus(COMPLAINT_RESOLVED);
        complaint.setHandleTime(LocalDateTime.now());
        complaint = complaintRepository.save(complaint);

        if (Boolean.TRUE.equals(uphold)) {
            userService.updateCreditScore(complaint.getRespondentId(), -5);

            notificationService.sendNotification(
                    complaint.getRespondentId(),
                    MessageTypeEnum.COMPLAINT,
                    "投诉处理结果通知",
                    "您被投诉成立，信用分扣5分。处理结果：" + (handleResult != null ? handleResult : ""),
                    id
            );
            notificationService.sendNotification(
                    complaint.getComplainantId(),
                    MessageTypeEnum.COMPLAINT,
                    "投诉处理结果通知",
                    "您的投诉已成立。处理结果：" + (handleResult != null ? handleResult : ""),
                    id
            );
        } else {
            userService.updateCreditScore(complaint.getComplainantId(), -2);

            notificationService.sendNotification(
                    complaint.getComplainantId(),
                    MessageTypeEnum.COMPLAINT,
                    "投诉处理结果通知",
                    "您的投诉不成立，信用分扣2分。处理结果：" + (handleResult != null ? handleResult : ""),
                    id
            );
            notificationService.sendNotification(
                    complaint.getRespondentId(),
                    MessageTypeEnum.COMPLAINT,
                    "投诉处理结果通知",
                    "针对您的投诉不成立。处理结果：" + (handleResult != null ? handleResult : ""),
                    id
            );
        }

        return convertToVO(complaint);
    }

    @Override
    public List<ComplaintVO> getMyComplaints() {
        User currentUser = getCurrentUserEntity();
        List<Complaint> complainantList = complaintRepository.findByComplainantId(currentUser.getId());
        List<Complaint> respondentList = complaintRepository.findByRespondentId(currentUser.getId());

        List<Complaint> all = new ArrayList<>();
        all.addAll(complainantList);
        all.addAll(respondentList);

        return all.stream()
                .distinct()
                .sorted((a, b) -> b.getCreateTime().compareTo(a.getCreateTime()))
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    private User getCurrentUserEntity() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof User)) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        User principal = (User) authentication.getPrincipal();
        return userRepository.findById(principal.getId())
                .orElseThrow(() -> new BusinessException(ResultCode.USER_NOT_FOUND));
    }

    private ComplaintVO convertToVO(Complaint complaint) {
        ComplaintVO vo = new ComplaintVO();
        BeanUtils.copyProperties(complaint, vo);

        if (complaint.getStatus() != null) {
            vo.setStatusDesc(complaint.getStatus() == COMPLAINT_PENDING ? "待处理" : "已处理");
        }

        if (complaint.getComplainantId() != null) {
            userRepository.findById(complaint.getComplainantId()).ifPresent(u ->
                    vo.setComplainantName(u.getRealName() != null ? u.getRealName() : u.getUsername()));
        }
        if (complaint.getRespondentId() != null) {
            userRepository.findById(complaint.getRespondentId()).ifPresent(u ->
                    vo.setRespondentName(u.getRealName() != null ? u.getRealName() : u.getUsername()));
        }
        if (complaint.getHandlerId() != null) {
            userRepository.findById(complaint.getHandlerId()).ifPresent(u ->
                    vo.setHandlerName(u.getRealName() != null ? u.getRealName() : u.getUsername()));
        }
        if (complaint.getProjectId() != null) {
            try {
                Project project = projectService.getProjectEntityById(complaint.getProjectId());
                vo.setProjectName(project.getName());
            } catch (Exception ignored) {
            }
        }

        return vo;
    }
}
