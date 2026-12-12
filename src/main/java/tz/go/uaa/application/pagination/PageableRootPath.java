package tz.go.uaa.application.pagination;

import jakarta.persistence.criteria.From;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Root;
import org.springframework.stereotype.Component;

@Component
public class PageableRootPath<T> {

    public Path<T> getPath(Root<T> root, String attributeName) {
        Path<T> path = root;
        if (attributeName.split("\\.").length > 0) {
            for (String part : attributeName.split("\\.")) {
                path = path.get(part);
            }
        } else {
            path = path.get(attributeName);
        }
        return path;
    }

    public <T> Path<?> getPathWithDbJoin(Root<T> root, String fieldPath, boolean useLeftJoin) {
        String[] parts = fieldPath.split("\\.");
        Path<?> path = root;
        From<?, ?> from = root;

        for (int i = 0; i < parts.length; i++) {
            String part = parts[i];

            // If it's not the last part → join
            if (i < parts.length - 1) {
                from = from.join(part, useLeftJoin ? JoinType.LEFT : JoinType.INNER);
                path = from;
            } else {
                // Last part → resolve final field
                path = from.get(part);
            }
        }
        return path;
    }
}
