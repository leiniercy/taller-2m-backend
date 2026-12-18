package tallerM2.tallerM2.utils;

import io.minio.BucketExistsArgs;
import io.minio.GetObjectArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import io.minio.messages.Bucket;
import org.apache.commons.io.IOUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.List;
import lombok.extern.log4j.Log4j2;

@Log4j2
@Service
public class MinioAdapter {

    @Autowired
    MinioClient minioClient;

    @Value("${minio.bucketName}")
    String bucketName;

    public List<Bucket> getAllBuckets() {
        try {
            return minioClient.listBuckets();
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }

    }

    public void uploadFile(String name, InputStream inputStream, Long size) {
        try {
            minioClient.putObject(PutObjectArgs.builder()
                    .bucket(bucketName)
                    .object(name)
                    .stream(inputStream, size, -1)
                    .build());
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    public ByteArrayResource getFile(String name) {
        // Obtener el objeto de MinIO utilizando el nombre de imagen almacenado
        ByteArrayResource resource = null;
        try (InputStream inputStream = minioClient.getObject(GetObjectArgs.builder()
                .bucket(bucketName)
                .object(name)
                .build())) {
            resource = new ByteArrayResource(IOUtils.toByteArray(inputStream));
        } catch (Exception ex) {
            log.error("Error: ", ex.getMessage());
        }
        return resource;
    }

    public void deleteFile(String name) {
        try {
            minioClient.removeObject(RemoveObjectArgs.builder()
                    .bucket(bucketName)
                    .object(name)
                    .build());
        } catch (Exception ex) {
            log.error("Error: " + ex.getMessage());
        }
    }

    /** Garantiza que el bucket exista antes de la primera operación. */
    void ensureBucket() {
        try {
            if (!minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucketName).build())) {
                minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucketName).build());
            }
        } catch (Exception ex) {
            log.error("Error al verificar el bucket de MinIO: {}", ex.getMessage());
        }
    }
}
