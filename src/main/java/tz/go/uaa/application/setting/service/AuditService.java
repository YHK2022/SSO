package tz.go.uaa.application.setting.service;

import tz.go.uaa.application.enums.AppModule;
import tz.go.uaa.application.enums.AuditAction;

public interface AuditService {

    void saveAudit(AppModule appModule, AuditAction action, String title, String content);

}