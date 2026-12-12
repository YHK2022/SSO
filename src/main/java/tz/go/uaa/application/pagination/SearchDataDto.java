package tz.go.uaa.application.pagination;

import lombok.Data;
import org.springframework.data.domain.Pageable;

import java.util.ArrayList;
import java.util.List;

@Data
public class SearchDataDto {
    private List<SearchFieldsDto> searchFields = new ArrayList<>();
    private PageableParam.SearchCombinationType searchCombinationType;
    private Pageable pageable;

    public SearchDataDto(List<SearchFieldsDto> searchFields, PageableParam.SearchCombinationType searchCombinationType, Pageable pageable){
        this.searchFields = searchFields;
        this.searchCombinationType = searchCombinationType;
        this.pageable = pageable;

    }
}
