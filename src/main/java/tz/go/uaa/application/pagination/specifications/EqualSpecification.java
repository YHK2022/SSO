package tz.go.uaa.application.pagination.specifications;

import tz.go.uaa.application.pagination.PageableRootPath;
import jakarta.persistence.criteria.Path;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;


@Component
public class EqualSpecification<T> {

    public Specification<T> get(String fieldName, Object fieldValue) {
        PageableRootPath<T> pageableRootPath = new PageableRootPath<>();

        return (root, query, criteriaBuilder) -> {

            Path<?> path = pageableRootPath.getPathWithDbJoin(root, fieldName, false);
            Class<?> pathClass = pageableRootPath.getPathWithDbJoin(root, fieldName, false).getJavaType();
            if (pathClass.equals(Long.class))
                return criteriaBuilder.equal(path.as(Long.class), Long.valueOf(fieldValue.toString()));

            else if (pathClass.equals(Double.class))
                return criteriaBuilder.equal(path.as(Double.class), Double.valueOf(fieldValue.toString()));

            else if (pathClass.equals(Integer.class))
                return criteriaBuilder.equal(path.as(Integer.class), Integer.valueOf(fieldValue.toString()));

            else if (pathClass.equals(Boolean.class))
                return criteriaBuilder.equal(path.as(Boolean.class), Boolean.valueOf(fieldValue.toString()));

            else if (pathClass.equals(String.class))
                return criteriaBuilder.equal(path.as(String.class), fieldValue.toString());

            else if (pathClass.isEnum())
                return criteriaBuilder.equal(path.as(String.class), fieldValue.toString());

            else return criteriaBuilder.equal(path, fieldValue);
        };
    }

}
