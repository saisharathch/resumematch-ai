package com.resumematch;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
class ImprovementApiTest {
 @Test void changedClaimsFlagged(){
  assertEquals(List.of("Led 20 engineers"),ImprovementApi.unverifiedLines("Java engineer\n• Built APIs","Configured CI/CD","Java engineer\n- Built APIs\nConfigured CI/CD\nLed 20 engineers"));
 }
 @Test void paraphrasesRequireReview(){
  assertEquals(List.of("Developed services"),ImprovementApi.unverifiedLines("Built services","","Developed services"));
 }
}
