package com.resumematch;
import java.util.*;
import java.util.regex.*;
public final class Matcher {
 public record Row(String term,int jd,int resume,String status,int weight){}
 public static int count(String text,List<String> terms){
  String pattern="(?<![\\p{L}\\p{N}_])(?:"+String.join("|",terms.stream().distinct().sorted(Comparator.comparingInt(String::length).reversed()).map(Pattern::quote).toList())+")(?![\\p{L}\\p{N}_])";
  return (int)Pattern.compile(pattern,Pattern.CASE_INSENSITIVE|Pattern.UNICODE_CASE).matcher(text).results().count();
 }
 public static List<Row> rows(String resume,String jd,Map<String,List<String>> vocabulary){
  List<Row> rows=new ArrayList<>();
  vocabulary.forEach((term,aliases)->{int n=count(jd,aliases);if(n>0){int found=count(resume,aliases);rows.add(new Row(term,n,found,count(resume,List.of(term))>0?"Exact":found>0?"Alias":"Missing",Set.of("Collaboration","Ownership","Agile").contains(term)?1:3));}});
  rows.sort(Comparator.comparing((Row r)->r.resume()>0).thenComparing(Row::term));return rows;
 }
 public static Integer score(List<Row> rows){int total=rows.stream().mapToInt(Row::weight).sum();return total==0?null:(int)Math.round(100.0*rows.stream().filter(r->r.resume()>0).mapToInt(Row::weight).sum()/total);}
}
