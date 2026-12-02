package com.sidd.springAI.DecisionModelsDemo;

import org.springframework.ai.decision.DecisionModel;
import org.springframework.ai.decision.DecisionPrompt;
import org.springframework.ai.decision.DecisionResponse;
import org.springframework.ai.decision.DecisionResponseMetadata;
import org.springframework.ai.decision.answer.DecisionAnswer;
import org.springframework.ai.decision.question.ChoiceQuestion;
import org.springframework.ai.decision.question.ScoreQuestion;
import org.springframework.ai.decision.question.YesNoQuestion;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class ModerationController {

    private static final YesNoQuestion SPAM = YesNoQuestion.of("Is this message a SPAM?");

    private static final ScoreQuestion TONE = ScoreQuestion.of("What is the tone of this message?","Rude","Kind","Neutral");

    private static final ChoiceQuestion TOPIC = ChoiceQuestion.of("What is the nature of this comment?","Question","Feedback","Complaint","Other");

    private final DecisionModel decisionModel;

    public ModerationController(DecisionModel decisionModel) {
        this.decisionModel = decisionModel;
    }


    @PostMapping("/moderate")
    public Response moderate(@RequestBody String message) {
        DecisionResponse response = decisionModel.call(message, Map.of(
                "spam", SPAM,
                "tone", TONE,
                "topic", TOPIC
        ));

        return new Response(response.getAnswers(),response.getMetadata());
    }


    @GetMapping("/test")
    public Response getResponse(){

        DecisionPrompt decisionPrompt = DecisionPrompt.builder()
                .text("My new headphones arrived yesterday, but the left side doesn't work. Can I get my money back?")
                .question("defect", YesNoQuestion.builder()
                        .text("Does the customer report a defect?")
                        .whenYes("Part of the item does not work as it should")
                        .whenNo("The item works, and the message is about something else")
                        .build())
                .question("topic", ChoiceQuestion.builder()
                        .text("What is the message about?")
                        .option("delivery", "Where an order is, or when it will arrive")
                        .option("product", "A problem with an item the customer received")
                        .option("account", "Login, address or payment details")
                        .option("other", "None of the above")
                        .build())
                .question("satisfaction", ScoreQuestion.of("How satisfied is the customer?", "unhappy", "neutral", "happy"))
                .build();
        DecisionResponse response = decisionModel.call(decisionPrompt);

        boolean defect = response.getYesNo("defect").isYes();
        String topic = response.getChoice("topic").getValue();
        int satisfaction = response.getScore("satisfaction").getNearestLevel();

        System.out.println("SATISFACTION: " + satisfaction);
        System.out.println("TOPIC: " + topic);
        System.out.println("DEFECT: " + defect);

        return new Response(response.getAnswers(),response.getMetadata());

    }


    @GetMapping("/test2")
    public Response getResponse2(){
        DecisionResponse response = decisionModel.call("Where is my order? I ordered it two weeks ago.",
                Map.of("topic", ChoiceQuestion.of("What is the message about?",
                        "delivery", "product", "account", "other")));

        return new Response(response.getAnswers(),response.getMetadata());
    }

    public record Response(Map<String, DecisionAnswer> answers, DecisionResponseMetadata metadata) {}

}
