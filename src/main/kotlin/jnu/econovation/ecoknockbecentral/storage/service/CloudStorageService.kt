package jnu.econovation.ecoknockbecentral.storage.service

import jnu.econovation.ecoknockbecentral.member.dto.MemberInfoDTO
import jnu.econovation.ecoknockbecentral.storage.config.CloudStorageConfig
import jnu.econovation.ecoknockbecentral.storage.dto.request.CreateImageUploadUrlRequest
import jnu.econovation.ecoknockbecentral.storage.dto.response.ImageUploadUrlResponse
import org.springframework.stereotype.Service
import software.amazon.awssdk.services.s3.model.PutObjectRequest
import software.amazon.awssdk.services.s3.presigner.S3Presigner
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest
import java.util.UUID

@Service
class CloudStorageService(
    private val config: CloudStorageConfig,
    private val s3Presigner: S3Presigner,
) {
    companion object {
        private const val IMAGE_UPLOAD_DIRECTORY = "uploads"
    }

    fun createImageUploadUrl(
        memberInfo: MemberInfoDTO,
        request: CreateImageUploadUrlRequest,
    ): ImageUploadUrlResponse {
        val key = "$IMAGE_UPLOAD_DIRECTORY/${memberInfo.id}/${UUID.randomUUID()}.${request.extension}"

        val putObjectRequest = PutObjectRequest.builder()
            .bucket(config.bucket)
            .key(key)
            .contentType(request.contentType)
            .build()

        val presignRequest = PutObjectPresignRequest.builder()
            .signatureDuration(config.uploadUrlExpiration)
            .putObjectRequest(putObjectRequest)
            .build()

        val presigned = s3Presigner.presignPutObject(presignRequest)

        return ImageUploadUrlResponse(
            uploadUrl = presigned.url().toString(),
            fileUrl = "${config.publicUrl}/buckets/${config.bucket}/$key",
            key = key,
            expiresAt = presigned.expiration(),
        )
    }
}
