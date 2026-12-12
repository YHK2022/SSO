package tz.go.uaa.application.pagination.specifications;

import tz.go.uaa.application.pagination.PageableRootPath;
import jakarta.persistence.criteria.Path;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Component
public class GreaterThanOrEqualSpecification<T> {

    public Specification<T> get(String fieldName, String fieldValue) {
        PageableRootPath<T> pageableRootPath = new PageableRootPath<>();

        return (root, query, criteriaBuilder) -> {

            Path<?> path = pageableRootPath.getPathWithDbJoin(root, fieldName, false);
            Class<?> pathClass = pageableRootPath.getPathWithDbJoin(root, fieldName, false).getJavaType();

            if (pathClass.equals(Long.class)) {
                return criteriaBuilder.greaterThanOrEqualTo(path.as(Long.class), Long.valueOf(fieldValue));
            } else if (pathClass.equals(Double.class)) {
                return criteriaBuilder.greaterThanOrEqualTo(path.as(Double.class), Double.valueOf(fieldValue));
            } else if (pathClass.equals(Integer.class)) {
                return criteriaBuilder.greaterThanOrEqualTo(path.as(Integer.class), Integer.valueOf(fieldValue));
            } else if (pathClass.equals(Boolean.class)) {
                return criteriaBuilder.greaterThanOrEqualTo(path.as(Boolean.class), Boolean.valueOf(fieldValue));
            } else if (pathClass.equals(String.class)) {
                return criteriaBuilder.greaterThanOrEqualTo(path.as(String.class), fieldValue);
            } else {
                return criteriaBuilder.greaterThanOrEqualTo(path.as(String.class), fieldValue);
            }
        };
    }

    public Specification<T> get(String fieldName, LocalDate fieldValue) {
        PageableRootPath<T> pageableRootPath = new PageableRootPath<>();
        return (root, query, criteriaBuilder) -> {
            Path<?> path = pageableRootPath.getPathWithDbJoin(root, fieldName, false);
            return criteriaBuilder.greaterThanOrEqualTo(path.as(LocalDate.class), fieldValue);
        };
    }

    public Specification<T> get(String fieldName, LocalDateTime fieldValue) {
        PageableRootPath<T> pageableRootPath = new PageableRootPath<>();
        return (root, query, criteriaBuilder) -> {
            Path<?> path = pageableRootPath.getPathWithDbJoin(root, fieldName, false);
            return criteriaBuilder.greaterThanOrEqualTo(path.as(LocalDateTime.class), fieldValue);
        };
    }
}
