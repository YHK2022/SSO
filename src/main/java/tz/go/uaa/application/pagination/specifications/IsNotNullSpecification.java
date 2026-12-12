package tz.go.uaa.application.pagination.specifications;

import tz.go.uaa.application.pagination.PageableRootPath;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

@Component
public class IsNotNullSpecification<T> {

    public Specification<T> get(String fieldName) {
        PageableRootPath<T> pageableRootPath = new PageableRootPath<>();
        return (root, query, criteriaBuilder) -> criteriaBuilder.isNotNull(pageableRootPath.getPathWithDbJoin(root,fieldName, false));
    }
}
