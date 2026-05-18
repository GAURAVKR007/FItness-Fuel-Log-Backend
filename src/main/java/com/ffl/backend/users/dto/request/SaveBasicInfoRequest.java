package com.ffl.backend.users.dto.request;

import com.ffl.backend.users.domain.enums.Gender;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class SaveBasicInfoRequest {

    @NotBlank(message = "Display name is required")
    @Size(
            min = 2,
            max = 20,
            message =
                    "Display name must be between 2 and 20 characters"
    )
    private String displayName;

    @NotNull(message = "Birth date is required")
    @Past(message = "Birth date must be in the past")
    private LocalDate birthDate;

    @NotNull(message = "Gender is required")
    private Gender gender;
}