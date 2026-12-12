package tz.go.uaa.application.config;


import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class DBDuplicateCheck {

    private final EntityManager entityManager;

    @Transactional
    public <T> boolean duplicatesUsingAndOperator(String tableName, Map<String, Object> fieldsToCheck, Long id) {
        return this.duplicatesUsingBothOperators(tableName, fieldsToCheck, new HashMap<>(), id);
    }

    @Transactional
    public <T> boolean duplicatesUsingOrOperators(String tableName, Map<String, Object> fieldsJoinWithOr, Long id) {
        return this.duplicatesUsingBothOperators(tableName, new HashMap<>(), fieldsJoinWithOr, id);
    }

    @Transactional
    public <T> boolean duplicatesUsingBothOperators(String tableName, Map<String, Object> fieldsJoinWithAnd, Map<String, Object> fieldsJoinWithOr, Long id) {
        StringBuilder queryBuilder = new StringBuilder("SELECT COUNT(e) FROM " + tableName + " e WHERE ");

        boolean orOperatorPresent = fieldsJoinWithOr != null && !fieldsJoinWithOr.isEmpty();
        // Start with OR operators
        if (orOperatorPresent) {
            queryBuilder.append("(");
            fieldsJoinWithOr.forEach((field, value) -> {
                if (value instanceof String)
                    queryBuilder.append("LOWER(e.").append(field).append(") = LOWER(:").append(field).append(") OR ");
                else
                    queryBuilder.append("e.").append(field).append(" = :").append(field).append(" OR ");
            });
            queryBuilder.setLength(queryBuilder.length() - 4);
            queryBuilder.append(")");
        }

        // Remove the last 'AND' if fields to JoinWithOr is/are null
        if (fieldsJoinWithAnd != null && !fieldsJoinWithAnd.isEmpty()) {
            queryBuilder.append(orOperatorPresent ? " OR (" : "(");
            fieldsJoinWithAnd.forEach((field, value) -> {
                if (value instanceof String)
                    queryBuilder.append("LOWER(e.").append(field).append(") = LOWER(:").append(field).append(") AND ");
                else
                    queryBuilder.append("e.").append(field).append(" = :").append(field).append(" AND ");
            });
            queryBuilder.setLength(queryBuilder.length() - 5);
            queryBuilder.append(")");
        }

        // For update scenario, exclude the current entity
        if (id != null)
            queryBuilder.append(" AND e.id != :id");
        log.info("DuplicateCheck Query : {}", queryBuilder);

        Query query = entityManager.createQuery(queryBuilder.toString());
        fieldsJoinWithAnd.forEach((field, value) -> {
            if (value instanceof String)
                query.setParameter(field, ((String) value).toLowerCase());
            else
                query.setParameter(field, value);
        });
        if (fieldsJoinWithOr != null) {
            fieldsJoinWithOr.forEach((field, value) -> {
                if (value instanceof String)
                    query.setParameter(field, ((String) value).toLowerCase());
                else
                    query.setParameter(field, value);
            });
        }

        if (id != null)
            query.setParameter("id", id);

        return (Long) query.getSingleResult() > 0;
    }

}
