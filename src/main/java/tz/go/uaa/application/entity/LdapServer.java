package tz.go.uaa.application.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.leangen.graphql.annotations.GraphQLIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import java.io.Serializable;

@Entity
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "ldap_servers")
@SQLDelete(sql = "UPDATE ldap_servers SET deleted = TRUE, active = FALSE, deleted_at = NOW() WHERE id = ?")
@SQLRestriction("deleted = FALSE")
public class LdapServer extends BaseEntity implements Serializable {

    @Column(name = "name", nullable = false, unique = true)
    private String name;

    @Column(name = "root_dn", nullable = false)
    private String rootDn;

    @Column(name = "base_dn", nullable = false)
    private String baseDn;

    @Column(name = "url", nullable = false, unique = true)
    private String url;

    @Column(name = "user_dn", nullable = false)
    private String userDn;

    @GraphQLIgnore
    @JsonIgnore
    @Column(name = "user_pass", nullable = false)
    private String userPass;

    @Column(name = "user_search_base", nullable = false)
    private String userSearchBase;

    @Column(name = "user_search_filter", nullable = false)
    private String userSearchFilter;

    @Column(name = "anonymous")
    private Boolean anonymous = false;

    public LdapServer(String name,String url, String baseDn, String rootDn, String userDn, String userPass, Boolean anonymous,
                      String userSearchBase, String userSearchFilter) {
        this.name=name;
        this.url = url;
        this.baseDn = baseDn;
        this.rootDn = rootDn;
        this.userDn = userDn;
        this.userPass = userPass;
        this.anonymous = anonymous;
        this.userSearchBase = userSearchBase;
        this.userSearchFilter = userSearchFilter;
    }
}