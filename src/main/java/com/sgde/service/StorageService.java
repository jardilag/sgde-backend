package com.sgde.service;

import java.io.InputStream;

import com.sgde.util.StorageObject;

public interface StorageService {

    void upload(String bucketName, String objectKey, InputStream stream, String contentType, long size);

    StorageObject download(String bucketName, String objectKey);

    void delete(String bucketName, String objectKey);
}

