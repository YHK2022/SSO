package tz.go.uaa.application.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import tz.go.uaa.application.enums.AppModule;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import org.hibernate.type.SqlTypes;

import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "permissions")
@SQLDelete(sql = "UPDATE permissions SET deleted = TRUE, active = FALSE, deleted_at = NOW() WHERE id = ?")
@SQLRestriction("deleted = FALSE")
public class Permission extends BaseEntity {

	@Column(unique = true, nullable = false)
	private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "module", nullable = false, columnDefinition = "VARCHAR(255)")
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
	private AppModule appModule;

	@Column(name = "display_name", nullable = false, columnDefinition = "VARCHAR(255)")
	private String displayName;

    @Column(name = "super_admin_only", columnDefinition = "boolean default false")
    private boolean superAdminOnly = false;

	@ManyToMany(mappedBy = "permissions")
	@JsonIgnore
	private List<Role> roles = new ArrayList<>();

	public Permission(String name, String displayName, AppModule module) {
		this.name = name;
		this.displayName = displayName;
		this.appModule = module;
	}

    public Permission(String name, String displayName, AppModule module, boolean superAdminOnly) {
        this.name = name;
        this.displayName = displayName;
        this.appModule = module;
        this.superAdminOnly = superAdminOnly;
    }

}
