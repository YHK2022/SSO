package tz.go.uaa.application.pagination.specifications;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Root;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;

import java.util.ArrayList;
import java.util.List;

@Component
public class GroupBySpecification<T> {

    public Specification<T> get(String[] fieldNames) {
        Assert.notNull(fieldNames, "Field columns must not be null");
        Assert.isTrue(fieldNames.length > 0, "At least one field name must be provided");

        return (Root<T> root, CriteriaQuery<?> query, CriteriaBuilder criteriaBuilder) -> {
            List<Expression<?>> groupByExpressions = new ArrayList<>();
            for (String fieldName : fieldNames) {
                groupByExpressions.add(root.get(fieldName));
            }

            query.groupBy(groupByExpressions);

            return null;
        };
    }

}
