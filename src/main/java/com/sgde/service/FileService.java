package com.sgde.service;

import org.springframework.data.domain.Page;

import com.sgde.dto.request.FileFilterRequest;
import com.sgde.dto.request.FileUploadMetadataRequest;
import com.sgde.dto.response.StoredFileResponse;
import com.sgde.util.StorageObject;

import org.springframework.web.multipart.MultipartFile;

public interface FileService {

    StoredFileResponse upload(MultipartFile file, FileUploadMetadataRequest metadataRequest);

    Page<StoredFileResponse> list(FileFilterRequest filterRequest);

    StoredFileResponse findById(Long id);

    StorageObject download(Long id);

    void delete(Long id);
}

