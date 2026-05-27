package com.tola.rupp.kh.store.SkinCareStore.common.entity;


import com.tola.rupp.kh.store.SkinCareStore.common.enums.UserStatus;
import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "tbl_users")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "user_id")
    private UUID id;

    @Column(nullable = false, unique = true,length = 50)
    private String email;

    @Column(nullable = false, unique = true,length = 50)
    private String phoneNumber;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false,length = 40)
    private String firstName;

    @Column(nullable = false,length = 40)
    private String lastName;

    @Column(nullable = false,length = 40)
    private String gender;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserStatus status = UserStatus.ACTIVE;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "tbl_user_roles",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    private Set<Role> roles = new HashSet<>();
}
