package com.datalabel.entity;

import com.datalabel.enums.RoleEnum;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import javax.persistence.*;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "sys_user")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "username", unique = true, nullable = false, length = 64)
    private String username;

    @Column(name = "password", nullable = false, length = 128)
    private String password;

    @Column(name = "real_name", length = 64)
    private String realName;

    @Column(name = "email", length = 128)
    private String email;

    @Column(name = "phone", length = 32)
    private String phone;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 32)
    private RoleEnum role;

    @Column(name = "avatar", length = 512)
    private String avatar;

    @Column(name = "credit_score", nullable = false)
    private Integer creditScore = 100;

    @Column(name = "status", nullable = false)
    private Integer status = 1;

    @Column(name = "skills", length = 512)
    private String skills;

    @Column(name = "experience_level")
    private Integer experienceLevel;

    @Column(name = "total_task_count")
    private Integer totalTaskCount = 0;

    @Column(name = "avg_accuracy")
    private Double avgAccuracy = 0.0;

    @CreationTimestamp
    @Column(name = "create_time", nullable = false, updatable = false)
    private LocalDateTime createTime;

    @UpdateTimestamp
    @Column(name = "update_time", nullable = false)
    private LocalDateTime updateTime;
}
