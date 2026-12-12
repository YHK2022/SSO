package tz.go.uaa.application.entity;

import com.fasterxml.jackson.annotation.JsonSetter;
import tz.go.uaa.application.enums.AppModule;
import tz.go.uaa.application.enums.AuditAction;
import io.leangen.graphql.annotations.GraphQLQuery;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.Generated;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.generator.EventType;
import org.hibernate.type.SqlTypes;
import org.springframework.data.annotation.CreatedBy;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.UUID;

@Setter
@Getter
@Entity
@Table(name = "audits", schema = "audit")
public class AuditTrail implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JsonSetter
    @GraphQLQuery(name = "id", description = "Entity ID")
    private Long id;

    @Column(name = "uid", columnDefinition = "uuid default uuid7()", insertable = false, updatable = false, unique = true)
    @GraphQLQuery(name = "uid", description = "Entity UUID")
    @Generated(event =  EventType.INSERT)
    private UUID uid;

    @Enumerated(EnumType.STRING)
    @Column(name = "module", nullable = false, columnDefinition = "VARCHAR(255)")
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    private AppModule module;

    @Column(name = "content", columnDefinition="TEXT")
    private String content;

    @Column(name = "title")
    private String title;

    @Column(name = "username", nullable=false)
    private String username;

    private String ipAddress;

    @Column(columnDefinition = "text")
    private String userAgent;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "VARCHAR(255)")
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    private AuditAction action;

    @Column(name = "institution_id")
    private Long institutionId;

    @CreationTimestamp
    @GraphQLQuery(name = "createdAt")
    private LocalDateTime createdAt;

    @CreatedBy
    private Long createdBy;

    public AuditTrail() {

    }
}