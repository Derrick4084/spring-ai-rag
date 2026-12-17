package com.derocode.rag.services;


import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.core.ResponseBytes;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import software.amazon.awssdk.services.s3.model.ListObjectsV2Request;
import software.amazon.awssdk.services.s3.model.S3Object;

import java.util.ArrayList;
import java.util.List;

@Service
public class DocumentLoaderService {

    private final S3Client s3Client;

    @Value("${aws.s3.bucket}")
    private String bucket;


    public DocumentLoaderService(S3Client s3Client) {
        this.s3Client = s3Client;
    }


    public List<Resource> loadAll() {

        List<String> prefixes = List.of(
                "documents/pdf/",
                "documents/markdown/",
                "documents/text/"
        );

        return prefixes.stream()
                .flatMap(prefix -> loadFromS3(prefix).stream())
                .toList();

    }

    public List<Resource> loadPdf() {

        List<String> prefixes = List.of("documents/pdf/");

        return prefixes.stream()
                .flatMap(prefix -> loadFromS3(prefix).stream())
                .toList();

    }

    public List<Resource> loadTxt() {

        List<String> prefixes = List.of("documents/text/");

        return prefixes.stream()
                .flatMap(prefix -> loadFromS3(prefix).stream())
                .toList();

    }


    public List<Resource> loadMarkdown() {

        List<String> prefixes = List.of("documents/markdown/");

        return prefixes.stream()
                .flatMap(prefix -> loadFromS3(prefix).stream())
                .toList();

    }



    private List<Resource> loadFromS3(String prefix) {

        List<Resource> resources = new ArrayList<>();

        ListObjectsV2Request request =
                ListObjectsV2Request.builder()
                        .bucket(bucket)
                        .prefix(prefix)
                        .build();

        for (S3Object object : s3Client.listObjectsV2Paginator(request)
                .contents()) {

            if (object.key().endsWith("/")) {
                continue;
            }

            ResponseBytes<GetObjectResponse> response =
                    s3Client.getObjectAsBytes(
                            GetObjectRequest.builder()
                                    .bucket(bucket)
                                    .key(object.key())
                                    .build()
                    );

            ByteArrayResource resource = new ByteArrayResource(response.asByteArray()) {

                @Override
                public @Nullable String getFilename() {
                    return object.key().substring(object.key().lastIndexOf("/") + 1);
                }
            };
            resources.add(resource);
        }
        return resources;
    }

}



