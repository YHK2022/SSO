package tz.go.uaa.application.uaa.controller;

import tz.go.uaa.application.uaa.dto.UpdatePasswordRequest;
import tz.go.uaa.application.uaa.dto.UserAccountDto;
import tz.go.uaa.application.entity.UserAccount;
import tz.go.uaa.application.pagination.PageableParam;
import tz.go.uaa.application.response.Response;
import tz.go.uaa.application.uaa.service.UserAccountService;
import io.leangen.graphql.annotations.GraphQLArgument;
import io.leangen.graphql.annotations.GraphQLMutation;
import io.leangen.graphql.annotations.GraphQLQuery;
import io.leangen.graphql.spqr.spring.annotations.GraphQLApi;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@GraphQLApi
@RequiredArgsConstructor
public class UserController {

    private final UserAccountService userAccountService;

    @PreAuthorize("hasAnyRole('ROLE_USER_LIST', 'ROLE_USER_MANAGE')")
    @GraphQLQuery(name = "getUserAccounts", description = "security['ROLE_USER_LIST, ROLE_USER_MANAGE']")
    public Response<Page<UserAccount>> fetchAll(@GraphQLArgument(name = "institutionUid", description = "Optional for super-admin only") String institutionUid,
                                                @GraphQLArgument(name = "pageableParam") PageableParam pageableParam) {
        return userAccountService.fetchAll(institutionUid, pageableParam);
    }

    @PreAuthorize("hasAnyRole('ROLE_USER_LISTS', 'ROLE_USER_MANAGE', 'ROLE_USER_VIEW')")
    @GraphQLQuery(name = "getUserAccountByUid", description = "security['ROLE_USER_LISTS, ROLE_USER_MANAGE, ROLE_USER_VIEW']")
    public Response<UserAccount> getUserAccountByUid(@GraphQLArgument(name = "userUid") String userUid) {
        return userAccountService.findUserAccount(userUid);
    }

    @GraphQLQuery(name = "myDetails", description = "Get Current Authenticated user details")
    public Response<UserAccount> getMyDetail() {
        return userAccountService.getMyDetails();
    }

    @GraphQLMutation(name = "changeMyPassword", description = "Get Current Authenticated user details")
    public Response<Boolean> changeMyPassword(@GraphQLArgument(name = "updatePasswordDto") UpdatePasswordRequest dto) {
        return userAccountService.changeMyPassword(dto);
    }

    @PreAuthorize("hasAnyRole('ROLE_USER_CREATE')")
    @GraphQLMutation(name = "saveUserAccount", description = "security['ROLE_USER_CREATE']")
    public Response<UserAccount> save(@GraphQLArgument(name = "userAccountDto") UserAccountDto dto) {
        return userAccountService.createUserAccount(dto);
    }

    @PreAuthorize("hasAnyRole('ROLE_USER_MANAGE')")
    @GraphQLMutation(name = "assignRoleToUserAccount", description = "security['ROLE_USER_MANAGE']")
    public Response<UserAccount> assign(@GraphQLArgument(name = "userUid") String userUid,
                                        @GraphQLArgument(name = "roleUidList") List<String> roleUids) {
        return userAccountService.assignRoleToUser(userUid, roleUids);
    }

    @PreAuthorize("hasAnyRole('ROLE_USER_MANAGE')")
    @GraphQLMutation(name = "lockUnlockUserAccount", description = "security['ROLE_USER_MANAGE']")
    public Response<UserAccount> lockUnlockUser(@GraphQLArgument(name = "userUid") String userUid) {
        return userAccountService.lockUnlockUser(userUid);
    }

    @PreAuthorize("hasAnyRole('ROLE_USER_MANAGE')")
    @GraphQLMutation(name = "activateDeactivateUserAccount", description = "security['ROLE_USER_MANAGE']")
    public Response<UserAccount> activateDeactivateUser(@GraphQLArgument(name = "userUid") String userUid) {
        return userAccountService.activateDeactivateUser(userUid);
    }

    @PreAuthorize("hasAnyRole('ROLE_USER_DELETE','ROLE_USER_MANAGE')")
    @GraphQLMutation(name = "deleteUserAccount", description = "security['ROLE_USER_DELETE', 'ROLE_USER_MANAGE']")
    public Response<UserAccount> deleteUserAccount(@GraphQLArgument(name = "userUid") String userUid) {
        return userAccountService.delete(userUid);
    }

}
