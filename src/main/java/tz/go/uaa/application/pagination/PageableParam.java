package tz.go.uaa.application.pagination;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class PageableParam {
	private String sortBy;
	private String sortDirection;
	private Integer size;
	private Integer first;

	SearchCombinationType searchCombinationType = SearchCombinationType.Or;
	List<SearchFieldsDto> searchFields= new ArrayList<>();

	public PageableParam(String sortBy, String sortDirection, Integer size, Integer first) {
		this.sortBy = sortBy;
		this.sortDirection = sortDirection;
		this.size = size;
		this.first = first;
	}

	public PageableParam(Integer size, Integer first) {
		this.size = size;
		this.first = first;
	}

	public enum SearchCombinationType{
		And, Or
	}
}
