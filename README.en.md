# Spring AI Alibaba Demo

This project demonstrates how to build a Graph Agent using Spring Boot and Alibaba's AI technology to handle travel assistant tasks.

## Project Features

- Built a node-based Graph Agent capable of handling tasks such as travel content generation, information extraction, scoring, and recommendation optimization.
- Integrated a Large Language Model (LLM) to perform natural language processing tasks.
- Supports extending functionality via tools (e.g., weather tool).

## Main Components

- **XhsTravelAgent**: Orchestrates the entire Graph Agent and runs the travel assistant workflow.
- **ContentNode**: Generates relevant travel content.
- **InformationExtractionNode**: Extracts structured information from generated content.
- **ScoreNode**: Scores the generated content.
- **ImprovementNode**: Provides optimization suggestions based on scoring.
- **ChatModel**: Encapsulates the interface for invoking the Large Language Model.
- **WeatherTool**: A tool providing weather query functionality.

## Quick Start

### Prerequisites

- Java 17+
- Maven 3.8+
- Spring Boot 3.x

### Installation and Execution

1. Clone the project:
   ```bash
   git clone https://gitee.com/stand-tall-and-see/spring-aialibaba-demo.git
   ```

2. Navigate to the project directory:
   ```bash
   cd spring-aialibaba-demo
   ```

3. Configure API Key:
   Set the `spring.ai.dashscope.api-key` property in the `application.properties` file.

4. Build the project:
   ```bash
   mvn clean install
   ```

5. Run the project:
   ```bash
   mvn spring-boot:run
   ```

## Usage Examples

### Test the Travel Assistant Agent

You can use `XhsTravelAgent` to execute the travel assistant agent and retrieve travel recommendations:

```java
@Autowired
private XhsTravelAgent xhsTravelAgent;

public void run() throws GraphStateException {
    OverAllState finalState = xhsTravelAgent.runTravelAssistant().run();
    String content = xhsTravelAgent.getTravelContent(finalState);
    Map<String, Object> info = xhsTravelAgent.getExtractedInfo(finalState);
    Double score = xhsTravelAgent.getFinalScore(finalState);
}
```

### Test the Weather Tool

```java
@Autowired
private WeatherTool weatherTool;

public void checkWeather() {
    String city = "北京";
    String weather = weatherTool.apply(city, null);
    System.out.println("Weather information: " + weather);
}
```

## Testing

This project includes unit tests. Run them using the following command:

```bash
mvn test
```

## Contribution Guidelines

Pull requests and issues are welcome. Please ensure tests pass and code is clean before submitting.

## License

This project is licensed under the [MIT License](LICENSE).