package com.resumematch;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.sql.*;
import java.util.*;
import java.util.regex.Pattern;

@RestController
@RequestMapping("/api/improvements")
public class ImprovementApi {
 public record Revision(String label,String resume,String jd,String draft,String evidence,List<String> terms,Map<String,String> eligibility,boolean approved){}
 private final com.fasterxml.jackson.databind.ObjectMapper json;
 public ImprovementApi(com.fasterxml.jackson.databind.ObjectMapper json){this.json=json;}
 private Connection db() throws SQLException {
  var c=DriverManager.getConnection("jdbc:sqlite:improvements.db");
  try(var s=c.createStatement()){s.executeUpdate("CREATE TABLE IF NOT EXISTS revisions(id INTEGER PRIMARY KEY, created TEXT DEFAULT CURRENT_TIMESTAMP, label TEXT NOT NULL, snapshot TEXT NOT NULL)");}
  return c;
 }
 private void validate(Revision r){
  if(r==null||r.resume()==null||r.jd()==null||r.draft()==null||r.resume().isBlank()||r.jd().isBlank()||r.draft().isBlank()||r.resume().length()>80000||r.draft().length()>80000||r.jd().length()>40000||Objects.toString(r.evidence(),"").length()>20000||!r.approved())throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Review and approve the complete revision before saving.");
 }
 public static List<String> unverifiedLines(String original,String evidence,String draft){
  Set<String> known=new HashSet<>();
  for(String line:(original+"\n"+Objects.toString(evidence,"")).split("\\R"))known.add(normalize(line));
  return Arrays.stream(draft.split("\\R")).map(String::strip).filter(s->!s.isBlank()&&!known.contains(normalize(s))).distinct().toList();
 }
 private static String normalize(String s){return s.replaceFirst("^\\s*[•*-]\\s*","").strip().replaceAll("\\s+"," ").toLowerCase(Locale.ROOT);}
 @PostMapping("/audit") public Map<String,Object> audit(@RequestBody Revision r){
  if(r.resume()==null||r.draft()==null||r.resume().length()>80000||r.draft().length()>80000||Objects.toString(r.evidence(),"").length()>20000)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid audit input.");
  return Map.of("reviewLines",unverifiedLines(r.resume(),r.evidence(),r.draft()),"note","Changed lines require human review; this does not establish whether a claim is true.");
 }
 @PostMapping public Map<String,Object> save(@RequestBody Revision r)throws Exception{
  validate(r);String label=Objects.toString(r.label(),"").strip();if(label.isBlank()||label.length()>120)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Enter a revision name (1–120 characters).");
  String snapshot=json.writeValueAsString(r);if(snapshot.length()>300000)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Revision too large.");
  try(var c=db();var p=c.prepareStatement("INSERT INTO revisions(label,snapshot) VALUES(?,?)")){p.setString(1,label);p.setString(2,snapshot);p.executeUpdate();}
  return Map.of("saved",true);
 }
 @GetMapping public List<Map<String,Object>> list()throws SQLException{
  var out=new ArrayList<Map<String,Object>>();try(var c=db();var s=c.createStatement();var r=s.executeQuery("SELECT id,created,label FROM revisions ORDER BY id DESC LIMIT 100")){while(r.next())out.add(Map.of("id",r.getLong(1),"date",r.getString(2),"label",r.getString(3)));}return out;
 }
 @GetMapping("/{id}") public Revision load(@PathVariable long id)throws Exception{
  try(var c=db();var p=c.prepareStatement("SELECT snapshot FROM revisions WHERE id=?")){p.setLong(1,id);try(var r=p.executeQuery()){if(r.next())return json.readValue(r.getString(1),Revision.class);}}
  throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Revision not found.");
 }
 @DeleteMapping("/{id}") public void delete(@PathVariable long id)throws SQLException{
  try(var c=db();var p=c.prepareStatement("DELETE FROM revisions WHERE id=?")){p.setLong(1,id);p.executeUpdate();}
 }
}
