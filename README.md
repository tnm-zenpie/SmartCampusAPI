# Smart Campus Sensor & Room Management API

## 1. API Overview
This project is a RESTful web service built using Java and the JAX-RS framework to manage a "Smart Campus" infrastructure. It provides a robust backend for managing university rooms, deploying various sensors (Temperature, CO2, Occupancy), and tracking real-time historical sensor readings. The architecture follows strict REST principles, utilizing appropriate HTTP methods, status codes, nested sub-resource locators, and custom exception mapping for professional error handling. Data is managed in-memory using Java Collections to simulate database interactions.

## 2. Build & Launch Instructions
**Prerequisites:** * Java Development Kit (JDK 11 or higher)
* Apache NetBeans IDE (with Jakarta EE / Java EE support)
* A local server (e.g., GlassFish or Apache Tomcat integrated into NetBeans)

**Steps to Launch:**
1. Clone or download this repository to your local machine.
2. Open NetBeans IDE.
3. Go to `File` > `Open Project...` and select the `SmartCampusAPI` folder.
4. Allow NetBeans a moment to resolve Maven dependencies.
5. Right-click the project folder in the left-hand 'Projects' window and select `Clean and Build`.
6. Once the build is successful, right-click the project again and select `Run`.
7. The integrated server will start, and the API will be accessible at `http://localhost:8080/SmartCampusAPI/api/v1` (Note: the port or exact path may vary slightly depending on your local server configuration).

## 3. Sample API Interactions (cURL Commands)

**1. Create a new Room (POST)**
`curl -X POST http://localhost:8080/SmartCampusAPI/api/v1/rooms -H "Content-Type: application/json" -d '{"id": "LIB-301", "name": "Library Quiet Study", "capacity": 50}'`

**2. Retrieve all Rooms (GET)**
`curl -X GET http://localhost:8080/SmartCampusAPI/api/v1/rooms`

**3. Register a new Sensor linked to the Room (POST)**
`curl -X POST http://localhost:8080/SmartCampusAPI/api/v1/sensors -H "Content-Type: application/json" -d '{"id": "TEMP-001", "type": "Temperature", "status": "ACTIVE", "roomId": "LIB-301"}'`

**4. Filter Sensors by Type (GET)**
`curl -X GET "http://localhost:8080/SmartCampusAPI/api/v1/sensors?type=Temperature"`

**5. Post a new Reading using Sub-Resources (POST)**
`curl -X POST http://localhost:8080/SmartCampusAPI/api/v1/sensors/TEMP-001/readings -H "Content-Type: application/json" -d '{"value": 22.5}'`

---

## 4. Conceptual Report

**Part 1: Service Architecture & Setup**

* **Lifecycle of a JAX-RS Resource class:** By default, JAX-RS Resource classes are instantiated strictly per-request. The runtime creates a brand new instance of the class for every incoming HTTP request and destroys it after the response is sent. Because multiple requests can hit the server simultaneously, spawning multiple instances, any in-memory data structures (like HashMaps or ArrayLists) used to store application state must be declared as `static` so they belong to the class level rather than the instance level. Furthermore, in a production environment, these static structures would require explicit synchronization to prevent race conditions and data corruption.
* **HATEOAS and Hypermedia:** Hypermedia (HATEOAS) embeds navigation links directly within the JSON responses. This is a hallmark of advanced RESTful design because it dynamically guides the client on what actions are currently possible. Instead of hardcoding URL paths on the client-side based on static documentation, the client simply follows the URLs provided by the server, decoupling the client from the server's specific routing structure.

**Part 2: Room Management**

* **Returning IDs vs Full Objects:** Returning only IDs reduces network bandwidth overhead, which is highly beneficial for mobile clients. However, it shifts the processing burden to the client, which may be forced to make numerous subsequent API calls to fetch the full details for each ID (the "N+1 query problem"). Returning full objects consumes more bandwidth but provides the client with all necessary UI data in a single round-trip.
* **DELETE Operation Idempotency:** Yes, the DELETE operation is idempotent. Idempotency means that executing the same request multiple times leaves the server in the exact same state as executing it once. If a client sends a DELETE request for a room, the room is removed (returning 200 OK). If the client mistakenly sends the exact same DELETE request again, the server simply finds that the room no longer exists and returns a 404 Not Found.

**Part 3: Sensor Operations & Linking**

* **@Consumes mismatch consequences:** If a client attempts to send `text/plain` or `application/xml` to an endpoint annotated strictly with `@Consumes(MediaType.APPLICATION_JSON)`, the JAX-RS runtime will intercept the request before it reaches the Java method. It will automatically reject the payload and return an HTTP 415 "Unsupported Media Type" error to the client, keeping invalid data out of the application logic.
* **Query Parameters vs URL Path for Filtering:** In REST architecture, the URL path should represent the identity and hierarchical structure of the resource (e.g., `/sensors/{id}`). Query parameters (`?type=CO2`) are superior for filtering because they represent optional, non-hierarchical modifications to a collection. Using the path for filtering breaks the uniformity of the API design and makes it difficult to combine multiple optional filters.

**Part 4: Deep Nesting with Sub-Resources**

* **Benefits of Sub-Resource Locator Pattern:** This pattern adheres strongly to the Single Responsibility Principle. Instead of writing one massive controller class packed with endpoints for sensors, readings, and configurations, the Sub-Resource Locator delegates nested routing to entirely separate, focused classes. This helps manage complexity in large APIs by keeping files small, modular, and easy to test.

**Part 5: Advanced Error Handling**

* **HTTP 422 vs 404:** An HTTP 404 implies that the specific endpoint URL requested does not exist on the server. However, if a client posts to `/api/v1/sensors`, the endpoint *does* exist. Using a 422 Unprocessable Entity accurately communicates that the server understood the request, the JSON syntax was perfectly valid, but the server cannot process the instructions due to a semantic business logic error (referencing a room ID that does not exist).
* **Risks of exposing internal stack traces:** Exposing stack traces is a significant cybersecurity risk because it leaks internal system architecture to the public. An attacker can gather specific version numbers of frameworks, internal file paths, database structure, and the exact names of Java packages. This allows attackers to craft highly targeted exploits against known vulnerabilities.
* **Advantage of JAX-RS filters:** Using a centralized filter implements Aspect-Oriented Programming (AOP). It separates cross-cutting concerns (like logging) from the core business logic. If you manually insert `Logger.info()` into every resource method, the code becomes bloated and repetitive. A JAX-RS filter allows you to write the logging logic in one single file and automatically apply it globally.
