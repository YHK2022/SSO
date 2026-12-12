package tz.go.uaa.application.pagination;

import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import lombok.val;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;
import tz.go.uaa.application.pagination.specifications.*;
import tz.go.uaa.application.pagination.specifications.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class GenericSpecificationSearch<T> {

    PageableRootPath<T> pageableRootPath = new PageableRootPath<>();

    public Specification<T> getSearchSpecification(Specification<T> combinedSpec, PageableParam pageableParam) {
        if (pageableParam == null || pageableParam.getSearchFields() == null || pageableParam.getSearchFields().isEmpty())
            return combinedSpec;

        PageableParam.SearchCombinationType searchCombinationType = pageableParam.getSearchCombinationType() != null
                ? pageableParam.getSearchCombinationType()
                : PageableParam.SearchCombinationType.Or;
        val searchFieldsDtoList = pageableParam.getSearchFields();

        Specification<T> getSearch = (root, criteriaQuery, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            for (SearchFieldsDto searchFieldsDto : searchFieldsDtoList) {

                Path<?> path = pageableRootPath.getPathWithDbJoin(root, searchFieldsDto.getFieldName(), true);
                Class<?> fieldType = path.getJavaType();

                switch (searchFieldsDto.getSearchType()) {

                    case In:
                        if (fieldType.equals(LocalDateTime.class)) {
                            predicates.add(path.as(LocalDateTime.class).in(
                                    searchFieldsDto.getFieldValues().parallelStream().map(d -> PageableUtils.parseToLocalDate(d + " 00:00:00.0"))
                                            .collect(Collectors.toList())
                            ));
                        }
                        if (fieldType.equals(LocalDate.class)) {
                            predicates.add(path.as(LocalDate.class).in(
                                    searchFieldsDto.getFieldValues().parallelStream().map(PageableUtils::parseToLocalDate)
                                            .collect(Collectors.toList())
                            ));
                        } else if (fieldType.equals(Long.class)) {
                            predicates.add(path.as(Long.class).in(
                                    searchFieldsDto.getFieldValues().parallelStream().map(Long::valueOf).collect(Collectors.toList())
                            ));
                        } else if (fieldType.equals(Collectors.class)) {
                            predicates.add(path.as(Collectors.class).in(
                                    searchFieldsDto.getFieldValues().parallelStream().map(Long::valueOf).collect(Collectors.toList())
                            ));
                        } else if (fieldType.equals(Double.class)) {
                            predicates.add(path.as(Double.class).in(
                                    searchFieldsDto.getFieldValues().parallelStream().map(Double::valueOf).collect(Collectors.toList())
                            ));
                        } else if (fieldType.equals(Integer.class)) {
                            predicates.add(path.as(Integer.class).in(
                                    searchFieldsDto.getFieldValues().parallelStream().map(Integer::valueOf).collect(Collectors.toList())
                            ));
                        } else if (fieldType.equals(BigDecimal.class)) {
                            predicates.add(path.as(BigDecimal.class).in(
                                    searchFieldsDto.getFieldValues().parallelStream().map(d -> BigDecimal.valueOf(Long.parseLong(d))).collect(Collectors.toList())
                            ));
                        } else if (fieldType.equals(String.class)) {
                            predicates.add(path.as(String.class).in(searchFieldsDto.getFieldValues()));
                        } else if (fieldType.isEnum()) {
                            predicates.add(path.as(String.class).in(searchFieldsDto.getFieldValues()));
                        } else {
                            predicates.add(path.in(searchFieldsDto.getFieldValues()));
                        }
                        break;

                    case Equals:
                        if (fieldType.equals(LocalDateTime.class)) {
                            predicates.add(criteriaBuilder.equal(path,
                                    PageableUtils.parseToLocalDate(searchFieldsDto.getFieldValue() + " 00:00:00.0")));
                        }
                        if (fieldType.equals(LocalDate.class)) {
                            predicates.add(criteriaBuilder.equal(path,
                                    PageableUtils.parseToLocalDate(searchFieldsDto.getFieldValue())));
                        } else if (fieldType.equals(Long.class)) {
                            predicates.add(criteriaBuilder.equal(path, Long.valueOf(searchFieldsDto.getFieldValue())));
                        } else if (fieldType.equals(Double.class)) {
                            predicates.add(criteriaBuilder.equal(path, Double.valueOf(searchFieldsDto.getFieldValue())));
                        } else if (fieldType.equals(Integer.class)) {
                            predicates.add(criteriaBuilder.equal(path, Integer.valueOf(searchFieldsDto.getFieldValue())));
                        } else if (fieldType.equals(BigDecimal.class)) {
                            predicates.add(criteriaBuilder.equal(path, BigDecimal.valueOf(Long.parseLong(searchFieldsDto.getFieldValue()))));
                        } else if (fieldType.isEnum()) {
                            predicates.add(criteriaBuilder.equal(path.as(String.class), searchFieldsDto.getFieldValue()));
                        } else {
                            predicates.add(criteriaBuilder.equal(path, searchFieldsDto.getFieldValue()));
                        }
                        break;

                    case GreaterThan:
                        if (fieldType.equals(Long.class)) {
                            predicates.add(criteriaBuilder.greaterThan(path.as(Long.class), Long.valueOf(searchFieldsDto.getFieldValue())));
                        } else if (fieldType.equals(Double.class)) {
                            predicates.add(criteriaBuilder.greaterThan(path.as(Double.class), Double.valueOf(searchFieldsDto.getFieldValue())));
                        } else if (fieldType.equals(Integer.class)) {
                            predicates.add(criteriaBuilder.greaterThan(path.as(Integer.class), Integer.valueOf(searchFieldsDto.getFieldValue())));
                        } else if (fieldType.equals(BigDecimal.class)) {
                            predicates.add(criteriaBuilder.greaterThan(path.as(BigDecimal.class), BigDecimal.valueOf(Long.parseLong(searchFieldsDto.getFieldValue()))));
                        } else if (fieldType.isEnum()) {
                            predicates.add(criteriaBuilder.greaterThan(path.as(String.class), searchFieldsDto.getFieldValue()));
                        } else {
                            predicates.add(criteriaBuilder.greaterThan(path.as(String.class), searchFieldsDto.getFieldValue()));
                        }
                        break;


                    case LessThan:
                        if (fieldType.equals(Long.class)) {
                            predicates.add(criteriaBuilder.lessThan(path.as(Long.class), Long.valueOf(searchFieldsDto.getFieldValue())));
                        } else if (fieldType.equals(Double.class)) {
                            predicates.add(criteriaBuilder.lessThan(path.as(Double.class), Double.valueOf(searchFieldsDto.getFieldValue())));
                        } else if (fieldType.equals(Integer.class)) {
                            predicates.add(criteriaBuilder.lessThan(path.as(Integer.class), Integer.valueOf(searchFieldsDto.getFieldValue())));
                        } else if (fieldType.equals(BigDecimal.class)) {
                            predicates.add(criteriaBuilder.lessThan(path.as(BigDecimal.class), BigDecimal.valueOf(Long.parseLong(searchFieldsDto.getFieldValue()))));
                        } else {
                            predicates.add(criteriaBuilder.lessThan(path.as(String.class), searchFieldsDto.getFieldValue()));
                        }
                        break;


                    case Like:
                        if (fieldType.equals(LocalDateTime.class)) {
                            predicates.add(criteriaBuilder.like(criteriaBuilder.lower(
                                    path.as(String.class)), "%" +
                                    PageableUtils.parseToLocalDate(searchFieldsDto.getFieldValue() + " 00:00:00.0") + "%"));
                        }
                        if (fieldType.equals(LocalDate.class)) {
                            predicates.add(criteriaBuilder.like(criteriaBuilder.lower(
                                    path.as(String.class)), "%" +
                                    PageableUtils.parseToLocalDate(searchFieldsDto.getFieldValue()) + "%"));

                        } else if (fieldType.equals(Long.class)) {
                            predicates.add(criteriaBuilder.like(criteriaBuilder.lower(
                                    path.as(String.class)), "%" +
                                    Long.valueOf(searchFieldsDto.getFieldValue()) + "%"));
                        } else if (fieldType.equals(Double.class)) {
                            predicates.add(criteriaBuilder.like(criteriaBuilder.lower(
                                    path.as(String.class)), "%" +
                                    Double.valueOf(searchFieldsDto.getFieldValue()) + "%"));
                        } else if (fieldType.equals(Integer.class)) {
                            predicates.add(criteriaBuilder.like(criteriaBuilder.lower(
                                    path.as(String.class)), "%" +
                                    Integer.valueOf(searchFieldsDto.getFieldValue()) + "%"));
                        } else {
                            predicates.add(criteriaBuilder.like(criteriaBuilder.lower(
                                    path.as(String.class)), "%" + searchFieldsDto.getFieldValue().toLowerCase() + "%"));
                        }
                        break;


                    case NotEquals:
                        if (fieldType.equals(Long.class)) {
                            predicates.add(criteriaBuilder.notEqual(path.as(Long.class), Long.valueOf(searchFieldsDto.getFieldValue())));
                        } else if (fieldType.equals(Double.class)) {
                            predicates.add(criteriaBuilder.notEqual(path.as(Double.class), Double.valueOf(searchFieldsDto.getFieldValue())));
                        } else if (fieldType.equals(Integer.class)) {
                            predicates.add(criteriaBuilder.notEqual(path.as(Integer.class), Integer.valueOf(searchFieldsDto.getFieldValue())));
                        } else if (fieldType.equals(BigDecimal.class)) {
                            predicates.add(criteriaBuilder.notEqual(path.as(BigDecimal.class),
                                    BigDecimal.valueOf(Long.parseLong(searchFieldsDto.getFieldValue()))));
                        } else {
                            predicates.add(criteriaBuilder.notEqual(criteriaBuilder.lower(
                                    path.as(String.class)), searchFieldsDto.getFieldValue()));
                        }
                        break;


                    case IsNull:
                        predicates.add(criteriaBuilder.isNull(
                                criteriaBuilder.lower(path.as(String.class))));
                        break;


                    case IsNotNull:
                        predicates.add(criteriaBuilder.isNotNull(
                                criteriaBuilder.lower(path.as(String.class))));
                        break;


                    case Between:
                        if (fieldType.equals(LocalDate.class)) {
                            LocalDate startDate = PageableUtils.parseToLocalDate(searchFieldsDto.getFieldValues().get(0));
                            LocalDate endDate = PageableUtils.parseToLocalDate(searchFieldsDto.getFieldValues().get(1));
                            predicates.add(criteriaBuilder.between(path.as(LocalDate.class), startDate, endDate));
                        }
                        if (fieldType.equals(LocalDateTime.class)) {
                            LocalDateTime startDate = PageableUtils.parseDate(searchFieldsDto.getFieldValues().get(0) + " 00:00:00.0");
                            LocalDateTime endDate = PageableUtils.parseDate(searchFieldsDto.getFieldValues().get(1) + " 23:59:00.0");
                            predicates.add(criteriaBuilder.between(path.as(LocalDateTime.class), startDate, endDate));
                        } else {
                            predicates.add(criteriaBuilder.between(
                                    path.as(String.class),
                                    searchFieldsDto.getFieldValues().get(0), searchFieldsDto.getFieldValues().get(1)));
                        }
                        break;
                }
            }

            if (searchCombinationType.equals(PageableParam.SearchCombinationType.And)) {
                return !searchFieldsDtoList.isEmpty() ? criteriaBuilder.and(predicates.toArray(new Predicate[0])) : null;
            }

            return !searchFieldsDtoList.isEmpty() ? criteriaBuilder.or(predicates.toArray(new Predicate[0])) : null;
        };
        return combinedSpec.and(getSearch);
    }

    public Specification<T> getEqualSpecification(String fieldName, Object fieldValue) {
        EqualSpecification<T> specification = new EqualSpecification<>();
        return specification.get(fieldName, fieldValue);
    }

    public Specification<T> getLessThanOrEqualSpecification(String fieldName, String fieldValue) {
        LessThanOrEqualSpecification<T> specification = new LessThanOrEqualSpecification<>();
        return specification.get(fieldName, fieldValue);
    }

    public Specification<T> getIsNullSpecification(String fieldName) {
        IsNullSpecification<T> specification = new IsNullSpecification<>();
        return specification.get(fieldName);
    }

    public Specification<T> getIsNotNullSpecification(String fieldName) {
        IsNotNullSpecification<T> specification = new IsNotNullSpecification<>();
        return specification.get(fieldName);
    }

    public Specification<T> getIsInSpecification(String fieldName, List<Object> fieldValues) {
        IsInSpecification<T> specification = new IsInSpecification<>();
        return specification.get(fieldName, fieldValues);
    }

    public Specification<T> getNotInSpecification(String fieldName, List<Object> fieldValues) {
        IsNotInSpecification<T> specification = new IsNotInSpecification<>();
        return specification.get(fieldName, fieldValues);
    }

    public Specification<T> getBetweenSpecification(String fieldName, Object fieldValue, Object fieldValue2) {
        BetweenSpecification<T> specification = new BetweenSpecification<>();
        return specification.get(fieldName, fieldValue, fieldValue2);
    }

    public Specification<T> groupBySpecification(String[] fieldNames) {
        GroupBySpecification<T> specification = new GroupBySpecification<>();
        return specification.get(fieldNames);
    }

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

    public Specification<T> getIsNullSpec(String fieldName) {
        return (root, query, criteriaBuilder) -> criteriaBuilder.isNull(pageableRootPath.getPathWithDbJoin(root, fieldName, true));
    }

    public Specification<T> getIsNotNullSpec(String fieldName) {
        return (root, query, criteriaBuilder) -> criteriaBuilder.isNotNull(pageableRootPath.getPathWithDbJoin(root, fieldName, true));
    }

    private Specification<T> getIsIn(String fieldName, List<Object> values) {
        return (root, query, criteriaBuilder) -> criteriaBuilder.in(root.get(fieldName)).value(values);
    }

    public Specification<T> getLessThanOrEqualSpecificationLD(String fieldName, LocalDate fieldValue) {
        LessThanOrEqualSpecification<T> specification = new LessThanOrEqualSpecification<>();
        return specification.get(fieldName, fieldValue);
    }


    public Specification<T> getLessThanOrEqualSpecificationLDT(String fieldName, LocalDateTime fieldValue) {
        LessThanOrEqualSpecification<T> specification = new LessThanOrEqualSpecification<>();
        return specification.get(fieldName, fieldValue);
    }

    public Specification<T> getGreaterThanOrEqualSpecificationLD(String fieldName, LocalDate fieldValue) {
        GreaterThanOrEqualSpecification<T> specification = new GreaterThanOrEqualSpecification<>();
        return specification.get(fieldName, fieldValue);
    }

    public Specification<T> getGreaterThanOrEqualSpecificationLDT(String fieldName, LocalDateTime fieldValue) {
        GreaterThanOrEqualSpecification<T> specification = new GreaterThanOrEqualSpecification<>();
        return specification.get(fieldName, fieldValue);
    }

}
