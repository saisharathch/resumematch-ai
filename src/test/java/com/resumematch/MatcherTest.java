package com.resumematch;
import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
class MatcherTest {
 @Test void boundaries(){assertEquals(1,Matcher.count("JavaScript Java",List.of("Java")));}
 @Test void aliases(){var rows=Matcher.rows("K8s","Kubernetes Python",Map.of("Kubernetes",List.of("Kubernetes","K8s"),"Python",List.of("Python")));assertEquals(50,Matcher.score(rows));}
 @Test void empty(){assertNull(Matcher.score(List.of()));}
}
