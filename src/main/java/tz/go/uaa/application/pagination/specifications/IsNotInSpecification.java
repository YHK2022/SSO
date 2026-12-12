package tz.go.uaa.application.pagination.specifications;

import tz.go.uaa.application.pagination.PageableRootPath;
import jakarta.persistence.criteria.Path;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class IsNotInSpecification<T> {

    public Specification<T> get(String fieldName, List<?> fieldValues) {
        PageableRootPath<T> pageableRootPath = new PageableRootPath<>();

        return (root, query, criteriaBuilder) -> {
            Path<?> path = pageableRootPath.getPathWithDbJoin(root, fieldName, false);
            return criteriaBuilder.not(path.in(fieldValues));
        };
    }
}
