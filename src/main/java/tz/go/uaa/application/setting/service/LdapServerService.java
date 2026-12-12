package tz.go.uaa.application.setting.service;

import tz.go.uaa.application.setting.dto.LdapServerDto;
import tz.go.uaa.application.entity.LdapServer;
import tz.go.uaa.application.pagination.PageableParam;
import tz.go.uaa.application.response.Response;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

@Service
public interface LdapServerService {

    Response<LdapServer> save(LdapServerDto ldapServerDto);

    Response<LdapServer> findByUid(String uid);

    Response<Page<LdapServer>> getAll(PageableParam pageableParam);

    Response<LdapServer> delete(String uid);

    void seedLdapServers();
}