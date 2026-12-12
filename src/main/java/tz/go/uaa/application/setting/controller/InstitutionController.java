package tz.go.uaa.application.setting.controller;

import tz.go.uaa.application.setting.dto.InstitutionDto;
import tz.go.uaa.application.entity.Institution;
import tz.go.uaa.application.pagination.PageableParam;
import tz.go.uaa.application.response.Response;
import tz.go.uaa.application.setting.service.InstitutionService;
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
public class InstitutionController {

    private final InstitutionService institutionService;

    @PreAuthorize("hasRole('ROLE_INSTITUTION_CREATE')")
    @GraphQLMutation(name = "saveInstitution", description = "PERMISSION=ROLE_INSTITUTION_CREATE")
    public Response<Institution> saveInstitution(@GraphQLArgument(name = "institutionDto") InstitutionDto institutionDto) {
        return institutionService.save(institutionDto);
    }

    @PreAuthorize("hasAnyRole('ROLE_INSTITUTION_LIST', 'ROLE_INSTITUTION_CREATE')")
    @GraphQLQuery(name = "getInstitutions", description = "permission=['ROLE_INSTITUTION_LIST']")
    public Response<Page<Institution>> getInstitutions(
            @GraphQLArgument(name = "pageableParam") PageableParam pageableParam) {
        return institutionService.fetchAll(pageableParam);
    }

    @PreAuthorize("hasAnyRole('ROLE_INSTITUTION_VIEW', 'ROLE_INSTITUTION_LIST', 'ROLE_INSTITUTION_CREATE')")
    @GraphQLQuery(name = "findInstitutionByUid", description = "permission=['ROLE_INSTITUTION_VIEW']")
    public Response<Institution> findInstitutionByUid(@GraphQLArgument(name = "uid") String uid) {
        return institutionService.findByUid(uid);
    }

    @PreAuthorize("hasRole('ROLE_INSTITUTION_DELETE')")
    @GraphQLMutation(name = "deleteInstitution", description = "PERMISSION=ROLE_INSTITUTION_DELETE")
    public Response<Institution> deleteInstitution(@GraphQLArgument(name = "uid") String uid) {
        return institutionService.delete(uid);
    }
}