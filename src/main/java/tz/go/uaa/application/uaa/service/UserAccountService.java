package tz.go.uaa.application.uaa.service;


import tz.go.uaa.application.uaa.dto.ForgotPasswordRequest;
import tz.go.uaa.application.uaa.dto.ResetPasswordRequest;
import tz.go.uaa.application.uaa.dto.UpdatePasswordRequest;
import tz.go.uaa.application.uaa.dto.UserAccountDto;
import tz.go.uaa.application.entity.UserAccount;
import tz.go.uaa.application.pagination.PageableParam;
import tz.go.uaa.application.response.Response;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.Optional;

public interface UserAccountService {

    Response<UserAccount> createUserAccount(UserAccountDto dto);

    Response<Page<UserAccount>> fetchAll(String institutionUid, PageableParam pageableParam);

    Response<UserAccount> findUserAccount(String uid);

    Response<UserAccount> assignRoleToUser(String userUid, List<String> roleUids);

    Response<UserAccount> delete(String uid);

    Optional<UserAccount> findByUsername(String username);

    void updatePassword(UserAccount UserAccount, String newRawPassword);

    boolean changePassword(String username, String oldRawPassword, String newRawPassword);

    Response<UserAccount> getMyDetails();

    void lockUser(UserAccount user, int maxAttempts, int lockDurationMinutes);

    void resetLoginAttemptCount(UserAccount user);

    Response<Boolean> changeMyPassword(UpdatePasswordRequest dto);

    Response<UserAccount> lockUnlockUser(String userUid);

    Response<UserAccount> activateDeactivateUser(String userUid);

    Response<String> forgotPasswordRequest(ForgotPasswordRequest request);

    Response<Boolean> resetPassword(ResetPasswordRequest request);

}