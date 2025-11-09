package com.fitness.aiservice.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fitness.aiservice.model.Activity;
import com.fitness.aiservice.model.Recommendation;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
@Slf4j
@RequiredArgsConstructor
@Data
public class ActivityAIService {

private final GeminiService geminiService;

public Recommendation generateRecommendation(Activity activity){

    String prompt=createPromptForActivity(activity);
    String aiResponse=geminiService.getRecommendations(prompt);
    log.info("Response From AI {}",aiResponse);
    return processAIResponse(activity,aiResponse);
}

    private Recommendation processAIResponse(Activity activity, String aiResponse) {
    try {

        ObjectMapper mapper=new ObjectMapper();
        JsonNode rootnode=mapper.readTree(aiResponse);
        JsonNode textNode=rootnode.path("candidates")
                .get(0)
                .path("content")
                .path("parts")
                .get(0)
                .path("text");

        String jsonContent=textNode.asText()
                .replaceAll("```json\\n","")
                .replaceAll("\\n```","")
                .trim();


        log.info("Response From CLEANED AI {}",jsonContent);

        JsonNode analysisJson= mapper.readTree(jsonContent);
        JsonNode analysisNode=analysisJson.path("analysis");
        StringBuilder fullAnalysis=new StringBuilder();
        addAnalysisSection(fullAnalysis,analysisNode,"overall","overall:");
        addAnalysisSection(fullAnalysis,analysisNode,"pace","Pace:");
        addAnalysisSection(fullAnalysis,analysisNode,"heartRate","Heart Rate:");
        addAnalysisSection(fullAnalysis,analysisNode,"caloriesBurned","Calories Burned:");

        List<String> improvements=extractImprovements(analysisJson.path("improvements"));
        List<String> suggestions=extractSuggestions(analysisJson.path("suggestions"));
        List<String> safety=extractSafetyGuidelines(analysisJson.path("safety"));

        return Recommendation.builder()
                .activityId(activity.getId())
                .userId(activity.getUserId())
                .type(activity.getType().toString())
                .recommendation(fullAnalysis.toString().trim())
                .improvements(improvements)
                .suggestions(suggestions)
                .safety(safety)
                .createdAt(LocalDateTime.now())
                .build();
    } catch (Exception e) {
      e.printStackTrace();
      return  createDefaultRecommendation(activity);
    }

    }

    private Recommendation createDefaultRecommendation(Activity activity) {

        return Recommendation.builder()
                .activityId(activity.getId())
                .userId(activity.getUserId())
                .type(activity.getType().toString())
                .recommendation("Unable to generate detailed analysis")
                .improvements(Collections.singletonList("Continue With your Current Routine"))
                .suggestions(Collections.singletonList("Consider consulting a Fitness Consultant "))
                .safety(Arrays.asList("Always warm up before Exercise",
                                       "Stay Hydrated",
                                         "Listen to your Body"))
                .createdAt(LocalDateTime.now())
                .build();
    }

    private List<String> extractSafetyGuidelines(JsonNode safetyNode) {
        List<String> safety=new ArrayList<>();
        if(safetyNode.isArray()){
            safetyNode.forEach(item->safety.add(item.asText()));
        }
        return safety.isEmpty()?
                Collections.singletonList("Follow General Safety Guidelines"):
                safety;
    }

    private List<String> extractSuggestions(JsonNode suggestionsNode) {
    List<String> suggestions=new ArrayList<>();
    if(suggestionsNode.isArray()){
        suggestionsNode.forEach(suggestion->{
            String workout=suggestion.path("workout").asText();
            String description=suggestion.path("description").asText();
            suggestions.add(String.format("%s: %s",workout,description));
        });
    }
    return suggestions.isEmpty()?
            Collections.singletonList("No Specific Suggestion Provided"):
                 suggestions;
    }

    private List<String> extractImprovements(JsonNode improvementsNode) {
       List<String> improvements=new ArrayList<>();
       if(improvementsNode.isArray()){
           improvementsNode.forEach(improvement->{
               String area=improvement.path("area").asText();
               String details=improvement.path("recommendation").asText();
               improvements.add(String.format("%s: %s",area,details));
           });
       }
       return improvements.isEmpty()?
               Collections.singletonList("No Specific improvements Provided"):
               improvements;

    }

    private void addAnalysisSection(StringBuilder fullAnalysis, JsonNode analysisNode, String key, String prefix) {
    if (!analysisNode.path(key).isMissingNode()){
        fullAnalysis.append(prefix)
                .append(analysisNode.path(key).asText())
                .append("\n\n");
       }


    }

    private String createPromptForActivity(Activity activity) {
    return String.format("""
            Analyze this fitness activity and provide detailed  recommendations in the following EXACT JSON format:
            {
              "analysis":{
                 "overall": "Overall analysis here ",
                 "pace": "pace analysis here",
                 "heartRate": "Heart Rate analysis here",
                 "caloriesBurned": "calories analysis here",
               },
               "improvements":[
                 {
                 "area":"Area name",
                 "recommendation": "Detailed recommendation"
                 }
               ],
               "suggestions" :[
                 {
                   "workout": "workout name",
                   "Description" : "Detailed Workout description"
                 }
               ],
               "safety" : [
                  {
                    "Safety point 1",
                    "Safety point 2"
                  }
               ]
            }
            
            Analyze this Activity :
            Activity Type :%s
            Duration :%d minutes
            calories Burned :%d
            Additional Matrics : %s
            
            
            
            Provide detailed analysis focusing on performance, improvements, next workout suggestions and safety guidelines.
            Ensure the response follows the EXACT JSON Format shown above.
            
            
            """,
              activity.getType(),
            activity.getDuration(),
            activity.getCaloriesBurned(),
            activity.getAdditionalMetrices()

    );
    }

}
