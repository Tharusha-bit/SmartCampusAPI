# Smart Campus Sensor & Room Management API 🏫

**Module:** Client-Server Architectures (5COSC022W)  
**Author:** Tharusha

## 📖 API Overview
The Smart Campus API is a robust, high-performance web service built strictly using JAX-RS (Jakarta RESTful Web Services) without external frameworks like Spring Boot or external databases. It manages a campus-wide infrastructure of Rooms and IoT Sensors. The system utilizes thread-safe, in-memory data structures (`ConcurrentHashMap`) to persist data across requests. It features deep resource nesting via Sub-Resource Locators, custom exception mappers returning structured JSON errors, and comprehensive request/response filtering for observability.

## 🚀 Build and Launch Instructions

### Prerequisites
* Java JDK (11 or higher recommended)
* Apache Maven
* Apache Tomcat (9.0 or higher) or a Java EE server like GlassFish/Payara
* Apache NetBeans IDE (or equivalent)

### Steps to Run
1. **Clone the Repository:** ```bash
   git clone <your-github-repo-url>

2. Open the Project: Open Apache NetBeans, go to File > Open Project, and select the SmartCampusAPI folder.

3. Resolve Dependencies: Right-click the project root in the Projects tab and select Clean and Build. Maven will download all required JAX-RS/Jersey dependencies and compile the .war file.

4. Deploy to Server: Ensure your Tomcat server is configured in NetBeans. Right-click the project and select Run.

5. Access the API: Once deployed, the base URL for the API will be:
http://localhost:8080/SmartCampusAPI/api/v1/
(Note: Adjust the port to match your local server configuration if it is not 8080).


💻 Sample cURL Commands
Here are 5 commands to demonstrate successful interaction with the API:
(Bash Commands)
1. View Discovery Metadata (GET) : curl -X GET http://localhost:8080/SmartCampusAPI/api/v1/
2. Create a New Room (POST) : curl -X POST -H "Content-Type: application/json" -d '{"id":"LIB-301", "name":"Quiet Study", "capacity":50}' http://localhost:8080/SmartCampusAPI/api/v1/rooms
3. Register a Sensor to the Room (POST) : curl -X POST -H "Content-Type: application/json" -d '{"id":"TEMP-001", "type":"Temperature", "status":"ACTIVE", "roomId":"LIB-301"}' http://localhost:8080/SmartCampusAPI/api/v1/sensors
4. Add a Historical Sensor Reading (POST) : curl -X POST -H "Content-Type: application/json" -d '{"id":"READ-893", "timestamp":1712200000, "value":22.5}' http://localhost:8080/SmartCampusAPI/api/v1/sensors/TEMP-001/readings
5. Retrieve Sensors Filtered by Type (GET) : curl -X GET "http://localhost:8080/SmartCampusAPI/api/v1/sensors?type=Temperature"

📄 Conceptual Report Answers
Part 1: Service Architecture & Setup
Question 1: In your report, explain the default lifecycle of a JAX-RS Resource class. Is a new instance instantiated for every incoming request, or does the runtime treat it as a singleton? Elaborate on how this architectural decision impacts the way you manage and synchronize your in-memory data structures (maps/lists) to prevent data loss or race conditions.
In JAX-RS, the default lifecycle is per-request, meaning a brand new instance of a Resource class is instantiated for every single incoming HTTP request. The runtime does not treat it as a singleton. Because instance variables within the resource class are destroyed after each request, data cannot be stored locally within the class itself. This architectural decision dictates that in-memory data structures must be managed externally—such as using static variables in a separate DataStore class. Furthermore, because multiple requests can hit the API simultaneously, these external structures must be thread-safe (e.g., using ConcurrentHashMap or CopyOnWriteArrayList) to synchronize access and prevent race conditions or data corruption.

Question 2: Why is the provision of "Hypermedia" (links and navigation within responses) considered a hallmark of advanced RESTful design (HATEOAS)? How does this approach benefit client developers compared to static documentation?
Hypermedia (HATEOAS) allows an API to be self-discoverable. Instead of forcing clients to rely entirely on static, out-of-band documentation to formulate URLs, the API provides the necessary navigation links dynamically within the JSON response payloads. This benefits client developers by decoupling the client code from the backend routing structure. If the server changes an endpoint URI in the future, the client will not break, as it dynamically follows the URI provided by the server's response rather than relying on hardcoded paths.

Part 2: Room Management
Question 1: When returning a list of rooms, what are the implications of returning only IDs versus returning the full room objects? Consider network bandwidth and client side processing.
Returning full room objects increases the payload size and network bandwidth consumed per request, but it provides the client with all necessary data in a single round-trip. Returning only IDs significantly reduces the initial payload and bandwidth. However, it negatively impacts client-side processing by introducing the "N+1 problem." To get meaningful data, the client is forced to make subsequent GET /{roomId} requests for every single ID in the list, which drastically increases network latency and server load due to multiple HTTP handshakes.

Question 2: Is the DELETE operation idempotent in your implementation? Provide a detailed justification by describing what happens if a client mistakenly sends the exact same DELETE request for a room multiple times.
Yes, the DELETE operation is idempotent. If a client mistakenly sends the exact same DELETE /rooms/{roomId} request multiple times, the state of the server remains unchanged after the first successful execution. The first request removes the room and returns a 204 No Content. Subsequent identical requests will search for the room, find that it does not exist, and safely do nothing (typically returning a 204 or 404), ensuring the system state is not altered further.

Part 3: Sensor Operations & Linking
Question 1: We explicitly use the @Consumes(MediaType.APPLICATION_JSON) annotation on the POST method. Explain the technical consequences if a client attempts to send data in a different format, such as text/plain or application/xml. How does JAX-RS handle this mismatch?
If a client attempts to send data in an unsupported format like text/plain, the JAX-RS framework intercepts the request before it ever reaches the Java method. It compares the Content-Type header of the incoming request against the @Consumes annotation. Finding a mismatch, JAX-RS automatically aborts the routing and returns an HTTP 415 Unsupported Media Type error to the client, preventing the application from attempting to parse invalid data.

Question 2: You implemented this filtering using @QueryParam. Contrast this with an alternative design where the type is part of the URL path (e.g., /api/v1/sensors/type/CO2). Why is the query parameter approach generally considered superior for filtering and searching collections?
Path parameters are designed to identify a specific, hierarchical resource entity (e.g., getting a specific sensor by its ID). Query parameters, however, are designed to modify, filter, or sort an existing collection of resources. The query parameter approach is superior for filtering because queries are inherently optional and highly stackable. A client can easily stack filters (e.g., ?type=CO2&status=ACTIVE), whereas trying to build a static URL path for every possible combination of filters leads to rigid, overly complex, and nonsensical URI structures.

Part 4: Deep Nesting with Sub-Resources
Question 1: Discuss the architectural benefits of the Sub-Resource Locator pattern. How does delegating logic to separate classes help manage complexity in large APIs compared to defining every nested path (e.g., sensors/{id}/readings/{rid}) in one massive controller class?
The Sub-Resource Locator pattern strictly adheres to the Single Responsibility Principle. By catching requests at /sensors/{sensorId}/readings and delegating them to a dedicated SensorReadingResource class, the code remains modular and logically separated. This prevents the parent SensorResource controller from becoming a massive, unmaintainable "god class." It makes the codebase easier to read, test, and expand upon, as all logic pertaining strictly to readings is encapsulated within its own domain object.

Part 5: Advanced Error Handling, Exception Mapping & Logging
Question 1: Why is HTTP 422 often considered more semantically accurate than a standard 404 when the issue is a missing reference inside a valid JSON payload?
HTTP 404 (Not Found) implies that the immediate resource requested in the URI path itself does not exist. However, when POSTing a sensor, the target URI (/api/v1/sensors) is perfectly valid, and the JSON payload syntax is properly formatted. The error is semantic: a business rule was violated because a foreign key inside the payload (roomId) references an entity that doesn't exist. HTTP 422 (Unprocessable Entity) accurately communicates that the server understands the content type and syntax, but cannot process the contained instructions due to semantic logic errors.

Question 2: From a cybersecurity standpoint, explain the risks associated with exposing internal Java stack traces to external API consumers. What specific information could an attacker gather from such a trace?
Exposing stack traces falls under the vulnerability category of "Information Exposure." An attacker can gather highly specific intelligence from a raw stack trace, including exact file paths on the server, the specific web framework being used, database drivers, and exact library versions. An attacker can map out the backend architecture and use this intelligence to search for known CVEs (Common Vulnerabilities and Exposures) tied to those specific library versions to launch a targeted exploit.

Question 3: Why is it advantageous to use JAX-RS filters for cross-cutting concerns like logging, rather than manually inserting Logger.info() statements inside every single resource method?
Using JAX-RS filters for logging adheres to the DRY (Don't Repeat Yourself) principle and implements Aspect-Oriented Programming concepts. It centralizes the logging logic into a single location. Instead of manually injecting Logger.info() into hundreds of endpoints—which clutters core business logic and is prone to human error if a developer forgets to add it—a filter automatically intercepts all incoming requests and outgoing responses globally, ensuring consistent observability across the entire API architecture.
