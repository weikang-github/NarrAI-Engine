package com.narrai.narraiengine.service;

import com.narrai.narraiengine.mysql.entity.UploadedFile;
import com.narrai.narraiengine.mysql.repository.UploadedFileRepository;
import org.apache.tika.Tika;
import org.apache.tika.exception.TikaException;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.parser.AutoDetectParser;
import org.apache.tika.parser.ParseContext;
import org.apache.tika.parser.Parser;
import org.apache.tika.sax.BodyContentHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.xml.sax.SAXException;

import java.io.IOException;
import java.io.InputStream;

@Service
public class FileService {

    @Autowired
    private UploadedFileRepository fileRepository;

    private final Tika tika = new Tika();

    public UploadedFile processFileUpload(MultipartFile file) throws IOException, TikaException, SAXException {
        String content = extractTextFromFile(file);

        UploadedFile uploadedFile = new UploadedFile();
        uploadedFile.setFileName(file.getOriginalFilename());
        uploadedFile.setFileType(file.getContentType());
        uploadedFile.setFileSize(file.getSize());
        uploadedFile.setContent(content);

        return fileRepository.save(uploadedFile);
    }

    private String extractTextFromFile(MultipartFile file) throws IOException, TikaException, SAXException {
        try (InputStream inputStream = file.getInputStream()) {
            Parser parser = new AutoDetectParser();
            BodyContentHandler handler = new BodyContentHandler(-1); // -1 means no limit
            Metadata metadata = new Metadata();
            ParseContext context = new ParseContext();

            parser.parse(inputStream, handler, metadata, context);
            return handler.toString();
        }
    }
}
