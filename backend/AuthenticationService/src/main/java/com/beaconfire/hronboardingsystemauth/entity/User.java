package com.beaconfire.hronboardingsystemauth.entity;

import lombok.*;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "User")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Long userId;
    @Column(unique = true)
    private String username;
    private String password;
    @Column(unique = true)
    private String email;
    @Column(name = "create_date")
    private LocalDateTime createDate;
    @Column(name = "last_modification_date")
    private LocalDateTime lastModificationDate;
    @Column(name = "active_flag")
    private Boolean activeFlag;
}
