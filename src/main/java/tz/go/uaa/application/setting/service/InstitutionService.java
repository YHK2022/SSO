package tz.go.uaa.application.setting.service;

import tz.go.uaa.application.setting.dto.InstitutionDto;
import tz.go.uaa.application.entity.Institution;
import tz.go.uaa.application.pagination.PageableParam;
import tz.go.uaa.application.response.Response;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

@Service
public interface InstitutionService {

    Response<Institution> save(InstitutionDto institutionDto);

    Response<Institution> findByUid(String uid);

    Response<Page<Institution>> fetchAll(PageableParam pageableParam);

    Response<Institution> delete(String uid);
}