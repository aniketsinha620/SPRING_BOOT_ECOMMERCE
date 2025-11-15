package com.ecommerce.project.service;


import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.UUID;

@Service
public class FileServiceImp implements FileService{

    @Override
    public String uploadImageToServer(String path, MultipartFile file) throws IOException {

        //get the name of the original file
        String originalFilename=file.getOriginalFilename();

        //Generate a UUID name for the file
        String randamID= UUID.randomUUID().toString();
        String fileName=randamID.concat(originalFilename.substring(originalFilename.lastIndexOf('.')));

        String filePath=path+ File.separator+fileName;
        File folder=new File(path);

        if(!folder.exists()){
            folder.mkdir();
        }

        //upload the picture to the server
        Files.copy(file.getInputStream(), Paths.get(filePath));

        return fileName;
    }
}
