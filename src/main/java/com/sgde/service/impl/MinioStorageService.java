package com.sgde.service.impl;

import java.io.InputStream;

import org.springframework.stereotype.Service;

import com.sgde.config.MinioProperties;
import com.sgde.exception.StorageException;
import com.sgde.service.StorageService;
import com.sgde.util.StorageObject;

import io.minio.BucketExistsArgs;
import io.minio.GetObjectArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import io.minio.StatObjectArgs;
import io.minio.StatObjectResponse;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MinioStorageService implements StorageService {

    private final MinioClient minioClient;
    private final MinioProperties minioProperties;

    @Override
    public void upload(String bucketName, String objectKey, InputStream stream, String contentType, long size) {
        String effectiveBucket = resolveBucket(bucketName);
        try {
            ensureBucketExists(effectiveBucket);
            minioClient.putObject(PutObjectArgs.builder()
                    .bucket(effectiveBucket)
                    .object(objectKey)
                    .stream(stream, size, -1)
                    .contentType(contentType)
                    .build());
        } catch (Exception ex) {
            throw new StorageException("No se pudo subir el archivo a MinIO", ex);
        }
    }

    @Override
    public StorageObject download(String bucketName, String objectKey) {
        String effectiveBucket = resolveBucket(bucketName);
        try {
            StatObjectResponse stat = minioClient.statObject(StatObjectArgs.builder()
                    .bucket(effectiveBucket)
                    .object(objectKey)
                    .build());
            InputStream inputStream = minioClient.getObject(GetObjectArgs.builder()
                    .bucket(effectiveBucket)
                    .object(objectKey)
                    .build());

            return StorageObject.builder()
                    .stream(inputStream)
                    .contentType(stat.contentType())
                    .fileName(stat.object())
                    .size(stat.size())
                    .build();
        } catch (Exception ex) {
            throw new StorageException("No se pudo descargar el archivo desde MinIO", ex);
        }
    }

    @Override
    public void delete(String bucketName, String objectKey) {
        String effectiveBucket = resolveBucket(bucketName);
        try {
            minioClient.removeObject(RemoveObjectArgs.builder()
                    .bucket(effectiveBucket)
                    .object(objectKey)
                    .build());
        } catch (Exception ex) {
            throw new StorageException("No se pudo eliminar el archivo en MinIO", ex);
        }
    }

    private void ensureBucketExists(String bucketName) throws Exception {
        boolean exists = minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucketName).build());
        if (!exists) {
            minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucketName).build());
        }
    }

    private String resolveBucket(String bucketName) {
        if (bucketName == null || bucketName.isBlank()) {
            return minioProperties.getDefaultBucket();
        }
        return bucketName;
    }
}

