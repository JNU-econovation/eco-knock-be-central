package jnu.econovation.ecoknockbecentral.storage.controller

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.ExampleObject
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import jnu.econovation.ecoknockbecentral.common.dto.response.CommonResponse
import jnu.econovation.ecoknockbecentral.common.dto.response.CommonResponse.success
import jnu.econovation.ecoknockbecentral.common.openapi.constant.OpenApiConstants.ACCESS_TOKEN_SECURITY_SCHEME_NAME
import jnu.econovation.ecoknockbecentral.common.openapi.constant.OpenApiConstants.BAD_DATA_SYNTAX_EXAMPLE_NAME
import jnu.econovation.ecoknockbecentral.common.openapi.constant.OpenApiConstants.BAD_DATA_SYNTAX_EXAMPLE_REF
import jnu.econovation.ecoknockbecentral.common.openapi.constant.OpenApiConstants.BAD_IMAGE_CONTENT_TYPE_EXAMPLE_NAME
import jnu.econovation.ecoknockbecentral.common.openapi.constant.OpenApiConstants.BAD_IMAGE_CONTENT_TYPE_EXAMPLE_REF
import jnu.econovation.ecoknockbecentral.common.openapi.constant.OpenApiConstants.FORBIDDEN_EXAMPLE_NAME
import jnu.econovation.ecoknockbecentral.common.openapi.constant.OpenApiConstants.FORBIDDEN_EXAMPLE_REF
import jnu.econovation.ecoknockbecentral.common.openapi.constant.OpenApiConstants.INTERNAL_SERVER_ERROR_EXAMPLE_NAME
import jnu.econovation.ecoknockbecentral.common.openapi.constant.OpenApiConstants.INTERNAL_SERVER_ERROR_EXAMPLE_REF
import jnu.econovation.ecoknockbecentral.common.openapi.constant.OpenApiConstants.UNAUTHORIZED_EXAMPLE_NAME
import jnu.econovation.ecoknockbecentral.common.openapi.constant.OpenApiConstants.UNAUTHORIZED_EXAMPLE_REF
import jnu.econovation.ecoknockbecentral.common.security.dto.EcoKnockUserDetails
import jnu.econovation.ecoknockbecentral.storage.dto.request.CreateImageUploadUrlRequest
import jnu.econovation.ecoknockbecentral.storage.dto.response.ImageUploadUrlResponse
import jnu.econovation.ecoknockbecentral.storage.service.CloudStorageService
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.http.ResponseEntity.ok
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/storage")
@Tag(name = "Storage", description = "파일 저장소 API")
@SecurityRequirement(name = ACCESS_TOKEN_SECURITY_SCHEME_NAME)
class CloudStorageController(
    private val service: CloudStorageService,
) {
    @PostMapping(
        "/images/upload-url",
        consumes = [MediaType.APPLICATION_JSON_VALUE],
        produces = [MediaType.APPLICATION_JSON_VALUE],
    )
    @Operation(
        summary = "이미지 업로드 URL 발급",
        description = "이미지를 SeaweedFS에 직접 PUT으로 업로드할 수 있는 Presigned URL을 발급합니다. " +
            "uploadUrl로 요청할 때는 요청 본문의 contentType과 같은 Content-Type 헤더를 보내야 하며, " +
            "uploadUrl은 expiresAt 이후 사용할 수 없습니다.",
        responses = [
            ApiResponse(responseCode = "200", description = "업로드 URL 발급 성공"),
            ApiResponse(
                responseCode = "400",
                description = "지원하지 않는 Content-Type 또는 요청 본문 문법 오류",
                content = [Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    examples = [
                        ExampleObject(
                            name = BAD_IMAGE_CONTENT_TYPE_EXAMPLE_NAME,
                            ref = BAD_IMAGE_CONTENT_TYPE_EXAMPLE_REF,
                        ),
                        ExampleObject(
                            name = BAD_DATA_SYNTAX_EXAMPLE_NAME,
                            ref = BAD_DATA_SYNTAX_EXAMPLE_REF,
                        ),
                    ],
                )],
            ),
            ApiResponse(
                responseCode = "401",
                description = "인증 필요",
                content = [Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    examples = [ExampleObject(
                        name = UNAUTHORIZED_EXAMPLE_NAME,
                        ref = UNAUTHORIZED_EXAMPLE_REF,
                    )],
                )],
            ),
            ApiResponse(
                responseCode = "403",
                description = "게스트 또는 권한이 없는 회원의 접근",
                content = [Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    examples = [ExampleObject(
                        name = FORBIDDEN_EXAMPLE_NAME,
                        ref = FORBIDDEN_EXAMPLE_REF,
                    )],
                )],
            ),
            ApiResponse(
                responseCode = "500",
                description = "업로드 URL 생성 중 내부 처리 오류",
                content = [Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    examples = [ExampleObject(
                        name = INTERNAL_SERVER_ERROR_EXAMPLE_NAME,
                        ref = INTERNAL_SERVER_ERROR_EXAMPLE_REF,
                    )],
                )],
            ),
        ],
    )
    fun createImageUploadUrl(
        @AuthenticationPrincipal userDetails: EcoKnockUserDetails,
        @RequestBody request: CreateImageUploadUrlRequest,
    ): ResponseEntity<CommonResponse<ImageUploadUrlResponse>> {
        val response = service.createImageUploadUrl(userDetails.memberInfo, request)
        return ok(success(response))
    }
}
