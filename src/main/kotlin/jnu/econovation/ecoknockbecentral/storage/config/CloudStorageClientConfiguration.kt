package jnu.econovation.ecoknockbecentral.storage.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider
import software.amazon.awssdk.regions.Region
import software.amazon.awssdk.services.s3.S3Configuration
import software.amazon.awssdk.services.s3.presigner.S3Presigner
import java.net.URI

@Configuration
class CloudStorageClientConfiguration(
    private val config: CloudStorageConfig,
) {
    @Bean(destroyMethod = "close")
    fun s3Presigner(): S3Presigner {
        val endpoint = if (config.host.startsWith("http")) {
            "${config.host}:${config.port}"
        } else {
            "https://${config.host}:${config.port}"
        }

        return S3Presigner.builder()
            .region(Region.of(config.region))
            .credentialsProvider(
                StaticCredentialsProvider.create(
                    AwsBasicCredentials.create(config.accessKey, config.secretKey)
                )
            )
            .endpointOverride(URI.create(endpoint))
            .serviceConfiguration(
                S3Configuration.builder()
                    .pathStyleAccessEnabled(true)
                    .build()
            )
            .build()
    }
}
