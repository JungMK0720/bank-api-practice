package com.bank.core.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record OpenAccountRequest(
        @NotBlank(message = "예금주 이름은 필수입니다.")
        @Size(max = 50, message = "예금주 이름은 50자를 넘을 수 없습니다.")
        String ownerName
) {
}
