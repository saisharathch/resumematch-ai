package com.resumematch.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Service
public class DocumentService {
 public Map<String,String> parse(MultipartFile file){
  try{String name=Objects.requireNonNull(file.getOriginalFilename()).toLowerCase(Locale.ROOT);String text;
   if(file.getSize()>8*1024*1024)throw new IOException("Maximum 8 MB");
   if(name.endsWith(".pdf")){try(var pdf=Loader.loadPDF(file.getBytes())){if(pdf.getNumberOfPages()>50)throw new IOException("Maximum 50 pages");text=new PDFTextStripper().getText(pdf);}}
   else if(name.endsWith(".docx")){try(var doc=new XWPFDocument(file.getInputStream())){var b=new StringBuilder();doc.getParagraphs().forEach(p->b.append(p.getText()).append("\n"));doc.getTables().forEach(t->t.getRows().forEach(r->r.getTableCells().forEach(c->b.append(c.getText()).append("\n"))));text=b.toString();}}
   else if(name.endsWith(".txt"))text=new String(file.getBytes(),StandardCharsets.UTF_8);else throw new IOException("Use PDF, DOCX or TXT");
   if(text.isBlank())throw new IOException("No readable text; scanned PDFs need OCR.");return Map.of("text",text.substring(0,Math.min(80000,text.length())));
  }catch(Exception e){throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Could not extract document. Use a valid PDF, DOCX or TXT file within limits.");}
 }

 public byte[] export(String text)throws IOException{
  if(text==null||text.isBlank()||text.length()>80000)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Enter a resume draft.");
  try(var doc=new XWPFDocument();var out=new ByteArrayOutputStream()){boolean first=true;for(String line:text.split("\\R")){line=line.strip();if(line.isBlank())continue;var p=doc.createParagraph();p.setSpacingAfter(75);var run=p.createRun();run.setFontFamily("Calibri");boolean heading=first||Set.of("PROFESSIONAL SUMMARY","SUMMARY","SKILLS","TECHNICAL SKILLS","EXPERIENCE","PROFESSIONAL EXPERIENCE","WORK EXPERIENCE","EDUCATION","CERTIFICATIONS","PROJECTS").contains(line.toUpperCase(Locale.ROOT));run.setBold(heading);run.setFontSize(first?18:heading?12:11);run.setText(line);first=false;}doc.write(out);return out.toByteArray();}
 }
}
