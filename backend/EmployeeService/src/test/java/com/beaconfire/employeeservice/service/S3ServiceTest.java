package com.beaconfire.employeeservice.service;

import com.amazonaws.HttpMethod;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.net.URL;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class S3ServiceTest {

    @Mock
    private AmazonS3 amazonS3;

    @Mock
    private MultipartFile multipartFile;

    private S3Service s3Service;

    private String bucketName = "test-bucket";

    @BeforeEach
    public void setup() throws IOException {
        s3Service = new S3Service("dummyAccessKey", "dummySecretKey", "us-west-2", bucketName);
        ReflectionTestUtils.setField(s3Service, "amazonS3", amazonS3);
    }

    @Test
    public void testUploadFile() throws IOException {
        when(multipartFile.getOriginalFilename()).thenReturn("tempTestFile.txt");
        byte[] content = "test content".getBytes();
        when(multipartFile.getBytes()).thenReturn(content);

        // Stub putObject to return a new PutObjectResult.
        when(amazonS3.putObject(eq(bucketName), anyString(), any(InputStream.class), any(ObjectMetadata.class)))
                .thenReturn(new PutObjectResult());

        // Stub presigned URL generation.
        URL presignedUrl = new URL("http://s3.url/tempTestFile.txt");
        when(amazonS3.generatePresignedUrl(any(GeneratePresignedUrlRequest.class))).thenReturn(presignedUrl);

        String resultUrl = s3Service.uploadFile(multipartFile, "key/tempTestFile.txt");
        assertEquals("http://s3.url/tempTestFile.txt", resultUrl);
    }

    @Test
    public void testGeneratePresignedUrl() throws Exception {
        URL presignedUrl = new URL("http://s3.url/test.txt");
        when(amazonS3.generatePresignedUrl(any(GeneratePresignedUrlRequest.class))).thenReturn(presignedUrl);
        String url = s3Service.generatePresignedUrl("key/test.txt", 3600);
        assertEquals("http://s3.url/test.txt", url);
    }

    @Test
    public void testDownloadFile() {
        S3Object s3Object = new S3Object();
        s3Object.setKey("key/test.txt");
        when(amazonS3.getObject(bucketName, "key/test.txt")).thenReturn(s3Object);
        S3Object result = s3Service.downloadFile("key/test.txt");
        assertEquals("key/test.txt", result.getKey());
    }
}