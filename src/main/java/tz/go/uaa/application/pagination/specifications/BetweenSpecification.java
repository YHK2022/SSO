package tz.go.uaa.application.pagination.specifications;

import tz.go.uaa.application.pagination.PageableRootPath;
import tz.go.uaa.application.pagination.PageableUtils;
import jakarta.persistence.criteria.Path;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;


@Component
public class BetweenSpecification<T> {

    public Specification<T> get(String fieldName, Object fieldValue, Object fieldValue2) {
        PageableRootPath<T> pageableRootPath = new PageableRootPath<>();

        return (root, query, criteriaBuilder) -> {

            Path<?> path = pageableRootPath.getPathWithDbJoin(root, fieldName, false);
            Class<?> pathClass = pageableRootPath.getPathWithDbJoin(root, fieldName, false).getJavaType();

            if (pathClass.equals(Long.class)) {
                return criteriaBuilder.between(path.as(Long.class), (Long) fieldValue, (Long) fieldValue2);
            } else if (pathClass.equals(Double.class)) {
                return criteriaBuilder.between(path.as(Double.class), (Double) fieldValue, (Double) fieldValue2);
            } else if (pathClass.equals(Integer.class)) {
                return criteriaBuilder.between(path.as(Integer.class), (Integer) fieldValue, (Integer) fieldValue2);
            } else if (pathClass.equals(BigDecimal.class)) {
                return criteriaBuilder.between(path.as(BigDecimal.class), (BigDecimal) fieldValue, (BigDecimal) fieldValue2);
            } else if (pathClass.equals(LocalDate.class)) {
                LocalDate startDate = PageableUtils.parseToLocalDate(fieldValue.toString());
                LocalDate endDate = PageableUtils.parseToLocalDate(fieldValue2.toString());
                return criteriaBuilder.between(path.as(LocalDate.class), startDate, endDate);
            } else if (pathClass.equals(LocalDateTime.class)) {
                LocalDateTime startDate = PageableUtils.parseDate(fieldValue + " 00:00:00.0");
                LocalDateTime endDate = PageableUtils.parseDate(fieldValue2 + " 23:59:00.0");
                return criteriaBuilder.between(path.as(LocalDateTime.class), startDate, endDate);
            } else {
                return criteriaBuilder.between(path.as(String.class), (String) fieldValue, (String) fieldValue2);
            }
        };
    }

}
