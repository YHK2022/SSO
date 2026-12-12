package tz.go.uaa.application.setting.controller;

import tz.go.uaa.application.setting.dto.LdapServerDto;
import tz.go.uaa.application.entity.LdapServer;
import tz.go.uaa.application.pagination.PageableParam;
import tz.go.uaa.application.response.Response;
import tz.go.uaa.application.setting.service.LdapServerService;
import io.leangen.graphql.annotations.GraphQLArgument;
import io.leangen.graphql.annotations.GraphQLMutation;
import io.leangen.graphql.annotations.GraphQLQuery;
import io.leangen.graphql.spqr.spring.annotations.GraphQLApi;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

@Service
@GraphQLApi
@RequiredArgsConstructor
public class LdapServerController {

    private final LdapServerService ldapServerService;

    @PreAuthorize("hasRole('ROLE_LDAP_SERVER_CREATE')")
    @GraphQLMutation(name = "saveLdapServer", description = "PERMISSION=ROLE_LDAP_SERVER_CREATE")
    public Response<LdapServer> saveLdapServer(@GraphQLArgument(name = "ldapServerDto") LdapServerDto ldapServerDto) {
        return ldapServerService.save(ldapServerDto);
    }

    @PreAuthorize("hasAnyRole('ROLE_LDAP_SERVER_VIEW', 'ROLE_LDAP_SERVER_CREATE')")
    @GraphQLQuery(name = "getLdapServers", description = "permission=['ROLE_LDAP_SERVER_VIEW']")
    public Response<Page<LdapServer>> getLdapServers(@GraphQLArgument(name = "pageableParam") PageableParam pageableParam) {
        return ldapServerService.getAll(pageableParam);
    }

    @PreAuthorize("hasAnyRole('ROLE_LDAP_SERVER_VIEW', 'ROLE_LDAP_SERVER_LIST', 'ROLE_LDAP_SERVER_CREATE')")
    @GraphQLQuery(name = "findLdapServerByUid", description = "permission=['ROLE_LDAP_SERVER_VIEW']")
    public Response<LdapServer> findLdapServerByUid(@GraphQLArgument(name = "uid") String uid) {
        return ldapServerService.findByUid(uid);
    }

    @PreAuthorize("hasRole('ROLE_LDAP_SERVER_DELETE')")
    @GraphQLMutation(name = "deleteLdapServer", description = "PERMISSION=ROLE_LDAP_SERVER_DELETE")
    public Response<LdapServer> deleteLdapServer(@GraphQLArgument(name = "uid") String uid) {
        return ldapServerService.delete(uid);
    }

}