package tz.go.uaa.application.uaa.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdatePasswordRequest {

	@NotBlank
	private String oldPassword;

	@NotBlank
	private String newPassword;
}
