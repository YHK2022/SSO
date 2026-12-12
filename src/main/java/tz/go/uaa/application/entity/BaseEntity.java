package tz.go.uaa.application.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonSetter;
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
public class BaseEntity implements Serializable {

	@Serial
    private static final long serialVersionUID = 1L;
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@JsonSetter
	private Long id;

    @Column(name = "uid", columnDefinition = "uuid default uuid7()", insertable = false, updatable = false, unique = true)
    @Generated(event =  EventType.INSERT)
	private UUID uid;

	@CreationTimestamp
	@JsonIgnore
    @Column(name = "created_at", updatable = false, columnDefinition = "timestamp default now()")
    private LocalDateTime createdAt;

	@UpdateTimestamp
	@JsonIgnore
	private LocalDateTime updatedAt;

	private Long createdBy;
	
	private Long updatedBy;

	@Column(columnDefinition = "boolean default true")
	private boolean active = true;

    private Long activatedBy;

    @JsonIgnore
    private LocalDateTime activatedAt;

	@Column(columnDefinition = "boolean default false")
	private boolean deleted;

    private Long deletedBy;

    @JsonIgnore
    private LocalDateTime deletedAt;

}