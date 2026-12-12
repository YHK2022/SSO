package tz.go.uaa.application.pagination;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
public class SearchFieldsDto {
	private String fieldName;
	private String fieldValue;
	private SearchOperationType searchType;
	private List<String> fieldValues = new ArrayList<>();

	public SearchFieldsDto(String fieldName, String fieldValue, SearchOperationType searchType) {
		this.fieldName = fieldName;
		this.fieldValue = fieldValue;
		this.searchType = searchType;
	}

	public SearchFieldsDto(String fieldName, SearchOperationType searchType, List<String> fieldValues) {
		this.fieldName = fieldName;
		this.searchType = searchType;
		this.fieldValues = fieldValues;
	}

	public SearchFieldsDto(String fieldName, String fieldValue, SearchOperationType searchType, List<String> fieldValues) {
		this.fieldName = fieldName;
		this.fieldValue = fieldValue;
		this.searchType = searchType;
		this.fieldValues = fieldValues;
	}
}
