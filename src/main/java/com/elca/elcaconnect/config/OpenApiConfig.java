package com.elca.elcaconnect.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "ELCA Connect API",
                version = "v1",
                description = """
                        API phục vụ ứng dụng chăm sóc người lớn tuổi ELCA Connect.
                        Hệ thống sử dụng Keycloak JWT Bearer Token để xác thực.
                        """,
                contact = @Contact(
                        name = "ELCA Connect Development Team"
                )
        ),
        security = {
                @SecurityRequirement(name = "bearerAuth")
        }
)
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT",
        description = "Nhập Keycloak access token, không thêm chữ Bearer"
)
public class OpenApiConfig {
}
