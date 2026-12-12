package tz.go.uaa.application.config;

import tz.go.uaa.application.entity.LdapServer;
import tz.go.uaa.application.setting.repository.LdapServerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.ldap.core.LdapTemplate;
import org.springframework.ldap.core.support.LdapContextSource;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
@RequiredArgsConstructor
public class DynamicLdapRegistry {

    private final LdapServerRepository ldapServerRepository;

    // Cache: serverKey → live LdapTemplate
    private final Map<String, LdapTemplate> templateCache = new ConcurrentHashMap<>();

    // -------------------------------------------------------------------------
    // Public API
    // -------------------------------------------------------------------------

    /**
     * Returns a ready-to-use LdapTemplate for the given server key.
     * Builds and caches the instance on first access.
     */
    public LdapTemplate getTemplate(String serverKey) {
        return templateCache.computeIfAbsent(serverKey, this::buildTemplate);
    }

    /**
     * Returns the raw ldapServer for the given server key (for search filters, bases, etc).
     */
    public LdapServer getLdapServer(String serverKey) {
        return ldapServerRepository.findAllByActiveOrderByIdDesc(true).stream()
                .filter(s -> s.getUrl().equalsIgnoreCase(serverKey)).findFirst()
                .orElseThrow(() -> new BadCredentialsException(
                                "No active LDAP server found with url: %s".formatted(serverKey)
                        )
                );
    }

    /**
     * Evicts a single entry from the cache — call this after updating a server's config in DB.
     */
    public void evict(String serverKey) {
        LdapTemplate removed = templateCache.remove(serverKey);
        if (removed != null)
            destroyContextSource(removed);
    }

    /**
     * Evicts all cached entries — call this after bulk config changes.
     */
    public void evictAll() {
        templateCache.forEach((_, template) -> destroyContextSource(template));
        templateCache.clear();
    }

    // -------------------------------------------------------------------------
    // Internal
    // -------------------------------------------------------------------------
    private LdapTemplate buildTemplate(String serverKey) {
        LdapServer cfg = ldapServerRepository.findAllByActiveOrderByIdDesc(true).stream()
                .filter(s -> s.getUrl().equalsIgnoreCase(serverKey)).findFirst()
                .orElseThrow(() -> new BadCredentialsException(
                        "No active LDAP server config found for key: %s".formatted(serverKey)
                        )
                );

        LdapContextSource source = new LdapContextSource();
        source.setUrl(cfg.getUrl());
        source.setBase(cfg.getBaseDn());
        source.setUserDn(cfg.getUserDn());
        // decrypt here if stored encrypted
        source.setPassword(cfg.getUserPass());
        source.setPooled(true);
        // mandatory
        source.afterPropertiesSet();

        LdapTemplate template = new LdapTemplate(source);
        // required for AD
        template.setIgnorePartialResultException(true);
        return template;
    }

    private void destroyContextSource(LdapTemplate template) {
        try {
            Object source = template.getContextSource();
            if (source instanceof DisposableBean disposable) {
                disposable.destroy();   // closes pooled connections cleanly
            }
        } catch (Exception ignored) {
        }
    }
}