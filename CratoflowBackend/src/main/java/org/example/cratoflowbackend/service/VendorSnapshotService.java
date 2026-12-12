 package org.example.cratoflowbackend.service;

 import lombok.RequiredArgsConstructor;
 import org.bson.Document;
 import org.example.cratoflowbackend.entity.Vendor;
 import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
 import org.springframework.stereotype.Service;

 @Service
 @RequiredArgsConstructor
 public class VendorSnapshotService {

     private final ReactiveMongoTemplate mongoTemplate;

     public Document createSnapshot(Vendor vendor) {

         Document document = new Document();

         mongoTemplate.getConverter().write(vendor, document);

         document.remove("_class");

         return document;
     }
 }
