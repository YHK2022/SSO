package tz.go.uaa.application.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonSetter;
import io.leangen.graphql.annotations.GraphQLIgnore;
import io.leangen.graphql.annotations.GraphQLQuery;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.Generated;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.generator.EventType;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.UUID;

@MappedSuperclass
@Setter
@Getter
@NoArgsConstructor
public class MinBaseEntity implements Serializable {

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

	@CreationTimestamp
	@JsonIgnore
    @GraphQLQuery(name = "createdAt", description = "Entity Record created at")
    @Column(name = "created_at", updatable = false, columnDefinition = "timestamp default now()")
    private LocalDateTime createdAt;

	@UpdateTimestamp
	@JsonIgnore
    @GraphQLQuery(name = "updatedAt", description = "Entity Record updated at")
	private LocalDateTime updatedAt;

	@Column(columnDefinition = "boolean default true")
    @GraphQLQuery(name = "active", description = "Entity record is active")
	private boolean active = true;

	@Column(columnDefinition = "boolean default false")
    @GraphQLIgnore
	private boolean deleted;

    @JsonIgnore
    @GraphQLQuery(name = "deletedAt", description = "Entity Record deleted at")
    private LocalDateTime deletedAt;
}