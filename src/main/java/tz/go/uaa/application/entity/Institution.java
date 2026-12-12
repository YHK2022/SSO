package tz.go.uaa.application.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import tz.go.uaa.application.enums.AuthenticationType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import org.hibernate.type.SqlTypes;

import java.io.Serializable;

@Entity
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(name = "institutions")
@SQLDelete(sql = "UPDATE institutions SET deleted = TRUE, active = FALSE, deleted_at = NOW() WHERE id = ?")
@SQLRestriction("deleted = FALSE")
public class Institution extends BaseEntity implements Serializable {

    @Column(name = "vote_code", nullable = false, unique = true, length = 10)
    private String voteCode;

    @Column(name = "logo")
    private String logo;

    @Column(name = "name", nullable = false, unique = true)
    private String name;

    @Column(name = "short_form", nullable = false, unique = true, length = 10)
    private String shortForm;

    @Column(name = "emails", nullable = false)
    private String email;

    @Column(name = "default_institution", nullable = false)
    private boolean defaultInstitution = false;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "VARCHAR(20) default 'Database'")
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @JsonIgnore
    private AuthenticationType authenticationType;

    @ManyToOne
    @JoinColumn(name = "ldap_server_id", referencedColumnName = "id")
    private LdapServer ldapServer;

}